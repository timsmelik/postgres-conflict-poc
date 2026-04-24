package nl.timsmelik.postgresconflictpoc

import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.context.annotation.Import
import org.springframework.dao.DataIntegrityViolationException
import java.util.concurrent.ExecutionException
import java.util.concurrent.Executors
import java.util.concurrent.Future
import java.util.concurrent.TimeUnit
import kotlin.test.assertIs
import kotlin.test.assertTrue
import kotlin.test.assertEquals

@SpringBootTest
@Import(TestcontainersConfiguration::class)
class MessageServiceTest {

    @Autowired
    lateinit var messageService: MessageService

    @Autowired
    lateinit var messageCalculator: MessageCalculator

    @Autowired
    lateinit var messageRepository: MessageRepository

    @BeforeEach
    fun reset() {
        messageCalculator.reset()
        messageRepository.deleteAll()
    }

    @Test
    fun `parallel processing of same id causes DataIntegrityViolationException`() {
        val executor = Executors.newFixedThreadPool(5)

        val futures: List<Future<*>> = (1..5).map {
            executor.submit { messageService.process("message-1") }
        }

        executor.shutdown()
        executor.awaitTermination(10, TimeUnit.SECONDS)

        val exceptions = futures.mapNotNull { future ->
            runCatching { future.get() }
                .exceptionOrNull()
                ?.let { assertIs<ExecutionException>(it).cause }
        }

        assertTrue(exceptions.isNotEmpty(), "Expected at least one exception from concurrent inserts")
        exceptions.forEach { assertIs<DataIntegrityViolationException>(it) }
    }

    @Test
    fun `parallel processing of same id with ON CONFLICT DO NOTHING causes no exceptions`() {
        val executor = Executors.newFixedThreadPool(5)

        val futures: List<Future<*>> = (1..5).map {
            executor.submit { messageService.processWithConflictHandling("message-2") }
        }

        executor.shutdown()
        executor.awaitTermination(10, TimeUnit.SECONDS)

        futures.forEach { it.get() }

        assertEquals(1, messageCalculator.invocationCount.get(), "Expected calculation to be performed exactly once")
    }

    @Test
    fun `failed calculation is rolled back and picked up by another thread`() {
        messageCalculator.failOnNextCall()

        val executor = Executors.newFixedThreadPool(5)

        val futures: List<Future<*>> = (1..5).map {
            executor.submit { messageService.processWithConflictHandling("message-3") }
        }

        executor.shutdown()
        executor.awaitTermination(10, TimeUnit.SECONDS)

        val exceptions = futures.mapNotNull { future ->
            runCatching { future.get() }
                .exceptionOrNull()
                ?.let { assertIs<ExecutionException>(it).cause }
        }

        assertEquals(1, exceptions.size, "Expected exactly one failure from the thread whose calculation failed")
        assertIs<RuntimeException>(exceptions.first())

        assertEquals(2, messageCalculator.invocationCount.get(), "Expected calculation twice: once failing, once succeeding after retry")
        assertTrue(messageRepository.existsById("message-3"), "Expected message to be persisted after successful retry")
    }
}
