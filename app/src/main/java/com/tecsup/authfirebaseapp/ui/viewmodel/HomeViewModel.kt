package com.tecsup.authfirebaseapp.ui.viewmodel

import androidx.lifecycle.ViewModel
import com.tecsup.authfirebaseapp.data.model.Curso
import com.tecsup.authfirebaseapp.data.repository.CursoRepository
import androidx.compose.runtime.mutableStateListOf

class HomeViewModel: ViewModel() {
    val cursos = mutableStateListOf<Curso>()
    private val repo = CursoRepository()
    fun cargarCursos() = repo.listarCursosUsuario { cursos.clear(); cursos.addAll(it) }
    fun agregarCurso(nombre: String, descripcion: String) = repo.agregarCurso(nombre, descripcion) { cargarCursos() }
    fun actualizarCurso(id: String, nombre: String, descripcion: String) = repo.actualizarCurso(id, nombre, descripcion) { cargarCursos() }
    fun eliminarCurso(id: String) = repo.eliminarCurso(id) { cargarCursos() }
}
