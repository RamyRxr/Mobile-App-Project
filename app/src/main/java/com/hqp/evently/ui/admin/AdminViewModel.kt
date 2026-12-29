package com.hqp.evently.ui.admin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hqp.evently.AppContainer
import com.hqp.evently.data.model.Role
import com.hqp.evently.data.model.User
import com.hqp.evently.ui.MessageBus
import com.hqp.evently.ui.auth.SessionViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class AdminViewModel(
    private val container: AppContainer,
    private val actor: User,
    private val session: SessionViewModel,
    private val messageBus: MessageBus
) : ViewModel() {

    private val _users = MutableStateFlow<List<User>>(emptyList())
    val users: StateFlow<List<User>> = _users.asStateFlow()
    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    init { reload() }

    fun reload() {
        _isLoading.value = true
        viewModelScope.launch(Dispatchers.IO) {
            val result = container.userRepository.getAllUsers()
            withContext(Dispatchers.Main) {
                _users.value = result
                _isLoading.value = false
            }
        }
    }

    fun changeRole(target: User, role: Role) {
        viewModelScope.launch(Dispatchers.IO) {
            val result = container.userRepository.updateUserRole(actor.id, target.id, role)
            withContext(Dispatchers.Main) {
                result.fold(
                    onSuccess = {
                        session.refresh()
                        messageBus.send("Rôle de ${target.fullName} mis à jour")
                    },
                    onFailure = { messageBus.send(it.message ?: "Modification impossible") }
                )
                reload()
            }
        }
    }

    fun deleteUser(target: User) {
        viewModelScope.launch(Dispatchers.IO) {
            val result = container.userRepository.deleteUser(actor.id, target.id)
            withContext(Dispatchers.Main) {
                result.fold(
                    onSuccess = { messageBus.send("Utilisateur supprimé") },
                    onFailure = { messageBus.send(it.message ?: "Suppression impossible") }
                )
                reload()
            }
        }
    }
}
