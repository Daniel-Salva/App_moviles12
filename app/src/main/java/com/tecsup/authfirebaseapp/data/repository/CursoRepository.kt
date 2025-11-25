package com.tecsup.authfirebaseapp.data.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.tecsup.authfirebaseapp.data.model.Curso

class CursoRepository {
    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    fun agregarCurso(nombre: String, descripcion: String, onComplete: () -> Unit) {
        val usuarioId = auth.currentUser?.uid ?: return
        val curso = hashMapOf("nombre" to nombre, "descripcion" to descripcion, "usuarioId" to usuarioId)
        db.collection("cursos").add(curso).addOnSuccessListener { onComplete() }
    }
    fun listarCursosUsuario(onComplete: (List<Curso>) -> Unit) {
        val usuarioId = auth.currentUser?.uid ?: return
        db.collection("cursos")
            .whereEqualTo("usuarioId", usuarioId)
            .get()
            .addOnSuccessListener { result ->
                val lista = result.documents.map { doc ->
                    Curso(doc.id, doc.getString("nombre") ?: "", doc.getString("descripcion") ?: "")
                }
                onComplete(lista)
            }
    }
    fun actualizarCurso(id: String, nombre: String, descripcion: String, onComplete: () -> Unit) {
        val usuarioId = auth.currentUser?.uid ?: return
        val cursoActualizado = hashMapOf("nombre" to nombre, "descripcion" to descripcion, "usuarioId" to usuarioId)
        db.collection("cursos").document(id).set(cursoActualizado).addOnSuccessListener { onComplete() }
    }
    fun eliminarCurso(id: String, onComplete: () -> Unit) {
        db.collection("cursos").document(id).delete().addOnSuccessListener { onComplete() }
    }
}
