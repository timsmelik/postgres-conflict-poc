package nl.timsmelik.postgresconflictpoc

import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class MessageService(
    private val messageRepository: MessageRepository,
    private val messageCalculator: MessageCalculator,
) {

    fun process(id: String) {
        if (messageRepository.existsById(id)) {
            return
        }

        messageCalculator.calculate(id)

        messageRepository.save(Message(id))
    }

    @Transactional
    fun processWithConflictHandling(id: String) {
        val inserted = messageRepository.insertIfAbsent(id)
        if (inserted == 0) return

        messageCalculator.calculate(id)
    }
}
