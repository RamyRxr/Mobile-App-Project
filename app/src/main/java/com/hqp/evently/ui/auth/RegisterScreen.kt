package com.hqp.evently.ui.auth

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.hqp.evently.ui.components.BackTopBar
import com.hqp.evently.ui.components.EventlyTextField
import com.hqp.evently.ui.components.PasswordField
import com.hqp.evently.ui.components.PrimaryButton
import com.hqp.evently.ui.components.StatusBarIcons
import com.hqp.evently.util.Validators
import com.hqp.evently.data.model.Role as UserRole

@Composable
fun RegisterScreen(viewModel: AuthViewModel, onRegistered: () -> Unit, onBack: () -> Unit) {
    val fullName by viewModel.fullName.collectAsState()
    val email by viewModel.email.collectAsState()
    val phone by viewModel.phone.collectAsState()
    val password by viewModel.password.collectAsState()
    val confirm by viewModel.confirmPassword.collectAsState()
    val role by viewModel.role.collectAsState()
    val errors by viewModel.registerErrors.collectAsState()
    val loading by viewModel.isLoading.collectAsState()

    StatusBarIcons(onDarkArtwork = false)
    Column(Modifier.fillMaxSize().imePadding()) {
        BackTopBar("Créer un compte", onBack)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("Je veux…", style = MaterialTheme.typography.titleSmall)
            RoleSelection(role, viewModel::setRole)
            Spacer(Modifier.height(4.dp))

            EventlyTextField(
                fullName, viewModel::setFullName, "Nom complet",
                error = errors[Validators.FIELD_NAME], capitalization = KeyboardCapitalization.Words
            )
            EventlyTextField(
                email, viewModel::setEmail, "Adresse e-mail",
                error = errors[Validators.FIELD_EMAIL], keyboardType = KeyboardType.Email
            )
            EventlyTextField(
                phone, viewModel::setPhone, "Téléphone (facultatif)",
                error = errors[Validators.FIELD_PHONE], keyboardType = KeyboardType.Phone
            )
            PasswordField(
                password, viewModel::setPassword, "Mot de passe", error = errors[Validators.FIELD_PASSWORD]
            )
            PasswordField(
                confirm, viewModel::setConfirmPassword, "Confirmer le mot de passe",
                error = errors[Validators.FIELD_CONFIRM_PASSWORD],
                imeAction = ImeAction.Done, onImeDone = { viewModel.register(onRegistered) }
            )

            Spacer(Modifier.height(4.dp))
            PrimaryButton("Créer mon compte", onClick = { viewModel.register(onRegistered) }, loading = loading)
            TextButton(onClick = onBack, modifier = Modifier.align(Alignment.CenterHorizontally)) {
                Text("Déjà inscrit ? Se connecter")
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun RoleSelection(selected: UserRole, onSelect: (UserRole) -> Unit) {
    val options = listOf(
        UserRole.CLIENT to "Réserver des places",
        UserRole.ORGANIZER to "Organiser des événements"
    )
    val colors = MaterialTheme.colorScheme
    Column(Modifier.selectableGroup(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        options.forEach { (option, title) ->
            val isSelected = selected == option
            Surface(
                shape = MaterialTheme.shapes.medium,
                color = if (isSelected) colors.primaryContainer else colors.surface,
                contentColor = if (isSelected) colors.onPrimaryContainer else colors.onSurface,
                border = BorderStroke(1.dp, if (isSelected) colors.primary else colors.outlineVariant),
                modifier = Modifier
                    .clip(MaterialTheme.shapes.medium)
                    .selectable(isSelected, role = Role.RadioButton) { onSelect(option) }
            ) {
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    RadioButton(selected = isSelected, onClick = null)
                    Column {
                        Text(title, style = MaterialTheme.typography.titleSmall)
                        Text("Compte ${option.label}", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }
}
