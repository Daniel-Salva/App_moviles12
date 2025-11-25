package com.tecsup.authfirebaseapp.ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.tecsup.authfirebaseapp.data.repository.CursoRepository

@Composable
fun CourseDetailScreen(
    courseId: String,
    onBack: () -> Unit
) {
    val repo = remember { CursoRepository() }
    var nombre by remember { mutableStateOf("") }
    var descripcion by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }

    // Cargar información del curso por el ID
    LaunchedEffect(courseId) {
        repo.listarCursosUsuario { lista ->
            lista.find { it.id == courseId }?.let {
                nombre = it.nombre
                descripcion = it.descripcion
            }
        }
    }

    Column(Modifier.fillMaxWidth().padding(24.dp)) {
        Text("Detalle de curso", style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(16.dp))
        OutlinedTextField(
            value = nombre,
            onValueChange = { nombre = it },
            label = { Text("Nombre") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = descripcion,
            onValueChange = { descripcion = it },
            label = { Text("Descripción") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(8.dp))
        Button(onClick = {
            repo.actualizarCurso(courseId, nombre, descripcion) {
                message = "Curso actualizado correctamente"
            }
        }, modifier = Modifier.fillMaxWidth()) {
            Text("Guardar cambios")
        }
        Spacer(Modifier.height(8.dp))
        Button(onClick = {
            repo.eliminarCurso(courseId) {
                message = "Curso eliminado correctamente"
                onBack()
            }
        }, modifier = Modifier.fillMaxWidth()) {
            Text("Eliminar curso")
        }
        Spacer(Modifier.height(16.dp))
        if (message.isNotEmpty()) Text(message, color = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.height(16.dp))
        Button(onClick = onBack, modifier = Modifier.fillMaxWidth()) {
            Text("Volver")
        }
    }
}
