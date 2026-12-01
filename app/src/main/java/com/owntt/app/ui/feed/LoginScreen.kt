package com.owntt.app.ui.feed

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.owntt.app.ui.theme.PinkAccent

/**
 * Pantalla de inicio: conectar una cuenta de TikTok introduciendo solo el
 * **nombre de usuario**. No se pide ni guarda contraseña ni ningún dato
 * personal: solo se accede a la página pública de la cuenta para mostrar
 * sus videos. También permite probar con videos de muestra.
 */
@Composable
fun LoginScreen(
    isLoading: Boolean,
    onConnect: (String) -> Unit,
    onUseDemo: () -> Unit,
) {
    var username by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(
            imageVector = Icons.Filled.Videocam,
            contentDescription = null,
            tint = PinkAccent,
            modifier = Modifier.padding(bottom = 16.dp),
        )
        Text(
            text = "OwnTT",
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Bold,
            color = Color.White,
        )
        Text(
            text = "Conecta tu cuenta de TikTok para ver tu feed de videos " +
                "verticales a pantalla completa.",
            color = Color.White.copy(alpha = 0.8f),
            modifier = Modifier.padding(top = 8.dp, bottom = 32.dp),
        )

        OutlinedTextField(
            value = username,
            onValueChange = { username = it },
            label = { Text("Nombre de usuario de TikTok") },
            singleLine = true,
            enabled = !isLoading,
            modifier = Modifier.fillMaxWidth(),
        )

        Button(
            onClick = { onConnect(username) },
            enabled = !isLoading && username.isNotBlank(),
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp),
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.padding(end = 8.dp),
                    strokeWidth = 2.dp,
                    color = Color.White,
                )
            }
            Text(if (isLoading) "Conectando…" else "Conectar cuenta")
        }

        TextButton(
            onClick = onUseDemo,
            enabled = !isLoading,
            modifier = Modifier.padding(top = 8.dp),
        ) {
            Text("Probar con videos de muestra")
        }

        Text(
            text = "Solo se usa el nombre de usuario público de TikTok. " +
                "No se pide ni guarda contraseña ni datos personales.",
            color = Color.White.copy(alpha = 0.5f),
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.padding(top = 24.dp),
        )
    }
}
