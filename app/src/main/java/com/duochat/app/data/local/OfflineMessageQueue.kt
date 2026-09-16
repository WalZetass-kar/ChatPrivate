package com.duochat.app.data.local

import com.duochat.app.domain.model.Message
import com.duochat.app.domain.model.MessageDeliveryStatus
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.concurrent.ConcurrentLinkedQueue

class OfflineMessageQueue {

    private val queue = ConcurrentLinkedQueue<Message>()
    private val _queuedMessages = MutableStateFlow<List<Message>>(emptyList())
    val queuedMessages: StateFlow<List<Message>> = _queuedMessages.asStateFlow()

    fun enqueue(message: Message) {
        val pendingMessage = message.copy(status = MessageDeliveryStatus.PENDING)
        queue.add(pendingMessage)
        _queuedMessages.value = queue.toList()
    }

    fun remove(messageId: String) {
        val iterator = queue.iterator()
        while (iterator.hasNext()) {
            if (iterator.next().messageId == messageId) {
                iterator.remove()
                break
            }
        }
        _queuedMessages.value = queue.toList()
    }

    fun getPending(): List<Message> {
        return queue.toList()
    }
}
