package com.tecsup.authfirebaseapp.ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.google.firebase.auth.FirebaseAuth
import com.tecsup.authfirebaseapp.data.model.Curso
import com.tecsup.authfirebaseapp.data.repository.CursoRepository

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onLogout: () -> Unit,
    onProfile: () -> Unit,
    onCourseDetail: (String) -> Unit
) {
    val auth = FirebaseAuth.getInstance()
    val user = auth.currentUser
    val photoUrl = user?.photoUrl?.toString() ?: ""
    val email = user?.email ?: "Usuario"
    val repo = remember { CursoRepository() }
    var nombre by remember { mutableStateOf("") }
    var descripcion by remember { mutableStateOf("") }
    var cursos by remember { mutableStateOf(listOf<Curso>()) }
    var mensaje by remember { mutableStateOf("") }
    var editandoId by remember { mutableStateOf<String?>(null) }

    fun cargarCursos() {
        repo.listarCursosUsuario { cursos = it }
    }

    LaunchedEffect(email, mensaje) { cargarCursos() }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Mis Cursos – App con Autenticación y CRUD en la Nube", fontWeight = FontWeight.Bold) },
                actions = {
                    IconButton(onClick = onProfile) {
                        if (photoUrl.isNotBlank()) {
                            AsyncImage(
                                model = photoUrl,
                                contentDescription = "Foto de perfil",
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                            )
                        } else {
                            Icon(
                                Icons.Default.AccountCircle,
                                contentDescription = "Perfil",
                                modifier = Modifier.size(40.dp)
                            )
                        }
                    }
                }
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
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                Text("Bienvenido/a 👋", style = MaterialTheme.typography.headlineMedium)
                Spacer(Modifier.height(4.dp))
                Text("Sesión iniciada como: $email", color = MaterialTheme.colorScheme.secondary)
                Spacer(Modifier.height(16.dp))

                Button(
                    onClick = {
                        auth.signOut()
                        onLogout()
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Cerrar sesión")
                }

                Spacer(Modifier.height(24.dp))

                // Formulario para agregar/editar cursos
                ElevatedCard(modifier = Modifier.fillMaxWidth()) {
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
                                        repo.agregarCurso(nombre, descripcion) {
                                            mensaje = "Curso registrado correctamente"
                                            nombre = ""
                                            descripcion = ""
                                            cargarCursos()
                                        }
                                    } else {
                                        repo.actualizarCurso(editandoId!!, nombre, descripcion) {
                                            mensaje = "Curso actualizado correctamente"
                                            nombre = ""
                                            descripcion = ""
                                            editandoId = null
                                            cargarCursos()
                                        }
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
                Text("Tus cursos", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold))
                Spacer(Modifier.height(8.dp))
                LazyColumn(modifier = Modifier.fillMaxWidth()) {
                    items(cursos) { curso ->
                        ElevatedCard(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(curso.nombre, style = MaterialTheme.typography.titleMedium)
                                Spacer(Modifier.height(4.dp))
                                Text(curso.descripcion, style = MaterialTheme.typography.bodyMedium)

                                Spacer(Modifier.height(10.dp))
                                Row(
                                    Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    TextButton(onClick = { onCourseDetail(curso.id) }) {
                                        Text("Ver/Editar")
                                    }
                                    TextButton(onClick = {
                                        repo.eliminarCurso(curso.id) {
                                            mensaje = "Curso eliminado correctamente"
                                            cargarCursos()
                                        }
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