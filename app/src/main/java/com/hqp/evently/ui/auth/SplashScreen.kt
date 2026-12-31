package com.hqp.evently.ui.auth

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.hqp.evently.R
import com.hqp.evently.ui.components.StatusBarIcons
import com.hqp.evently.ui.theme.Green700
import kotlinx.coroutines.delay

private const val SPLASH_DURATION_MS = 650L

@Composable
fun SplashScreen(isAuthenticated: Boolean, onNavigate: (String) -> Unit) {
    StatusBarIcons(onDarkArtwork = true)
    LaunchedEffect(Unit) {
        delay(SPLASH_DURATION_MS)
        onNavigate(if (isAuthenticated) "home" else "login")
    }

    Column(
        modifier = Modifier.fillMaxSize().background(Green700),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Image(painterResource(R.drawable.ic_logo), contentDescription = null, Modifier.size(88.dp))
        Spacer(Modifier.height(16.dp))
        Text(stringResource(R.string.app_name), style = MaterialTheme.typography.displayMedium, color = Color.White)
        Text("Découvrez, réservez, organisez", style = MaterialTheme.typography.bodyLarge, color = Color.White)
    }
}
