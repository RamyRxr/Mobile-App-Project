package com.hqp.evently.ui.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.automirrored.filled.Login
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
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
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.hqp.evently.data.db.DatabaseContract.DemoAccounts
import com.hqp.evently.ui.components.EventlyTextField
import com.hqp.evently.ui.components.PrimaryButton
import com.hqp.evently.ui.theme.Indigo50
import com.hqp.evently.ui.theme.Ink500
import com.hqp.evently.util.Validators

@Composable
fun LoginScreen(viewModel: AuthViewModel, onLoggedIn: () -> Unit, onRegisterClick: () -> Unit) {
    val email by viewModel.loginEmail.collectAsState()
    val password by viewModel.loginPassword.collectAsState()
    val errors by viewModel.loginErrors.collectAsState()
    val loading by viewModel.isLoading.collectAsState()
    var passwordVisible by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Spacer(Modifier.height(28.dp))
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Icon(
                Icons.Default.Event,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(44.dp).background(MaterialTheme.colorScheme.primary, RoundedCornerShape(12.dp)).padding(10.dp)
            )
            Column {
                Text("Evently", style = MaterialTheme.typography.headlineSmall)
                Text("Content de vous revoir", style = MaterialTheme.typography.bodyMedium, color = Ink500)
            }
        }

        Spacer(Modifier.height(8.dp))
        Text("Connexion", style = MaterialTheme.typography.headlineMedium)

        EventlyTextField(
            value = email,
            onValueChange = viewModel::setLoginEmail,
            label = "Adresse e-mail",
            error = errors[Validators.FIELD_EMAIL],
            keyboardType = androidx.compose.ui.text.input.KeyboardType.Email
        )
        EventlyTextField(
            value = password,
            onValueChange = viewModel::setLoginPassword,
            label = "Mot de passe",
            error = errors[Validators.FIELD_PASSWORD],
            isPassword = true,
            passwordVisible = passwordVisible,
            onTogglePassword = { passwordVisible = !passwordVisible }
        )

        PrimaryButton("Se connecter", onClick = { viewModel.login(onLoggedIn) }, loading = loading)

        Text(
            "Pas encore de compte ? Créer un compte",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.primary,
            textDecoration = TextDecoration.Underline,
            modifier = Modifier.clickable(onClick = onRegisterClick).align(Alignment.CenterHorizontally)
        )

        Spacer(Modifier.height(12.dp))
        DemoAccountsCard(
            onPick = { demoEmail, demoPassword ->
                viewModel.setLoginEmail(demoEmail)
                viewModel.setLoginPassword(demoPassword)
            }
        )
    }
}

@Composable
private fun DemoAccountsCard(onPick: (String, String) -> Unit) {
    val accounts = listOf(
        "Administrateur" to (DemoAccounts.ADMIN_EMAIL to DemoAccounts.ADMIN_PASSWORD),
        "Organisateur" to (DemoAccounts.ORGANIZER_EMAIL to DemoAccounts.ORGANIZER_PASSWORD),
        "Client" to (DemoAccounts.CLIENT_EMAIL to DemoAccounts.CLIENT_PASSWORD)
    )
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Indigo50),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.AutoMirrored.Filled.Login, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                Text("Comptes de démonstration", style = MaterialTheme.typography.titleSmall)
            }
            Spacer(Modifier.height(4.dp))
            Text("Appuyez pour préremplir le formulaire", style = MaterialTheme.typography.labelSmall, color = Ink500)
            Spacer(Modifier.height(8.dp))
            accounts.forEach { (label, creds) ->
                Row(
                    modifier = Modifier.fillMaxWidth().clickable { onPick(creds.first, creds.second) }.padding(vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(label, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                    Text(creds.first, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                }
            }
        }
    }
}
