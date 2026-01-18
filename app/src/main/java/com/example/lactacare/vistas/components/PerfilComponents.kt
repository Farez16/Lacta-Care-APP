package com.example.lactacare.vistas.components

import android.graphics.BitmapFactory
import android.util.Base64
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Face
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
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
import coil.compose.AsyncImage

/**
 * Componente para mostrar la imagen de perfil del usuario
 * Soporta: URL (Google), Base64 (backend), y fallback a ícono por defecto
 * 
 * @param imagenSeleccionada Imagen en Base64 seleccionada para editar (temporal)
 * @param imagenPerfil Imagen del perfil desde backend (URL o Base64)
 * @param colorRol Color del rol para el ícono por defecto
 * @param iconoPorDefecto Ícono a mostrar cuando no hay imagen
 * @param size Tamaño de la imagen
 */
@Composable
fun ImagenPerfil(
    imagenSeleccionada: String? = null,
    imagenPerfil: String? = null,
    colorRol: Color = Color(0xFFE91E63), // MomPrimary por defecto
    iconoPorDefecto: ImageVector = Icons.Default.Face,
    size: Int = 120
) {
    when {
        // Imagen seleccionada para editar (prioridad máxima)
        imagenSeleccionada != null -> {
            val bitmap = remember(imagenSeleccionada) {
                try {
                    val imageBytes = Base64.decode(imagenSeleccionada, Base64.DEFAULT)
                    BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.size)
                } catch (e: Exception) {
                    null
                }
            }
            
            if (bitmap != null) {
                Image(
                    bitmap = bitmap.asImageBitmap(),
                    contentDescription = "Imagen de perfil",
                    modifier = Modifier
                        .size(size.dp)
                        .clip(CircleShape),
                    contentScale = ContentScale.Crop
                )
            } else {
                IconoPorDefecto(colorRol, iconoPorDefecto, size)
            }
        }
        // Imagen desde backend (URL o Base64)
        imagenPerfil != null && imagenPerfil.isNotEmpty() -> {
            if (imagenPerfil.startsWith("http")) {
                // URL de Google o servidor
                AsyncImage(
                    model = imagenPerfil,
                    contentDescription = "Imagen de perfil",
                    modifier = Modifier
                        .size(size.dp)
                        .clip(CircleShape),
                    contentScale = ContentScale.Crop
                )
            } else {
                // Base64
                val bitmap = remember(imagenPerfil) {
                    try {
                        val imageBytes = Base64.decode(imagenPerfil, Base64.DEFAULT)
                        BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.size)
                    } catch (e: Exception) {
                        null
                    }
                }
                
                if (bitmap != null) {
                    Image(
                        bitmap = bitmap.asImageBitmap(),
                        contentDescription = "Imagen de perfil",
                        modifier = Modifier
                            .size(size.dp)
                            .clip(CircleShape),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    IconoPorDefecto(colorRol, iconoPorDefecto, size)
                }
            }
        }
        // Sin imagen - mostrar ícono por defecto
        else -> {
            IconoPorDefecto(colorRol, iconoPorDefecto, size)
        }
    }
}

/**
 * Ícono por defecto cuando no hay imagen de perfil
 * 
 * @param colorRol Color del rol
 * @param icono Ícono a mostrar
 * @param size Tamaño del contenedor
 */
@Composable
fun IconoPorDefecto(
    colorRol: Color,
    icono: ImageVector = Icons.Default.Face,
    size: Int = 120
) {
    Icon(
        imageVector = icono,
        contentDescription = "Ícono de perfil",
        modifier = Modifier
            .size(size.dp)
            .background(colorRol.copy(alpha = 0.1f), CircleShape)
            .padding((size * 0.2).dp),
        tint = colorRol
    )
}

/**
 * Fila de información del perfil con ícono, label y valor
 * 
 * @param icon Ícono a mostrar
 * @param label Etiqueta del campo
 * @param value Valor del campo
 * @param colorRol Color del rol para el ícono
 */
@Composable
fun InfoRow(
    icon: ImageVector,
    label: String,
    value: String,
    colorRol: Color = Color(0xFFE91E63) // MomPrimary por defecto
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth()
    ) {
        Icon(
            icon,
            contentDescription = null,
            tint = colorRol,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text(
                text = label,
                fontSize = 12.sp,
                color = Color.Gray
            )
            Text(
                text = value,
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
                color = Color.Black
            )
        }
    }
}
