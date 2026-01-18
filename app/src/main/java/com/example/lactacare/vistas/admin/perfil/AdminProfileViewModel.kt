package com.example.lactacare.vistas.admin.perfil

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.lactacare.datos.local.SessionManager
import com.example.lactacare.dominio.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay
import javax.inject.Inject
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Base64
import java.io.ByteArrayOutputStream

data class AdminProfileUiState(
    val isLoading: Boolean = false,
    val nombre: String = "Cargando...",
    val nombreCompleto: String = "",
    val primerNombre: String = "",
    val cedula: String = "",
    val correo: String = "", // De SessionManager, no del DTO
    val telefono: String = "", // No disponible en backend
    val fechaNacimiento: String = "",
    val imagenPerfil: String? = null,
    val rol: String = "Administrador",
    val isEditing: Boolean = false,
    val nombreError: String? = null,
    val telefonoError: String? = null,
    val error: String? = null,
    val successMessage: String? = null,
    val sessionClosed: Boolean = false
)

@HiltViewModel
class AdminProfileViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(AdminProfileUiState())
    val uiState = _uiState.asStateFlow()

    init {
        cargarPerfil()
    }

    private fun cargarPerfil() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)

            val nombreLocal = sessionManager.userName.first() ?: "Administrador"
            val correoLocal = sessionManager.userEmail.first() ?: ""
            
            _uiState.value = _uiState.value.copy(
                nombre = nombreLocal,
                correo = correoLocal,
                rol = "Administrador"
            )

            // Cargar datos completos del backend
            val result = authRepository.getUserProfile()
            
            if (result.isSuccess) {
                val profile = result.getOrThrow()
                val nombreCompleto = "${profile.primerNombre} ${profile.apellido}"
                
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    nombre = nombreCompleto,
                    nombreCompleto = nombreCompleto,
                    primerNombre = profile.primerNombre,
                    cedula = profile.cedula,
                    fechaNacimiento = profile.fechaNacimiento,
                    imagenPerfil = profile.imagen, // Campo correcto del DTO
                    rol = "Administrador"
                )
            } else {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = "No se pudo sincronizar el perfil completo"
                )
            }
        }
    }

    fun toggleEditing() {
        _uiState.value = _uiState.value.copy(
            isEditing = !_uiState.value.isEditing,
            nombreError = null,
            telefonoError = null
        )
    }

    fun actualizarPerfil(nombre: String, telefono: String, imagenBase64: String?) {
        // Validar nombre
        if (nombre.isBlank()) {
            _uiState.value = _uiState.value.copy(nombreError = "El nombre no puede estar vacío")
            return
        }
        if (!nombre.all { it.isLetter() || it.isWhitespace() }) {
            _uiState.value = _uiState.value.copy(nombreError = "El nombre solo puede contener letras")
            return
        }

        // Nota: El backend no soporta actualización de teléfono
        // Solo se actualiza nombre e imagen

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, nombreError = null, telefonoError = null)

            // Comprimir imagen si existe
            val imagenComprimida = imagenBase64?.let { comprimirImagen(it) }

            val result = authRepository.updateUserProfile(
                nombre = nombre,
                imagenBase64 = imagenComprimida
            )

            if (result.isSuccess) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    isEditing = false,
                    primerNombre = nombre,
                    imagenPerfil = imagenComprimida ?: _uiState.value.imagenPerfil,
                    nombreCompleto = "$nombre ${_uiState.value.nombreCompleto.split(" ").getOrNull(1) ?: ""}",
                    successMessage = "Perfil actualizado correctamente"
                )
                // Esperar un momento para asegurar que la imagen se guarde completamente
                delay(500)
                // Recargar perfil para obtener datos actualizados del servidor
                cargarPerfil()
            } else {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = result.exceptionOrNull()?.message ?: "Error al actualizar perfil"
                )
            }
        }
    }

    /**
     * Comprime una imagen Base64 para reducir su tamaño
     * - Redimensiona a máximo 200x200px (ajustado para BD)
     * - Comprime a JPEG 50% (ajustado para BD)
     * - Redimensiona a máximo 400x400px
     * - Comprime a JPEG 70%
     */
    private fun comprimirImagen(base64: String): String {
        return try {
            val imageBytes = Base64.decode(base64, Base64.DEFAULT)
            val bitmap = BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.size)

            // Redimensionar a tamaño óptimo (400x400)
            val maxWidth = 400
            val maxHeight = 400

            val scaledBitmap = if (bitmap.width > maxWidth || bitmap.height > maxHeight) {
                val scale = minOf(
                    maxWidth.toFloat() / bitmap.width,
                    maxHeight.toFloat() / bitmap.height
                )
                Bitmap.createScaledBitmap(
                    bitmap,
                    (bitmap.width * scale).toInt(),
                    (bitmap.height * scale).toInt(),
                    true
                )
            } else bitmap

            // Comprimir a JPEG 70% (mejor calidad)
            val outputStream = ByteArrayOutputStream()
            scaledBitmap.compress(Bitmap.CompressFormat.JPEG, 70, outputStream)
            val compressedBytes = outputStream.toByteArray()

            // Convertir de vuelta a Base64
            Base64.encodeToString(compressedBytes, Base64.NO_WRAP)
        } catch (e: Exception) {
            // Si falla la compresión, retornar la imagen original
            base64
        }
    }

    fun clearMessages() {
        _uiState.value = _uiState.value.copy(error = null, successMessage = null)
    }

    fun cerrarSesion() {
        viewModelScope.launch {
            try {
                authRepository.logout()
            } catch (e: Exception) {
                // Ignorar error de red al salir
            }
            sessionManager.clearSession()
            _uiState.value = _uiState.value.copy(sessionClosed = true)
        }
    }
}
