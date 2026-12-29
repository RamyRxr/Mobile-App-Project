package com.hqp.evently.ui.auth

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.hqp.evently.EventlyApplication
import com.hqp.evently.data.model.User
import com.hqp.evently.ui.MessageBus
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class SessionViewModel(application: Application, private val messageBus: MessageBus) : AndroidViewModel(application) {
    private val container = (application as EventlyApplication).container

    private val _currentUser = MutableStateFlow<User?>(container.userRepository.currentUser())
    val currentUser: StateFlow<User?> = _currentUser.asStateFlow()

    fun refresh() {
        _currentUser.value = container.userRepository.currentUser()
    }

    fun logout() {
        container.userRepository.logout()
        _currentUser.value = null
        messageBus.send("Vous êtes déconnecté")
    }
}
