package com.tecsup.authfirebaseapp.ui.screen

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.EmailAuthProvider
import com.google.firebase.auth.UserProfileChangeRequest
import coil.compose.AsyncImage

@Composable
fun ProfileScreen(
    onBack: () -> Unit
) {
    val auth = FirebaseAuth.getInstance()
    val user = auth.currentUser
    val context = LocalContext.current

    var nombreUsuario by remember { mutableStateOf(user?.displayName ?: "") }
    var photoUrl by remember { mutableStateOf(user?.photoUrl?.toString() ?: "") }
    var currentPassword by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Editar perfil", style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(16.dp))

        // Foto de perfil (URL)
        if (photoUrl.isNotBlank()) {
            AsyncImage(model = photoUrl, contentDescription = "Foto de perfil", modifier = Modifier.size(96.dp))
        } else {
            Icon(Icons.Default.AccountCircle, "Perfil", modifier = Modifier.size(96.dp))
        }
        OutlinedTextField(
            value = photoUrl,
            onValueChange = { photoUrl = it },
            label = { Text("URL foto de perfil") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(8.dp))
        Button(
            onClick = {
                val profileUpdates = UserProfileChangeRequest.Builder()
                    .setPhotoUri(android.net.Uri.parse(photoUrl))
                    .build()
                user?.updateProfile(profileUpdates)
                    ?.addOnSuccessListener { message = "Foto de perfil actualizada" }
                    ?.addOnFailureListener { ex -> message = "Error al actualizar foto: ${ex.message}" }
            },
            enabled = photoUrl.isNotBlank(),
            modifier = Modifier.fillMaxWidth()
        ) { Text("Actualizar foto") }

        Spacer(Modifier.height(16.dp))

        // Mostrar y cambiar nombre de usuario
        OutlinedTextField(
            value = nombreUsuario,
            onValueChange = { nombreUsuario = it },
            label = { Text("Nombre de usuario") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(8.dp))
        Button(
            onClick = {
                val profileUpdates = UserProfileChangeRequest.Builder()
                    .setDisplayName(nombreUsuario)
                    .build()
                user?.updateProfile(profileUpdates)
                    ?.addOnSuccessListener { message = "Nombre actualizado correctamente" }
                    ?.addOnFailureListener { ex -> message = "Error al actualizar nombre: ${ex.message}" }
            },
            enabled = nombreUsuario.isNotBlank(),
            modifier = Modifier.fillMaxWidth()
        ) { Text("Actualizar nombre") }

        Spacer(Modifier.height(16.dp))

        // Cambiar contraseña
        OutlinedTextField(
            value = currentPassword,
            onValueChange = { currentPassword = it },
            label = { Text("Contraseña actual") },
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = newPassword,
            onValueChange = { newPassword = it },
            label = { Text("Nueva contraseña") },
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(8.dp))
        Button(
            onClick = {
                val credential = EmailAuthProvider.getCredential(user?.email ?: "", currentPassword)
                user?.reauthenticate(credential)
                    ?.addOnSuccessListener {
                        user.updatePassword(newPassword)
                            .addOnSuccessListener {
                                message = "Contraseña actualizada correctamente"
                                newPassword = ""
                                currentPassword = ""
                            }
                            .addOnFailureListener { ex ->
                                message = "Error al actualizar contraseña: ${ex.message}"
                            }
                    }
                    ?.addOnFailureListener { ex ->
                        message = "Error de autenticación: ${ex.message}"
                    }
            },
            enabled = newPassword.length >= 6 && currentPassword.isNotBlank(),
            modifier = Modifier.fillMaxWidth()
        ) { Text("Actualizar contraseña") }

        Spacer(Modifier.height(16.dp))
        if (message.isNotEmpty())
            Text(message, color = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.height(16.dp))
        Button(onClick = onBack, modifier = Modifier.fillMaxWidth()) {
            Text("Volver")
        }
    }
}
