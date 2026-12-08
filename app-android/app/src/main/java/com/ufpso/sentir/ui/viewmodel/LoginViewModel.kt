package com.ufpso.sentir.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ufpso.sentir.datos.SentirRepositorio
import com.ufpso.sentir.datos.mensajeError
import kotlinx.coroutines.launch
import retrofit2.HttpException

class LoginViewModel : ViewModel() {

    var correo by mutableStateOf("gestion.riesgo@ocana.gov.co")
    var clave by mutableStateOf("")
    var cargando by mutableStateOf(false)
        private set
    var error by mutableStateOf<String?>(null)
        private set

    fun ingresar(onListo: () -> Unit) {
        if (correo.isBlank() || clave.isBlank()) {
            error = "Escribe tu correo y tu contraseña"
            return
        }
        cargando = true
        error = null
        viewModelScope.launch {
            try {
                SentirRepositorio.iniciarSesion(correo.trim(), clave)
                onListo()
            } catch (e: HttpException) {
                error = if (e.code() == 401) "Correo o contraseña incorrectos" else mensajeError(e)
            } catch (e: Exception) {
                error = mensajeError(e)
            }
            cargando = false
        }
    }
}
