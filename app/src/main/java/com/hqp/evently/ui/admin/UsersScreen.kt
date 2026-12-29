package com.hqp.evently.ui.admin

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.unit.dp
import com.hqp.evently.data.model.Role
import com.hqp.evently.data.model.User
import com.hqp.evently.ui.components.EmptyState
import com.hqp.evently.ui.components.LoadingBox
import com.hqp.evently.ui.components.RoleBadge
import com.hqp.evently.ui.theme.Danger
import com.hqp.evently.ui.theme.Ink500

@Composable
fun UsersScreen(viewModel: AdminViewModel, currentUser: User) {
    LaunchedEffect(Unit) { viewModel.reload() }

    val users by viewModel.users.collectAsState()
    val loading by viewModel.isLoading.collectAsState()
    var userToDelete by remember { mutableStateOf<User?>(null) }

    Column {
        Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp)) {
            Text("Gestion des utilisateurs", style = MaterialTheme.typography.headlineSmall)
            Text("Attribuez les rôles et gérez les comptes de la plateforme.", style = MaterialTheme.typography.bodyMedium, color = Ink500)
        }
        if (loading) {
            LoadingBox()
        } else if (users.isEmpty()) {
            EmptyState(Icons.Default.Groups, "Aucun utilisateur", "Les comptes apparaîtront ici.")
        } else {
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(users, key = { it.id }) { user ->
                    UserRow(user, isSelf = user.id == currentUser.id,
                        onRoleChange = { viewModel.changeRole(user, it) },
                        onDelete = { userToDelete = user })
                }
                item { Spacer(Modifier.height(80.dp)) }
            }
        }
    }

    userToDelete?.let { target ->
        AlertDialog(
            onDismissRequest = { userToDelete = null },
            title = { Text("Supprimer ${target.fullName} ?") },
            text = { Text("Ses réservations et événements organisés seront supprimés définitivement.") },
            confirmButton = {
                androidx.compose.material3.TextButton(onClick = {
                    viewModel.deleteUser(target)
                    userToDelete = null
                }) { Text("Supprimer", color = Danger) }
            },
            dismissButton = {
                androidx.compose.material3.TextButton(onClick = { userToDelete = null }) { Text("Annuler") }
            }
        )
    }
}

@Composable
private fun UserRow(
    user: User,
    isSelf: Boolean,
    onRoleChange: (Role) -> Unit,
    onDelete: () -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(Modifier.weight(1f)) {
                Text(if (isSelf) "${user.fullName} (vous)" else user.fullName, style = MaterialTheme.typography.titleSmall)
                Text(user.email, style = MaterialTheme.typography.bodySmall, color = Ink500)
                if (user.phone.isNotBlank()) {
                    Text(user.phone, style = MaterialTheme.typography.labelSmall, color = Ink500)
                }
            }
            Column(horizontalAlignment = Alignment.End) {
                RoleBadge(user.role)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    OutlinedButton(onClick = { expanded = true }, modifier = Modifier.height(36.dp)) {
                        Text("Rôle", style = MaterialTheme.typography.labelSmall)
                        Icon(Icons.Default.ArrowDropDown, contentDescription = null)
                    }
                    DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                        Role.entries.forEach { role ->
                            DropdownMenuItem(
                                text = { Text(role.label) },
                                onClick = { onRoleChange(role); expanded = false }
                            )
                        }
                    }
                    if (!isSelf) {
                        IconButton(onClick = onDelete) {
                            Icon(Icons.Default.Delete, contentDescription = "Supprimer", tint = Danger)
                        }
                    }
                }
            }
        }
    }
}
