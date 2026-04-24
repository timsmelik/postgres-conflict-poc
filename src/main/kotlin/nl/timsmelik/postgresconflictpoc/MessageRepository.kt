package nl.timsmelik.postgresconflictpoc

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Modifying
import org.springframework.data.jpa.repository.Query
import org.springframework.transaction.annotation.Transactional

interface MessageRepository : JpaRepository<Message, String> {

    @Modifying
    @Query("INSERT INTO message (id) VALUES (:id) ON CONFLICT DO NOTHING", nativeQuery = true)
    fun insertIfAbsent(id: String): Int
}
