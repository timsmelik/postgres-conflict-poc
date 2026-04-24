package nl.timsmelik.postgresconflictpoc

import jakarta.persistence.Entity
import jakarta.persistence.Id

@Entity
class Message(
    @Id
    val id: String,
)
