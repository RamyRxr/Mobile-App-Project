package com.hqp.evently.ui.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hqp.evently.AppContainer
import com.hqp.evently.data.model.User
import com.hqp.evently.data.repository.EmailAlreadyUsedException
import com.hqp.evently.data.repository.ThemeMode
import com.hqp.evently.ui.MessageBus
import com.hqp.evently.ui.auth.SessionViewModel
import com.hqp.evently.util.Validators
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class ProfileViewModel(
    private val container: AppContainer,
    private val user: User,
    private val session: SessionViewModel,
    private val messageBus: MessageBus
) : ViewModel() {

    private val _fullName = MutableStateFlow(user.fullName)
    val fullName: StateFlow<String> = _fullName.asStateFlow()
    private val _email = MutableStateFlow(user.email)
    val email: StateFlow<String> = _email.asStateFlow()
    private val _phone = MutableStateFlow(user.phone)
    val phone: StateFlow<String> = _phone.asStateFlow()
    private val _profileErrors = MutableStateFlow(emptyMap<String, String>())
    val profileErrors: StateFlow<Map<String, String>> = _profileErrors.asStateFlow()

    private val _currentPassword = MutableStateFlow("")
    val currentPassword: StateFlow<String> = _currentPassword.asStateFlow()
    private val _newPassword = MutableStateFlow("")
    val newPassword: StateFlow<String> = _newPassword.asStateFlow()
    private val _confirmPassword = MutableStateFlow("")
    val confirmPassword: StateFlow<String> = _confirmPassword.asStateFlow()
    private val _passwordErrors = MutableStateFlow(emptyMap<String, String>())
    val passwordErrors: StateFlow<Map<String, String>> = _passwordErrors.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    val themeMode: StateFlow<ThemeMode> = container.settingsManager.themeMode
    fun setThemeMode(mode: ThemeMode) = container.settingsManager.setThemeMode(mode)

    fun setFullName(v: String) { _fullName.value = v; _profileErrors.value = _profileErrors.value - Validators.FIELD_NAME }
    fun setEmail(v: String) { _email.value = v; _profileErrors.value = _profileErrors.value - Validators.FIELD_EMAIL }
    fun setPhone(v: String) { _phone.value = v; _profileErrors.value = _profileErrors.value - Validators.FIELD_PHONE }
    fun setCurrentPassword(v: String) { _currentPassword.value = v; _passwordErrors.value = _passwordErrors.value - Validators.FIELD_CURRENT_PASSWORD }
    fun setNewPassword(v: String) { _newPassword.value = v; _passwordErrors.value = _passwordErrors.value - Validators.FIELD_PASSWORD }
    fun setConfirmPassword(v: String) { _confirmPassword.value = v; _passwordErrors.value = _passwordErrors.value - Validators.FIELD_CONFIRM_PASSWORD }

    fun saveProfile(onSaved: () -> Unit) {
        val errors = Validators.validateProfile(_fullName.value, _email.value, _phone.value)
        if (errors.isNotEmpty()) { _profileErrors.value = errors; return }
        _isLoading.value = true
        viewModelScope.launch(Dispatchers.IO) {
            val result = container.userRepository.updateProfile(user.id, _fullName.value, _email.value, _phone.value)
            withContext(Dispatchers.Main) {
                _isLoading.value = false
                result.fold(
                    onSuccess = { session.refresh(); messageBus.send("Profil mis à jour"); onSaved() },
                    onFailure = { error ->
                        val message = error.message ?: "Mise à jour impossible"
                        if (error is EmailAlreadyUsedException) {
                            _profileErrors.value = mapOf(Validators.FIELD_EMAIL to message)
                        } else {
                            messageBus.send(message)
                        }
                    }
                )
            }
        }
    }

    fun changePassword(onSaved: () -> Unit) {
        val errors = Validators.validatePasswordChange(
            _currentPassword.value, _newPassword.value, _confirmPassword.value
        )
        if (errors.isNotEmpty()) { _passwordErrors.value = errors; return }
        _isLoading.value = true
        viewModelScope.launch(Dispatchers.IO) {
            val result = container.userRepository.changePassword(user.id, _currentPassword.value, _newPassword.value)
            withContext(Dispatchers.Main) {
                _isLoading.value = false
                result.fold(
                    onSuccess = {
                        _currentPassword.value = ""
                        _newPassword.value = ""
                        _confirmPassword.value = ""
                        messageBus.send("Mot de passe modifié")
                        onSaved()
                    },
                    onFailure = {
                        _passwordErrors.value =
                            mapOf(Validators.FIELD_CURRENT_PASSWORD to (it.message ?: "Modification impossible"))
                    }
                )
            }
        }
    }

    fun deleteAccount(onDeleted: () -> Unit) {
        viewModelScope.launch(Dispatchers.IO) {
            val result = container.userRepository.deleteAccount(user.id)
            withContext(Dispatchers.Main) {
                result.fold(
                    onSuccess = { session.refresh(); messageBus.send("Compte supprimé"); onDeleted() },
                    onFailure = { messageBus.send(it.message ?: "Suppression impossible") }
                )
            }
        }
    }
}
