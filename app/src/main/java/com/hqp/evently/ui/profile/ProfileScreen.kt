package com.hqp.evently.ui.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.LockReset
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.hqp.evently.data.model.User
import com.hqp.evently.ui.components.EventlyTextField
import com.hqp.evently.ui.components.PrimaryButton
import com.hqp.evently.ui.components.RoleBadge
import com.hqp.evently.ui.components.SectionHeader
import com.hqp.evently.ui.theme.Danger
import com.hqp.evently.ui.theme.Ink500
import com.hqp.evently.util.DateFormats
import com.hqp.evently.util.Validators

@Composable
fun ProfileScreen(
    viewModel: ProfileViewModel,
    user: User,
    onLogout: () -> Unit,
    onAccountDeleted: () -> Unit
) {
    val fullName by viewModel.fullName.collectAsState()
    val email by viewModel.email.collectAsState()
    val phone by viewModel.phone.collectAsState()
    val profileErrors by viewModel.profileErrors.collectAsState()
    val currentPassword by viewModel.currentPassword.collectAsState()
    val newPassword by viewModel.newPassword.collectAsState()
    val confirmPassword by viewModel.confirmPassword.collectAsState()
    val passwordErrors by viewModel.passwordErrors.collectAsState()
    val loading by viewModel.isLoading.collectAsState()
    var showDeleteDialog by remember { mutableStateOf(false) }
    var passwordVisible by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Text("Mon profil", style = MaterialTheme.typography.headlineSmall)

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(20.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                androidx.compose.foundation.layout.Box(
                    modifier = Modifier.size(56.dp).background(MaterialTheme.colorScheme.primary, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = user.fullName.split(' ').take(2).joinToString("") { it.take(1) }.uppercase(),
                        color = Color.White,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
                Column(Modifier.weight(1f)) {
                    Text(user.fullName, style = MaterialTheme.typography.titleMedium)
                    Text(user.email, style = MaterialTheme.typography.bodySmall, color = Ink500)
                    Text("Membre depuis ${DateFormats.toShortDate(user.createdAtMillis)}",
                        style = MaterialTheme.typography.labelSmall, color = Ink500)
                }
                RoleBadge(user.role)
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Default.Person, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Text("Informations personnelles", style = MaterialTheme.typography.titleMedium)
                }
                EventlyTextField(fullName, viewModel::setFullName, "Nom complet", error = profileErrors[Validators.FIELD_NAME])
                EventlyTextField(email, viewModel::setEmail, "Adresse e-mail", error = profileErrors[Validators.FIELD_EMAIL],
                    keyboardType = KeyboardType.Email)
                EventlyTextField(phone, viewModel::setPhone, "Téléphone", error = profileErrors[Validators.FIELD_PHONE],
                    keyboardType = KeyboardType.Phone)
                PrimaryButton("Enregistrer le profil", viewModel::saveProfile, loading = loading)
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Default.LockReset, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Text("Modifier le mot de passe", style = MaterialTheme.typography.titleMedium)
                }
                EventlyTextField(currentPassword, viewModel::setCurrentPassword, "Mot de passe actuel",
                    error = passwordErrors[Validators.FIELD_CURRENT_PASSWORD], isPassword = true,
                    passwordVisible = passwordVisible, onTogglePassword = { passwordVisible = !passwordVisible })
                EventlyTextField(newPassword, viewModel::setNewPassword, "Nouveau mot de passe",
                    error = passwordErrors[Validators.FIELD_PASSWORD], isPassword = true,
                    passwordVisible = passwordVisible, onTogglePassword = { passwordVisible = !passwordVisible })
                EventlyTextField(confirmPassword, viewModel::setConfirmPassword, "Confirmer le nouveau mot de passe",
                    error = passwordErrors[Validators.FIELD_CONFIRM_PASSWORD], isPassword = true,
                    passwordVisible = passwordVisible, onTogglePassword = { passwordVisible = !passwordVisible })
                PrimaryButton("Mettre à jour le mot de passe", viewModel::changePassword, loading = loading)
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionHeader("Session et compte")
                TextButton(onClick = onLogout) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null)
                        Text("Se déconnecter")
                    }
                }
                TextButton(onClick = { showDeleteDialog = true }) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Default.Delete, contentDescription = null, tint = Danger)
                        Text("Supprimer mon compte", color = Danger)
                    }
                }
            }
        }
        Spacer(Modifier.height(16.dp))
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Supprimer mon compte ?") },
            text = { Text("Vos réservations et les événements que vous organisez seront supprimés définitivement.") },
            confirmButton = {
                TextButton(onClick = { showDeleteDialog = false; viewModel.deleteAccount(onAccountDeleted) }) {
                    Text("Supprimer", color = Danger)
                }
            },
            dismissButton = { TextButton(onClick = { showDeleteDialog = false }) { Text("Annuler") } }
        )
    }
}
