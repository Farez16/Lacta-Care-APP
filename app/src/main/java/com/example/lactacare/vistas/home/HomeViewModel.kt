package com.example.lactacare.vistas.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.lactacare.datos.local.SessionManager
import com.example.lactacare.datos.repository.AdminRepository
import com.example.lactacare.dominio.repository.AuthRepository
import com.example.lactacare.dominio.model.DashboardAdminStats
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject
import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext

// Estado de la UI
data class HomeUiState(
    val nombreUsuario: String = "Cargando...",
    val primerNombre: String? = null,
    val primerApellido: String? = null,
    val imagenPerfil: String? = null,
    val userId: Long? = null,
    val isLoading: Boolean = false,
    // Campo nuevo para filtro seleccionado
    val filtroActual: String = "Mes",
    val adminStats: DashboardAdminStats? = null,
    val mensaje: String? = null
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val sessionManager: SessionManager,
    private val adminRepository: com.example.lactacare.datos.repository.AdminRepository,
    private val authRepository: AuthRepository,
    @ApplicationContext private val context: Context
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState = _uiState.asStateFlow()
    
    private val pdfService = com.example.lactacare.servicios.PdfService(context)
    
    fun generarReporte() {
         viewModelScope.launch {
             _uiState.value = _uiState.value.copy(isLoading = true)
             val result = pdfService.generarReporte(_uiState.value.adminStats)
             if (result.isSuccess) {
                 val file = result.getOrNull()
                 _uiState.value = _uiState.value.copy(isLoading = false, mensaje = "Reporte guardado en Descargas: ${file?.name}")
             } else {
                 _uiState.value = _uiState.value.copy(isLoading = false, mensaje = "Error al generar reporte: ${result.exceptionOrNull()?.message}")
             }
         }
    }
    
    fun onFilterChanged(nuevoFiltro: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(filtroActual = nuevoFiltro, isLoading = true)
            // Recargamos stats con el filtro
            val stats = adminRepository.obtenerEstadisticas(nuevoFiltro)
            _uiState.value = _uiState.value.copy(
                adminStats = stats,
                isLoading = false
            )
        }
    }

    fun limpiarMensaje() {
        _uiState.value = _uiState.value.copy(mensaje = null)
    }

    init {
        cargarDatos()
    }

    fun cargarDatos() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)

            // 1. Obtenemos nombre y rol de la sesión local
            val nombreCompleto = sessionManager.userName.first() ?: "Usuario"
            val nombre = nombreCompleto.split(" ").firstOrNull() ?: nombreCompleto
            val rol = sessionManager.userRole.first() ?: "PACIENTE"
            val userId = sessionManager.userId.first()

            // 2. Lógica según el Rol
            if (rol == "ADMINISTRADOR") {
                // Cargar perfil completo del backend
                val profileResult = authRepository.getUserProfile()
                if (profileResult.isSuccess) {
                    val profile = profileResult.getOrNull()
                    _uiState.value = _uiState.value.copy(
                        primerNombre = profile?.primerNombre,
                        primerApellido = profile?.apellido,
                        imagenPerfil = profile?.imagen
                    )
                }
                
                // Si es Admin, pedimos las estadísticas a la API
                val stats = adminRepository.obtenerEstadisticas("Mes") // Default
                _uiState.value = _uiState.value.copy(
                    nombreUsuario = nombre,
                    userId = userId,
                    adminStats = stats,
                    isLoading = false
                )
            } else {
                // Si es Paciente o Doctor, por ahora solo mostramos el nombre
                _uiState.value = _uiState.value.copy(
                    nombreUsuario = nombre,
                    userId = userId,
                    isLoading = false
                )
            }
        }
    }

    fun cerrarSesion() {
        viewModelScope.launch {
            sessionManager.clearSession()
        }
    }
}