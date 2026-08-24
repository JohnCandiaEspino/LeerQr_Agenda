package com.ejemplo.leerqragenda.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.ejemplo.leerqragenda.data.ContactInfo
import com.ejemplo.leerqragenda.data.ContactRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking

data class ContactosUiState(
    val contactos: List<ContactInfo> = emptyList(),
    val cargando: Boolean = false,
    val textoQr: String = "",
    val resultadosBusqueda: List<ContactInfo> = emptyList(),
    val busquedaRealizada: Boolean = false
)

class ContactosViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = ContactRepository(application.contentResolver)

    private val _uiState = MutableStateFlow(ContactosUiState())
    val uiState: StateFlow<ContactosUiState> = _uiState

    init {
        cargarContactos()
    }

    private fun cargarContactos() {
        _uiState.value = _uiState.value.copy(cargando = true)
        viewModelScope.launch(Dispatchers.IO) {
            val contactos = repository.obtenerTodosLosContactos()
            _uiState.value = _uiState.value.copy(
                contactos = contactos,
                cargando = false
            )
        }
    }

    fun buscarPorQr(texto: String) {
        _uiState.value = _uiState.value.copy(
            textoQr = texto,
            busquedaRealizada = false,
            resultadosBusqueda = emptyList()
        )
        viewModelScope.launch(Dispatchers.IO) {
            val resultados = repository.buscarPorNota(texto)
            _uiState.value = _uiState.value.copy(
                resultadosBusqueda = resultados,
                busquedaRealizada = true
            )
        }
    }

    fun buscarPorQrSync(texto: String): List<ContactInfo> {
        return runBlocking(Dispatchers.IO) {
            repository.buscarPorNota(texto)
        }
    }

    fun limpiarBusqueda() {
        _uiState.value = _uiState.value.copy(
            textoQr = "",
            resultadosBusqueda = emptyList(),
            busquedaRealizada = false
        )
    }
}
