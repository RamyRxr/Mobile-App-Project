package com.hqp.evently.ui.profile

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.hqp.evently.data.model.User
import com.hqp.evently.data.repository.ThemeMode
import com.hqp.evently.ui.components.Avatar
import com.hqp.evently.ui.components.ConfirmDialog
import com.hqp.evently.ui.components.EventlyTextField
import com.hqp.evently.ui.components.PasswordField
import com.hqp.evently.ui.components.PrimaryButton
import com.hqp.evently.ui.components.RoleBadge
import com.hqp.evently.ui.components.ScreenPadding
import com.hqp.evently.ui.components.ScreenTitle
import com.hqp.evently.ui.components.StatusBarIcons
import com.hqp.evently.util.DateFormats
import com.hqp.evently.util.Validators

private enum class Section { INFO, PASSWORD }

@Composable
fun ProfileScreen(
    viewModel: ProfileViewModel,
    user: User,
    onLogout: () -> Unit,
    onAccountDeleted: () -> Unit
) {
    val themeMode by viewModel.themeMode.collectAsState()
    var openSection by rememberSaveable { mutableStateOf<Section?>(null) }
    var showDeleteDialog by rememberSaveable { mutableStateOf(false) }
    StatusBarIcons(onDarkArtwork = false)

    fun toggle(section: Section) {
        openSection = if (openSection == section) null else section
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = ScreenPadding, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        ScreenTitle("Profil")
        ProfileHeader(user)

        Group {
            ActionRow(Icons.Default.Person, "Modifier mes informations", isExpanded = openSection == Section.INFO) {
                toggle(Section.INFO)
            }
            AnimatedVisibility(openSection == Section.INFO) {
                InfoForm(viewModel, onSaved = { openSection = null })
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            ActionRow(Icons.Default.Lock, "Changer le mot de passe", isExpanded = openSection == Section.PASSWORD) {
                toggle(Section.PASSWORD)
            }
            AnimatedVisibility(openSection == Section.PASSWORD) {
                PasswordForm(viewModel, onSaved = { openSection = null })
            }
        }

        ThemePicker(themeMode, viewModel::setThemeMode)

        Group {
            ActionRow(Icons.AutoMirrored.Filled.Logout, "Se déconnecter", onClick = onLogout)
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            ActionRow(
                Icons.Default.DeleteOutline, "Supprimer mon compte",
                color = MaterialTheme.colorScheme.error, onClick = { showDeleteDialog = true }
            )
        }
    }

    if (showDeleteDialog) {
        ConfirmDialog(
            title = "Supprimer votre compte ?",
            message = "Vos réservations et les événements que vous organisez seront supprimés définitivement.",
            confirmLabel = "Supprimer",
            dismissLabel = "Conserver",
            onConfirm = { viewModel.deleteAccount(onAccountDeleted) },
            onDismiss = { showDeleteDialog = false }
        )
    }
}

@Composable
private fun ProfileHeader(user: User) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        Avatar(user.fullName, size = 64.dp)
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(user.fullName, style = MaterialTheme.typography.titleLarge)
            Text(user.email, style = MaterialTheme.typography.bodyMedium)
            Text(
                "Membre depuis le ${DateFormats.toShortDate(user.createdAtMillis)}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            RoleBadge(user.role, Modifier.padding(top = 4.dp))
        }
    }
}

@Composable
private fun Group(content: @Composable ColumnScope.() -> Unit) {
    Column(
        Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.large)
            .background(MaterialTheme.colorScheme.surface),
        content = content
    )
}

@Composable
private fun ActionRow(
    icon: ImageVector,
    label: String,
    color: Color = MaterialTheme.colorScheme.onSurface,
    isExpanded: Boolean? = null,
    onClick: () -> Unit
) {
    Row(
        Modifier
            .fillMaxWidth()
            .clickable(role = Role.Button, onClick = onClick)
            .semantics { isExpanded?.let { stateDescription = if (it) "Ouvert" else "Fermé" } }
            .heightIn(min = 56.dp)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Icon(icon, contentDescription = null, tint = color)
        Text(label, style = MaterialTheme.typography.titleSmall, color = color, modifier = Modifier.weight(1f))
        if (isExpanded != null) {
            Icon(if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore, contentDescription = null)
        }
    }
}

@Composable
private fun InfoForm(viewModel: ProfileViewModel, onSaved: () -> Unit) {
    val fullName by viewModel.fullName.collectAsState()
    val email by viewModel.email.collectAsState()
    val phone by viewModel.phone.collectAsState()
    val errors by viewModel.profileErrors.collectAsState()
    val loading by viewModel.isLoading.collectAsState()

    Column(Modifier.padding(start = 16.dp, end = 16.dp, bottom = 16.dp), Arrangement.spacedBy(8.dp)) {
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
            error = errors[Validators.FIELD_PHONE], keyboardType = KeyboardType.Phone, imeAction = ImeAction.Done
        )
        PrimaryButton("Enregistrer", { viewModel.saveProfile(onSaved) }, loading = loading)
    }
}

@Composable
private fun PasswordForm(viewModel: ProfileViewModel, onSaved: () -> Unit) {
    val current by viewModel.currentPassword.collectAsState()
    val new by viewModel.newPassword.collectAsState()
    val confirm by viewModel.confirmPassword.collectAsState()
    val errors by viewModel.passwordErrors.collectAsState()
    val loading by viewModel.isLoading.collectAsState()

    Column(Modifier.padding(start = 16.dp, end = 16.dp, bottom = 16.dp), Arrangement.spacedBy(8.dp)) {
        PasswordField(
            current, viewModel::setCurrentPassword, "Mot de passe actuel",
            error = errors[Validators.FIELD_CURRENT_PASSWORD]
        )
        PasswordField(
            new, viewModel::setNewPassword, "Nouveau mot de passe", error = errors[Validators.FIELD_PASSWORD]
        )
        PasswordField(
            confirm, viewModel::setConfirmPassword, "Confirmer le nouveau",
            error = errors[Validators.FIELD_CONFIRM_PASSWORD], imeAction = ImeAction.Done
        )
        PrimaryButton("Changer le mot de passe", { viewModel.changePassword(onSaved) }, loading = loading)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ThemePicker(selected: ThemeMode, onSelect: (ThemeMode) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Apparence", style = MaterialTheme.typography.titleSmall)
        SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
            ThemeMode.entries.forEachIndexed { index, mode ->
                SegmentedButton(
                    selected = mode == selected,
                    onClick = { onSelect(mode) },
                    shape = SegmentedButtonDefaults.itemShape(index, ThemeMode.entries.size),
                    icon = {}
                ) { Text(mode.label, maxLines = 1) }
            }
        }
    }
}
