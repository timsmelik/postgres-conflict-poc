package nl.timsmelik.postgresconflictpoc

import org.junit.jupiter.api.Test
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.context.annotation.Import

@SpringBootTest
@Import(TestcontainersConfiguration::class)
class PostgresConflictPocApplicationTests {

    @Test
    fun contextLoads() {
    }
}

