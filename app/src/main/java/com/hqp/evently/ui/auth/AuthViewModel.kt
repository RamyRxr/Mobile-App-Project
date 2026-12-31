package com.hqp.evently.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hqp.evently.AppContainer
import com.hqp.evently.data.model.Role
import com.hqp.evently.data.repository.EmailAlreadyUsedException
import com.hqp.evently.ui.MessageBus
import com.hqp.evently.util.Validators
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class AuthViewModel(
    private val container: AppContainer,
    private val session: SessionViewModel,
    private val messageBus: MessageBus
) : ViewModel() {

    private val _loginEmail = MutableStateFlow("")
    val loginEmail: StateFlow<String> = _loginEmail.asStateFlow()
    private val _loginPassword = MutableStateFlow("")
    val loginPassword: StateFlow<String> = _loginPassword.asStateFlow()
    private val _loginErrors = MutableStateFlow(emptyMap<String, String>())
    val loginErrors: StateFlow<Map<String, String>> = _loginErrors.asStateFlow()

    private val _fullName = MutableStateFlow("")
    val fullName: StateFlow<String> = _fullName.asStateFlow()
    private val _email = MutableStateFlow("")
    val email: StateFlow<String> = _email.asStateFlow()
    private val _phone = MutableStateFlow("")
    val phone: StateFlow<String> = _phone.asStateFlow()
    private val _password = MutableStateFlow("")
    val password: StateFlow<String> = _password.asStateFlow()
    private val _confirmPassword = MutableStateFlow("")
    val confirmPassword: StateFlow<String> = _confirmPassword.asStateFlow()
    private val _role = MutableStateFlow(Role.CLIENT)
    val role: StateFlow<Role> = _role.asStateFlow()
    private val _registerErrors = MutableStateFlow(emptyMap<String, String>())
    val registerErrors: StateFlow<Map<String, String>> = _registerErrors.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    fun setLoginEmail(value: String) {
        _loginEmail.value = value
        _loginErrors.value = _loginErrors.value - Validators.FIELD_EMAIL
    }

    fun setLoginPassword(value: String) {
        _loginPassword.value = value
        _loginErrors.value = _loginErrors.value - Validators.FIELD_PASSWORD
    }

    fun setFullName(value: String) = updateRegisterField(Validators.FIELD_NAME, value, _fullName)
    fun setEmail(value: String) = updateRegisterField(Validators.FIELD_EMAIL, value, _email)
    fun setPhone(value: String) = updateRegisterField(Validators.FIELD_PHONE, value, _phone)
    fun setPassword(value: String) = updateRegisterField(Validators.FIELD_PASSWORD, value, _password)
    fun setConfirmPassword(value: String) = updateRegisterField(Validators.FIELD_CONFIRM_PASSWORD, value, _confirmPassword)
    fun setRole(value: Role) { _role.value = value }

    private fun updateRegisterField(key: String, value: String, target: MutableStateFlow<String>) {
        target.value = value
        _registerErrors.value = _registerErrors.value - key
    }

    /** The navigation guard opens the home screen once the session has a user. */
    fun login() {
        if (_isLoading.value) return
        val errors = Validators.validateLogin(_loginEmail.value, _loginPassword.value)
        if (errors.isNotEmpty()) {
            _loginErrors.value = errors
            return
        }
        _isLoading.value = true
        viewModelScope.launch(Dispatchers.IO) {
            val result = container.userRepository.login(_loginEmail.value, _loginPassword.value)
            withContext(Dispatchers.Main) {
                _isLoading.value = false
                result.fold(
                    onSuccess = { user ->
                        session.refresh()
                        messageBus.send("Bienvenue, ${user.fullName} !")
                    },
                    onFailure = {
                        _loginErrors.value = mapOf(Validators.FIELD_PASSWORD to (it.message ?: "Connexion impossible"))
                    }
                )
            }
        }
    }

    fun register(onSuccess: () -> Unit) {
        if (_isLoading.value) return
        val errors = Validators.validateRegistration(
            _fullName.value, _email.value, _phone.value, _password.value, _confirmPassword.value
        )
        if (errors.isNotEmpty()) {
            _registerErrors.value = errors
            return
        }
        _isLoading.value = true
        viewModelScope.launch(Dispatchers.IO) {
            val result = container.userRepository.register(
                _fullName.value, _email.value, _phone.value, _password.value, _role.value
            )
            withContext(Dispatchers.Main) {
                _isLoading.value = false
                result.fold(
                    onSuccess = {
                        messageBus.send("Compte créé. Connectez-vous pour continuer.")
                        onSuccess()
                    },
                    onFailure = { error ->
                        val message = error.message ?: "Inscription impossible"
                        if (error is EmailAlreadyUsedException) {
                            _registerErrors.value = mapOf(Validators.FIELD_EMAIL to message)
                        } else {
                            messageBus.send(message)
                        }
                    }
                )
            }
        }
    }
}
