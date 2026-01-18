package com.example.lactacare.vistas.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.LocalTime

/**
 * Header de saludo unificado para las tres pantallas Home (Paciente, Doctor, Admin)
 * 
 * @param primerNombre Primer nombre del usuario
 * @param primerApellido Primer apellido del usuario
 * @param fotoPerfil URL o Base64 de la foto de perfil (null para usar ícono por defecto)
 * @param colorRol Color característico del rol (MomPrimary, DoctorPrimary, AdminPrimary)
 * @param iconoRolPorDefecto Ícono a mostrar cuando no hay foto de perfil
 * @param onRefresh Callback para refrescar datos (opcional)
 * @param isRefreshing Estado de carga del refresh
 */
@Composable
fun HeaderSaludoUnificado(
    primerNombre: String?,
    primerApellido: String?,
    fotoPerfil: String?,
    colorRol: Color,
    iconoRolPorDefecto: ImageVector = Icons.Default.Person,
    onRefresh: (() -> Unit)? = null,
    isRefreshing: Boolean = false
) {
    val saludo = obtenerSaludoDinamico()
    val nombreMostrar = buildString {
        append(primerNombre ?: "Usuario")
        if (!primerApellido.isNullOrBlank()) {
            append(" $primerApellido")
        }
    }
    
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = colorRol
        ),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                // Foto de perfil o ícono por defecto
                if (fotoPerfil != null && fotoPerfil.isNotEmpty()) {
                    // Decodificar Base64 a Bitmap
                    val bitmap = remember(fotoPerfil) {
                        try {
                            // Remover prefijo si existe
                            val base64String = if (fotoPerfil.startsWith("data:image")) {
                                fotoPerfil.substringAfter("base64,")
                            } else {
                                fotoPerfil
                            }
                            
                            // Decodificar Base64 a ByteArray
                            val decodedBytes = android.util.Base64.decode(base64String, android.util.Base64.DEFAULT)
                            
                            // Convertir ByteArray a Bitmap
                            android.graphics.BitmapFactory.decodeByteArray(decodedBytes, 0, decodedBytes.size)
                        } catch (e: Exception) {
                            null
                        }
                    }
                    
                    if (bitmap != null) {
                        Image(
                            bitmap = bitmap.asImageBitmap(),
                            contentDescription = "Foto de perfil",
                            modifier = Modifier
                                .size(56.dp)
                                .clip(CircleShape),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        // Mostrar ícono por defecto si falla la decodificación
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.3f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = iconoRolPorDefecto,
                                contentDescription = "Ícono de usuario",
                                modifier = Modifier.size(32.dp),
                                tint = Color.White
                            )
                        }
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.3f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = iconoRolPorDefecto,
                            contentDescription = "Ícono de usuario",
                            modifier = Modifier.size(32.dp),
                            tint = Color.White
                        )
                    }
                }

                Spacer(modifier = Modifier.width(16.dp))

                Column {
                    Text(
                        text = saludo,
                        fontSize = 14.sp,
                        color = Color.White.copy(alpha = 0.9f)
                    )
                    Text(
                        text = nombreMostrar,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }

            // Botón de refresh (opcional)
            if (onRefresh != null) {
                IconButton(
                    onClick = onRefresh,
                    enabled = !isRefreshing
                ) {
                    if (isRefreshing) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(24.dp),
                            color = Color.White,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Actualizar",
                            tint = Color.White
                        )
                    }
                }
            }
        }
    }
}

/**
 * Obtiene el saludo dinámico según la hora del día
 */
fun obtenerSaludoDinamico(): String {
    val hora = LocalTime.now().hour
    return when {
        hora < 12 -> "Buenos días"
        hora < 18 -> "Buenas tardes"
        else -> "Buenas noches"
    }
}
