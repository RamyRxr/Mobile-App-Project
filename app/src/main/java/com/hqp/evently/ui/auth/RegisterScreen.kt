package com.hqp.evently.ui.auth

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.hqp.evently.data.model.Role as UserRole
import com.hqp.evently.ui.components.EventlyTextField
import com.hqp.evently.ui.components.PrimaryButton
import com.hqp.evently.ui.components.SecondaryButton
import com.hqp.evently.ui.theme.Ink500
import com.hqp.evently.util.Validators

@Composable
fun RegisterScreen(
    viewModel: AuthViewModel,
    onRegistered: () -> Unit,
    onLoginClick: () -> Unit,
    onBack: () -> Unit
) {
    val fullName by viewModel.fullName.collectAsState()
    val email by viewModel.email.collectAsState()
    val phone by viewModel.phone.collectAsState()
    val password by viewModel.password.collectAsState()
    val confirm by viewModel.confirmPassword.collectAsState()
    val role by viewModel.role.collectAsState()
    val errors by viewModel.registerErrors.collectAsState()
    val loading by viewModel.isLoading.collectAsState()
    var passwordVisible by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("← Retour", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.clickable(onClick = onBack))
        Text("Créer un compte", style = MaterialTheme.typography.headlineMedium)
        Text("Rejoignez Evently pour réserver ou organiser des événements.",
            style = MaterialTheme.typography.bodyMedium, color = Ink500)

        EventlyTextField(fullName, viewModel::setFullName, "Nom complet", error = errors[Validators.FIELD_NAME])
        EventlyTextField(email, viewModel::setEmail, "Adresse e-mail", error = errors[Validators.FIELD_EMAIL],
            keyboardType = KeyboardType.Email)
        EventlyTextField(phone, viewModel::setPhone, "Téléphone (optionnel)", error = errors[Validators.FIELD_PHONE],
            keyboardType = KeyboardType.Phone)
        EventlyTextField(password, viewModel::setPassword, "Mot de passe", error = errors[Validators.FIELD_PASSWORD],
            isPassword = true, passwordVisible = passwordVisible,
            onTogglePassword = { passwordVisible = !passwordVisible })
        EventlyTextField(confirm, viewModel::setConfirmPassword, "Confirmer le mot de passe",
            error = errors[Validators.FIELD_CONFIRM_PASSWORD],
            isPassword = true, passwordVisible = passwordVisible,
            onTogglePassword = { passwordVisible = !passwordVisible })

        Text("Type de compte", style = MaterialTheme.typography.titleSmall)
        RoleSelection(role, viewModel::setRole)

        Spacer(Modifier.height(8.dp))
        PrimaryButton("Créer mon compte", onClick = { viewModel.register(onRegistered) }, loading = loading)
        SecondaryButton("Déjà inscrit ? Se connecter", onClick = onLoginClick)
    }
}

@Composable
private fun RoleSelection(selected: UserRole, onSelect: (UserRole) -> Unit) {
    val options = listOf(
        UserRole.CLIENT to "Réserver et suivre mes événements",
        UserRole.ORGANIZER to "Créer et gérer mes événements"
    )
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        options.forEach { (option, description) ->
            Card(
                modifier = Modifier.fillMaxWidth().selectable(
                    selected = selected == option,
                    onClick = { onSelect(option) },
                    role = Role.RadioButton
                ),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (selected == option)
                        MaterialTheme.colorScheme.primaryContainer
                    else MaterialTheme.colorScheme.surfaceVariant
                )
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(selected = selected == option, onClick = { onSelect(option) })
                    Column {
                        Text(option.label, style = MaterialTheme.typography.titleSmall)
                        Text(description, style = MaterialTheme.typography.labelSmall, color = Ink500)
                    }
                }
            }
        }
    }
}
