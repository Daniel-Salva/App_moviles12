package com.tecsup.authfirebaseapp.ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

data class Curso(val id: String = "", val nombre: String = "", val descripcion: String = "")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onLogout: () -> Unit
) {
    val auth = FirebaseAuth.getInstance()
    val db = FirebaseFirestore.getInstance()
    val usuarioId = auth.currentUser?.uid ?: ""
    val email = auth.currentUser?.email ?: "Usuario"

    var nombre by remember { mutableStateOf("") }
    var descripcion by remember { mutableStateOf("") }
    var cursos by remember { mutableStateOf(listOf<Curso>()) }
    var mensaje by remember { mutableStateOf("") }
    var editandoId by remember { mutableStateOf<String?>(null) }

    // Cargar cursos
    fun cargarCursos() {
        if (usuarioId.isNotEmpty()) {
            db.collection("cursos")
                .whereEqualTo("usuarioId", usuarioId)
                .get()
                .addOnSuccessListener { result ->
                    cursos = result.documents.map { doc ->
                        Curso(
                            id = doc.id,
                            nombre = doc.getString("nombre") ?: "",
                            descripcion = doc.getString("descripcion") ?: ""
                        )
                    }
                }
        }
    }
    LaunchedEffect(usuarioId, mensaje) { cargarCursos() }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Mis Cursos", fontWeight = FontWeight.Bold) }
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Bienvenido/a 👋", style = MaterialTheme.typography.headlineMedium)
                Spacer(Modifier.height(4.dp))
                Text("Sesión iniciada como: $email", color = MaterialTheme.colorScheme.secondary)
                Spacer(Modifier.height(16.dp))
                Button(
                    onClick = {
                        auth.signOut()
                        onLogout()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF3366FF))
                ) {
                    Text("Cerrar sesión", color = Color.White)
                }
                Spacer(Modifier.height(24.dp))

                // Formulario para añadir o editar cursos
                ElevatedCard(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(MaterialTheme.colorScheme.primaryContainer)
                ) {
                    Column(Modifier.padding(16.dp)) {
                        OutlinedTextField(
                            value = nombre,
                            onValueChange = { nombre = it },
                            label = { Text("Nombre del curso") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = descripcion,
                            onValueChange = { descripcion = it },
                            label = { Text("Descripción") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(
                            onClick = {
                                if (nombre.isNotBlank() && descripcion.isNotBlank()) {
                                    if (editandoId == null) {
                                        val curso = hashMapOf(
                                            "nombre" to nombre,
                                            "descripcion" to descripcion,
                                            "usuarioId" to usuarioId
                                        )
                                        db.collection("cursos").add(curso)
                                            .addOnSuccessListener {
                                                mensaje = "Curso registrado correctamente"
                                                nombre = ""
                                                descripcion = ""
                                                cargarCursos()
                                            }
                                            .addOnFailureListener { mensaje = "Error al registrar curso" }
                                    } else {
                                        db.collection("cursos").document(editandoId!!)
                                            .set(
                                                hashMapOf(
                                                    "nombre" to nombre,
                                                    "descripcion" to descripcion,
                                                    "usuarioId" to usuarioId
                                                )
                                            ).addOnSuccessListener {
                                                mensaje = "Curso actualizado correctamente"
                                                nombre = ""
                                                descripcion = ""
                                                editandoId = null
                                                cargarCursos()
                                            }
                                            .addOnFailureListener { mensaje = "Error al actualizar curso" }
                                    }
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(if (editandoId == null) "Registrar curso" else "Guardar cambios")
                        }
                        if (mensaje.isNotEmpty()) {
                            Spacer(Modifier.height(8.dp))
                            Text(mensaje, color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }

                Spacer(Modifier.height(24.dp))

                // Lista de cursos
                Text(
                    "Tus cursos",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                )
                Spacer(Modifier.height(8.dp))

                LazyColumn(modifier = Modifier.fillMaxWidth()) {
                    items(cursos) { curso ->
                        ElevatedCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            colors = CardDefaults.cardColors(MaterialTheme.colorScheme.surfaceVariant),
                            elevation = CardDefaults.cardElevation(4.dp)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(curso.nombre, style = MaterialTheme.typography.titleMedium)
                                Spacer(Modifier.height(4.dp))
                                Text(curso.descripcion, style = MaterialTheme.typography.bodyMedium)
                                Spacer(Modifier.height(10.dp))
                                Row(
                                    Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End
                                ) {
                                    TextButton(onClick = {
                                        nombre = curso.nombre
                                        descripcion = curso.descripcion
                                        editandoId = curso.id
                                    }) {
                                        Text("Editar")
                                    }
                                    Spacer(Modifier.width(8.dp))
                                    TextButton(onClick = {
                                        db.collection("cursos").document(curso.id)
                                            .delete()
                                            .addOnSuccessListener {
                                                mensaje = "Curso eliminado correctamente"
                                                cargarCursos()
                                            }
                                            .addOnFailureListener { mensaje = "Error al eliminar curso" }
                                    }) {
                                        Text("Eliminar", color = MaterialTheme.colorScheme.error)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
