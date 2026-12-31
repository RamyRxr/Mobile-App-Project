package com.hqp.evently.ui.admin

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.hqp.evently.data.model.Role
import com.hqp.evently.data.model.User
import com.hqp.evently.ui.components.Avatar
import com.hqp.evently.ui.components.ConfirmDialog
import com.hqp.evently.ui.components.LoadingBox
import com.hqp.evently.ui.components.RoleBadge
import com.hqp.evently.ui.components.ScreenPadding
import com.hqp.evently.ui.components.ScreenTitle
import com.hqp.evently.ui.components.StatusBarIcons
import com.hqp.evently.util.Labels

@Composable
fun UsersScreen(viewModel: AdminViewModel, currentUser: User) {
    LaunchedEffect(Unit) { viewModel.reload() }
    StatusBarIcons(onDarkArtwork = false)

    val users by viewModel.users.collectAsState()
    val loading by viewModel.isLoading.collectAsState()
    var userToDelete by remember { mutableStateOf<User?>(null) }

    LazyColumn(
        modifier = Modifier.fillMaxSize().statusBarsPadding(),
        contentPadding = PaddingValues(horizontal = ScreenPadding, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item { ScreenTitle("Utilisateurs") }
        if (loading) {
            item { LoadingBox() }
        } else {
            item {
                Text(
                    Labels.count(users.size, "compte"),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            items(users, key = { it.id }) { user ->
                UserRow(
                    user = user,
                    isSelf = user.id == currentUser.id,
                    onRoleChange = { viewModel.changeRole(user, it) },
                    onDelete = { userToDelete = user }
                )
            }
        }
    }

    userToDelete?.let { target ->
        ConfirmDialog(
            title = "Supprimer ${target.fullName} ?",
            message = "Ses réservations et ses événements seront supprimés définitivement.",
            confirmLabel = "Supprimer",
            dismissLabel = "Conserver",
            onConfirm = { viewModel.deleteUser(target) },
            onDismiss = { userToDelete = null }
        )
    }
}

@Composable
private fun UserRow(user: User, isSelf: Boolean, onRoleChange: (Role) -> Unit, onDelete: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface, MaterialTheme.shapes.medium)
            .padding(start = 14.dp, top = 12.dp, bottom = 12.dp, end = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Avatar(user.fullName)
        Column(Modifier.weight(1f)) {
            Text(
                if (isSelf) "${user.fullName} (vous)" else user.fullName,
                style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis
            )
            Text(
                user.email,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            RoleBadge(user.role, Modifier.padding(top = 6.dp))
        }
        UserMenu(user, isSelf, onRoleChange, onDelete)
    }
}

@Composable
private fun UserMenu(user: User, isSelf: Boolean, onRoleChange: (Role) -> Unit, onDelete: () -> Unit) {
    var isOpen by remember { mutableStateOf(false) }
    Box {
        IconButton(onClick = { isOpen = true }) {
            Icon(Icons.Default.MoreVert, contentDescription = "Gérer ${user.fullName}")
        }
        DropdownMenu(expanded = isOpen, onDismissRequest = { isOpen = false }) {
            Role.entries.filter { it != user.role }.forEach { role ->
                DropdownMenuItem(
                    text = { Text("Passer ${role.label.lowercase()}") },
                    onClick = { isOpen = false; onRoleChange(role) }
                )
            }
            if (!isSelf) {
                HorizontalDivider()
                DropdownMenuItem(
                    text = { Text("Supprimer le compte", color = MaterialTheme.colorScheme.error) },
                    onClick = { isOpen = false; onDelete() }
                )
            }
        }
    }
}
