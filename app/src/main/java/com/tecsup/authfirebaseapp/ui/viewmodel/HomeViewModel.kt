package com.tecsup.authfirebaseapp.ui.viewmodel

import androidx.lifecycle.ViewModel
import com.tecsup.authfirebaseapp.data.model.Curso
import com.tecsup.authfirebaseapp.data.repository.CursoRepository
import androidx.compose.runtime.mutableStateListOf

class HomeViewModel: ViewModel() {
    val cursos = mutableStateListOf<Curso>()
    private val repo = CursoRepository()

    fun listarCursos() {
        repo.obtenerCursosUsuario { lista ->
            cursos.clear()
            cursos.addAll(lista)
        }
    }

    fun agregarCurso(nombre: String, descripcion: String) {
        repo.guardarCurso(nombre, descripcion) { listarCursos() }
    }

    fun actualizarCurso(id: String, nombre: String, descripcion: String) {
        repo.actualizarCurso(id, nombre, descripcion) { listarCursos() }
    }

    fun eliminarCurso(id: String) {
        repo.eliminarCurso(id) { listarCursos() }
    }
}
