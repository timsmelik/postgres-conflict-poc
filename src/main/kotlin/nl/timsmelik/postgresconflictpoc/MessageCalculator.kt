package nl.timsmelik.postgresconflictpoc

import org.springframework.stereotype.Component
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicInteger

@Component
class MessageCalculator {

    val invocationCount = AtomicInteger(0)
    private val failNext = AtomicBoolean(false)

    fun failOnNextCall() {
        failNext.set(true)
    }

    fun reset() {
        invocationCount.set(0)
        failNext.set(false)
    }

    fun calculate(id: String) {
        invocationCount.incrementAndGet()
        // Sleep before checking failNext so other threads are already waiting on the
        // database lock when this transaction rolls back
        Thread.sleep(100)
        if (failNext.getAndSet(false)) {
            throw RuntimeException("Simulated calculation failure")
        }
    }
}
