package com.tecsup.authfirebaseapp.data.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.tecsup.authfirebaseapp.data.model.Curso

class CursoRepository {
    private val db = FirebaseFirestore.getInstance()

    fun guardarCurso(nombre: String, descripcion: String, onSuccess: () -> Unit) {
        val usuarioId = FirebaseAuth.getInstance().currentUser?.uid ?: return
        val curso = hashMapOf(
            "nombre" to nombre,
            "descripcion" to descripcion,
            "usuarioId" to usuarioId
        )
        db.collection("cursos").add(curso).addOnSuccessListener { onSuccess() }
    }

    // Listar sólo cursos del usuario
    fun obtenerCursosUsuario(onComplete: (List<Curso>) -> Unit) {
        val usuarioId = FirebaseAuth.getInstance().currentUser?.uid ?: return
        db.collection("cursos")
            .whereEqualTo("usuarioId", usuarioId)
            .get()
            .addOnSuccessListener { result ->
                val lista = result.documents.map { doc ->
                    Curso(
                        id = doc.id,
                        nombre = doc.getString("nombre") ?: "",
                        descripcion = doc.getString("descripcion") ?: ""
                    )
                }
                onComplete(lista)
            }
    }

    fun actualizarCurso(cursoId: String, nombre: String, descripcion: String, onSuccess: () -> Unit) {
        val usuarioId = FirebaseAuth.getInstance().currentUser?.uid ?: return
        val cursoActualizado = hashMapOf(
            "nombre" to nombre,
            "descripcion" to descripcion,
            "usuarioId" to usuarioId
        )
        db.collection("cursos").document(cursoId).set(cursoActualizado).addOnSuccessListener { onSuccess() }
    }

    fun eliminarCurso(cursoId: String, onSuccess: () -> Unit) {
        db.collection("cursos").document(cursoId).delete().addOnSuccessListener { onSuccess() }
    }
}
