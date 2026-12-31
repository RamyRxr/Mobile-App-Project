package com.hqp.evently.ui.auth

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.hqp.evently.R
import com.hqp.evently.data.db.DatabaseContract.DemoAccounts
import com.hqp.evently.ui.components.EventPoster
import com.hqp.evently.ui.components.EventlyTextField
import com.hqp.evently.ui.components.PasswordField
import com.hqp.evently.ui.components.PrimaryButton
import com.hqp.evently.ui.components.ScreenTitle
import com.hqp.evently.ui.components.StatusBarIcons
import com.hqp.evently.util.Validators

@Composable
fun LoginScreen(viewModel: AuthViewModel, onRegisterClick: () -> Unit) {
    val email by viewModel.loginEmail.collectAsState()
    val password by viewModel.loginPassword.collectAsState()
    val errors by viewModel.loginErrors.collectAsState()
    val loading by viewModel.isLoading.collectAsState()

    StatusBarIcons(onDarkArtwork = true)
    Column(Modifier.fillMaxSize().imePadding().verticalScroll(rememberScrollState())) {
        BrandHeader()
        Column(
            Modifier.padding(horizontal = 24.dp).navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Spacer(Modifier.height(12.dp))
            ScreenTitle("Connexion")
            EventlyTextField(
                value = email,
                onValueChange = viewModel::setLoginEmail,
                label = "Adresse e-mail",
                error = errors[Validators.FIELD_EMAIL],
                keyboardType = KeyboardType.Email
            )
            PasswordField(
                value = password,
                onValueChange = viewModel::setLoginPassword,
                label = "Mot de passe",
                error = errors[Validators.FIELD_PASSWORD],
                imeAction = ImeAction.Done,
                onImeDone = viewModel::login
            )
            PrimaryButton("Se connecter", onClick = viewModel::login, loading = loading)
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Pas encore de compte ?", style = MaterialTheme.typography.bodyMedium)
                TextButton(onClick = onRegisterClick) { Text("Créer un compte") }
            }
            DemoAccounts(
                onPick = { demoEmail, demoPassword ->
                    viewModel.setLoginEmail(demoEmail)
                    viewModel.setLoginPassword(demoPassword)
                }
            )
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun BrandHeader() {
    Box(Modifier.fillMaxWidth().height(220.dp)) {
        // An unknown category falls back to the brand colours.
        EventPoster(category = "", seed = 1, modifier = Modifier.matchParentSize(), quiet = true)
        Row(
            Modifier.align(Alignment.BottomStart).statusBarsPadding().padding(24.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Image(painterResource(R.drawable.ic_logo), contentDescription = null, Modifier.size(48.dp))
            Text(stringResource(R.string.app_name), style = MaterialTheme.typography.displayMedium, color = Color.White)
        }
    }
}

@Composable
private fun DemoAccounts(onPick: (String, String) -> Unit) {
    val accounts = listOf(
        Triple("Client", DemoAccounts.CLIENT_EMAIL, DemoAccounts.CLIENT_PASSWORD),
        Triple("Organisateur", DemoAccounts.ORGANIZER_EMAIL, DemoAccounts.ORGANIZER_PASSWORD),
        Triple("Administrateur", DemoAccounts.ADMIN_EMAIL, DemoAccounts.ADMIN_PASSWORD)
    )
    Column {
        Text("Comptes de démonstration", style = MaterialTheme.typography.titleSmall)
        Text(
            "Touchez un compte pour préremplir le formulaire.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(8.dp))
        Column(Modifier.clip(MaterialTheme.shapes.medium).background(MaterialTheme.colorScheme.surface)) {
            accounts.forEachIndexed { index, (label, email, password) ->
                if (index > 0) HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(role = Role.Button) { onPick(email, password) }
                        .heightIn(min = 48.dp)
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(label, style = MaterialTheme.typography.labelLarge)
                    Text(
                        email,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
