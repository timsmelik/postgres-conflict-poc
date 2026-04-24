package nl.timsmelik.postgresconflictpoc

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication

@SpringBootApplication
class PostgresConflictPocApplication

fun main(args: Array<String>) {
    runApplication<PostgresConflictPocApplication>(*args)
}
