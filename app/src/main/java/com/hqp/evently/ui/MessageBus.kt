package com.hqp.evently.ui

import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow

/** One-way channel for short confirmation/error feedback shown in a Snackbar. */
class MessageBus {
    private val _messages = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val messages: SharedFlow<String> = _messages

    fun send(message: String) {
        _messages.tryEmit(message)
    }
}
