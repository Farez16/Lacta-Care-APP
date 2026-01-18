package com.example.lactacare.vistas.auth

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.example.lactacare.datos.ValidationUtils
import com.example.lactacare.datos.dto.AuthState
import com.example.lactacare.datos.dto.GoogleUserData
import com.example.lactacare.vistas.theme.SlateGray
import com.example.lactacare.vistas.components.ErrorDialog
import com.example.lactacare.vistas.components.ErrorDialogData
import com.example.lactacare.vistas.components.ErrorType
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import android.util.Patterns

// Colores fijos para Paciente
val PatientColor = Color(0xFFFFC0CB)
val PatientColorDark = Color(0xFFF06292)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaCompletarPerfil(
    viewModel: AuthViewModel = hiltViewModel(),
    googleUserData: GoogleUserData,
    onPerfilCompletado: () -> Unit,
    onCancelar: () -> Unit
) {
    // --- ESTADOS DEL FORMULARIO CON VALIDACIÓN ---
    var cedula by remember { mutableStateOf("") }
    var errorCedula by remember { mutableStateOf<String?>(null) }
    
    var primerNombre by remember { mutableStateOf("") }
    var segundoNombre by remember { mutableStateOf("") }
    var primerApellido by remember { mutableStateOf("") }
    var segundoApellido by remember { mutableStateOf("") }
    
    var telefono by remember { mutableStateOf("") }
    var errorTelefono by remember { mutableStateOf<String?>(null) }
    
    var fechaNacimiento by remember { mutableStateOf("") }
    var errorEdad by remember { mutableStateOf<String?>(null) }
    
    var discapacidad by remember { mutableStateOf("") }
    
    var mensajeExito by remember { mutableStateOf<String?>(null) }
    
    // --- ESTADOS DEL VIEWMODEL ---
    val isLoading by viewModel.isLoading.collectAsState(initial = false)
    val loginExitoso by viewModel.loginExitoso.collectAsState(initial = false)
    val authState by viewModel.authState.collectAsState(initial = AuthState.Idle)
    
    // Estados para diálogo de error
    var showErrorDialog by remember { mutableStateOf(false) }
    var errorDialogData by remember { mutableStateOf<ErrorDialogData?>(null) }
    
    // --- DATEPICKER ---
    var mostrarCalendario by remember { mutableStateOf(false) }
    
    // Fecha máxima permitida (hoy - 18 años)
    val fechaMaximaMillis = remember {
        LocalDate.now().minusYears(18)
            .atStartOfDay(ZoneOffset.UTC)
            .toInstant()
            .toEpochMilli()
    }
    
    val datePickerState = rememberDatePickerState(
        initialSelectedDateMillis = fechaNacimiento.takeIf { it.isNotBlank() }?.let {
            try {
                LocalDate.parse(it)
                    .atStartOfDay(ZoneOffset.UTC)
                    .toInstant()
                    .toEpochMilli()
            } catch (e: Exception) { fechaMaximaMillis }
        } ?: fechaMaximaMillis,
        selectableDates = object : SelectableDates {
            override fun isSelectableDate(utcTimeMillis: Long): Boolean {
                return utcTimeMillis <= fechaMaximaMillis
            }
        }
    )
    
    // --- EFECTOS ---
    // Navegación al éxito con DELAY y MENSAJE
    LaunchedEffect(loginExitoso) {
        if (loginExitoso) {
            mensajeExito = "Usuario registrado con éxito"
            kotlinx.coroutines.delay(1000) // Delay de 1 segundo
            onPerfilCompletado()
            viewModel.resetLoginState()
        }
    }
    
    // Observar errores desde authState
    LaunchedEffect(authState) {
        when (val state = authState) {
            is AuthState.GenericError -> {
                errorDialogData = ErrorDialogData(
                    tipo = ErrorType.GENERIC,
                    titulo = "Error al Completar Perfil",
                    mensaje = state.mensaje
                )
                showErrorDialog = true
            }
            else -> {}
        }
    }
    
    // Procesar nombres de Google CORRECTAMENTE
    LaunchedEffect(googleUserData) {
        // SIEMPRE usar procesarNombreGoogle para separar correctamente
        val nombresProcessados = ValidationUtils.procesarNombreGoogle(googleUserData.name)
        
        // Aplicar capitalización a cada campo
        primerNombre = ValidationUtils.capitalizarNombre(nombresProcessados.primerNombre)
        segundoNombre = ValidationUtils.capitalizarNombre(nombresProcessados.segundoNombre)
        primerApellido = ValidationUtils.capitalizarNombre(nombresProcessados.primerApellido)
        segundoApellido = ValidationUtils.capitalizarNombre(nombresProcessados.segundoApellido)
    }
    
    // Diálogo del Calendario
    if (mostrarCalendario) {
        DatePickerDialog(
            onDismissRequest = { mostrarCalendario = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { millis ->
                        val fechaSeleccionada = Instant.ofEpochMilli(millis)
                            .atZone(ZoneOffset.UTC)
                            .toLocalDate()
                        
                        if (ValidationUtils.esMayorDeEdad(fechaSeleccionada)) {
                            fechaNacimiento = fechaSeleccionada.format(DateTimeFormatter.ISO_LOCAL_DATE)
                            errorEdad = null
                            mostrarCalendario = false
                        } else {
                            errorEdad = "Debes tener al menos 18 años para registrarte"
                        }
                    }
                }) {
                    Text("OK", color = PatientColorDark, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { mostrarCalendario = false }) {
                    Text("Cancelar", color = SlateGray)
                }
            },
            colors = DatePickerDefaults.colors(
                containerColor = Color(0xFFFEFEFE),
                selectedDayContainerColor = PatientColorDark,
                todayDateBorderColor = PatientColorDark,
                todayContentColor = PatientColorDark
            )
        ) {
            DatePicker(state = datePickerState)
        }
    }
    
    Scaffold(
        containerColor = Color(0xFFFEFEFE)
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(horizontal = 24.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(32.dp))
            
            // HEADER
            Text(
                text = "Completa tu Perfil",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = SlateGray
            )
            Text(
                text = "Registro de Paciente",
                fontSize = 16.sp,
                color = PatientColorDark,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 4.dp)
            )
            Spacer(modifier = Modifier.height(24.dp))
            
            // TARJETA DE USUARIO GOOGLE
            if (googleUserData.picture != null) {
                ElevatedCard(
                    modifier = Modifier.size(100.dp),
                    shape = RoundedCornerShape(50.dp),
                    elevation = CardDefaults.elevatedCardElevation(defaultElevation = 4.dp)
                ) {
                    AsyncImage(
                        model = googleUserData.picture,
                        contentDescription = "Foto de perfil",
                        modifier = Modifier.fillMaxSize()
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = googleUserData.name,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 18.sp,
                    color = SlateGray
                )
                Text(
                    text = googleUserData.email,
                    fontSize = 14.sp,
                    color = Color.Gray
                )
            }
            Spacer(modifier = Modifier.height(32.dp))
            
            // INFO CARD
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = PatientColor.copy(alpha = 0.2f)
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Info,
                        contentDescription = null,
                        tint = PatientColorDark,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "Confirma tus datos personales para brindarte un mejor seguimiento en tu lactancia.",
                        fontSize = 14.sp,
                        color = SlateGray,
                        lineHeight = 18.sp
                    )
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
            
            // --- FORMULARIO DE DATOS ---
            Text(
                text = "Datos Personales",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = PatientColorDark,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(16.dp))
            
            // CÉDULA CON VALIDACIÓN
            Column(modifier = Modifier.fillMaxWidth()) {
                CampoCompletarPerfilValidado(
                    label = "Cédula *",
                    valor = cedula,
                    placeholder = "1104567890",
                    icon = Icons.Outlined.Badge,
                    teclado = KeyboardType.Number,
                    colorFocus = PatientColorDark
                ) { nuevoValor ->
                    val cedulaLimpia = nuevoValor.filter { it.isDigit() }.take(10)
                    cedula = cedulaLimpia
                    
                    errorCedula = when {
                        cedulaLimpia.isEmpty() -> null
                        cedulaLimpia.length < 10 -> "La cédula debe tener 10 dígitos"
                        !ValidationUtils.esCedulaEcuatorianaValida(cedulaLimpia) -> "Cédula ecuatoriana inválida"
                        else -> null
                    }
                }
                if (errorCedula != null) {
                    Text(
                        text = errorCedula!!,
                        color = Color.Red,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(top = 4.dp, start = 4.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                }
            }
            
            // NOMBRES CON CAPITALIZACIÓN AUTOMÁTICA
            CampoCompletarPerfilValidado(
                label = "Primer Nombre *",
                valor = primerNombre,
                placeholder = "Juan",
                icon = Icons.Outlined.Person,
                colorFocus = PatientColorDark
            ) { 
                val nombreLimpio = it.filter { char -> char.isLetter() || char.isWhitespace() }
                primerNombre = ValidationUtils.capitalizarNombre(nombreLimpio)
            }
            
            CampoCompletarPerfilValidado(
                label = "Segundo Nombre",
                valor = segundoNombre,
                placeholder = "Carlos",
                icon = Icons.Outlined.Person,
                colorFocus = PatientColorDark
            ) { 
                val nombreLimpio = it.filter { char -> char.isLetter() || char.isWhitespace() }
                segundoNombre = ValidationUtils.capitalizarNombre(nombreLimpio)
            }
            
            CampoCompletarPerfilValidado(
                label = "Primer Apellido *",
                valor = primerApellido,
                placeholder = "Pérez",
                icon = Icons.Outlined.Person,
                colorFocus = PatientColorDark
            ) { 
                val apellidoLimpio = it.filter { char -> char.isLetter() || char.isWhitespace() }
                primerApellido = ValidationUtils.capitalizarNombre(apellidoLimpio)
            }
            
            CampoCompletarPerfilValidado(
                label = "Segundo Apellido",
                valor = segundoApellido,
                placeholder = "Gómez",
                icon = Icons.Outlined.Person,
                colorFocus = PatientColorDark
            ) { 
                val apellidoLimpio = it.filter { char -> char.isLetter() || char.isWhitespace() }
                segundoApellido = ValidationUtils.capitalizarNombre(apellidoLimpio)
            }
            
            // TELÉFONO CON VALIDACIÓN
            Column(modifier = Modifier.fillMaxWidth()) {
                CampoCompletarPerfilValidado(
                    label = "Teléfono *",
                    valor = telefono,
                    placeholder = "0987654321",
                    icon = Icons.Outlined.Phone,
                    teclado = KeyboardType.Phone,
                    colorFocus = PatientColorDark
                ) { nuevoValor ->
                    val telefonoLimpio = nuevoValor.filter { it.isDigit() }.take(10)
                    telefono = telefonoLimpio
                    
                    errorTelefono = if (telefonoLimpio.isNotBlank() && telefonoLimpio.length != 10) {
                        "El teléfono debe tener 10 dígitos"
                    } else null
                }
                if (errorTelefono != null) {
                    Text(
                        text = errorTelefono!!,
                        color = Color.Red,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(top = 4.dp, start = 4.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                }
            }
            
            // FECHA DE NACIMIENTO CON DATEPICKER
            Column(modifier = Modifier.fillMaxWidth()) {
                CampoCompletarPerfilReadOnly(
                    label = "Fecha Nacimiento *",
                    valor = fechaNacimiento,
                    placeholder = "Seleccione su fecha",
                    icon = Icons.Outlined.DateRange,
                    colorFocus = PatientColorDark,
                    onClick = { mostrarCalendario = true }
                )
                if (errorEdad != null) {
                    Text(
                        text = errorEdad!!,
                        color = Color.Red,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(top = 4.dp, start = 4.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                }
            }
            
            CampoCompletarPerfilValidado(
                label = "Discapacidad (Opcional)",
                valor = discapacidad,
                placeholder = "Detalle si aplica",
                icon = Icons.Outlined.Accessible,
                colorFocus = PatientColorDark
            ) { discapacidad = it }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // MENSAJE DE ÉXITO
            if (mensajeExito != null) {
                Text(
                    text = mensajeExito!!,
                    color = Color(0xFF4CAF50),
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 12.dp)
                )
            }
            
            // BOTÓN COMPLETAR
            Button(
                onClick = {
                    // Validación final antes de enviar
                    if (errorCedula != null || errorTelefono != null || errorEdad != null) {
                        return@Button
                    }
                    
                    val request = com.example.lactacare.datos.dto.CompleteProfileRequest(
                        googleId = googleUserData.googleId,
                        cedula = cedula.trim(),
                        primerNombre = primerNombre.trim(),
                        segundoNombre = segundoNombre.trim().ifEmpty { null },
                        primerApellido = primerApellido.trim(),
                        segundoApellido = segundoApellido.trim().ifEmpty { null },
                        telefono = telefono.trim(),
                        fechaNacimiento = fechaNacimiento.trim(),
                        discapacidad = discapacidad.trim().ifBlank { null }
                    )
                    viewModel.completeProfile(request)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(55.dp),
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = PatientColor,
                    contentColor = SlateGray
                ),
                enabled = !isLoading && cedula.isNotEmpty() && primerNombre.isNotEmpty() &&
                        primerApellido.isNotEmpty() && telefono.isNotEmpty() && 
                        fechaNacimiento.isNotEmpty() && errorCedula == null && 
                        errorTelefono == null && errorEdad == null
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        color = SlateGray,
                        modifier = Modifier.size(24.dp)
                    )
                } else {
                    Text("Completar Registro", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            
            // BOTÓN CANCELAR
            OutlinedButton(
                onClick = onCancelar,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(55.dp),
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = SlateGray
                ),
                border = BorderStroke(1.dp, SlateGray.copy(alpha = 0.5f))
            ) {
                Text("Cancelar", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            }
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
    
    // DIÁLOGO DE ERROR
    if (showErrorDialog && errorDialogData != null) {
        ErrorDialog(
            data = errorDialogData!!,
            onDismiss = {
                showErrorDialog = false
                errorDialogData = null
                viewModel.resetLoginState()
            }
        )
    }
}

// COMPONENTE AUXILIAR CON VALIDACIÓN
@Composable
fun CampoCompletarPerfilValidado(
    label: String,
    valor: String,
    placeholder: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    teclado: KeyboardType = KeyboardType.Text,
    colorFocus: Color,
    onCambio: (String) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = label,
            fontWeight = FontWeight.SemiBold,
            color = SlateGray,
            fontSize = 14.sp,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        OutlinedTextField(
            value = valor,
            onValueChange = onCambio,
            placeholder = { Text(placeholder, color = Color.Gray) },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(8.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White,
                focusedBorderColor = colorFocus,
                unfocusedBorderColor = Color(0xFFE0E0E0),
                cursorColor = SlateGray,
                focusedTextColor = SlateGray,
                unfocusedTextColor = SlateGray
            ),
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = teclado),
            trailingIcon = {
                Icon(icon, contentDescription = null, tint = colorFocus)
            }
        )
        Spacer(modifier = Modifier.height(16.dp))
    }
}

// COMPONENTE READ-ONLY PARA DATEPICKER
@Composable
fun CampoCompletarPerfilReadOnly(
    label: String,
    valor: String,
    placeholder: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    colorFocus: Color,
    onClick: () -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth().clickable { onClick() }) {
        Text(
            text = label,
            fontWeight = FontWeight.SemiBold,
            color = SlateGray,
            fontSize = 14.sp,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        OutlinedTextField(
            value = valor,
            onValueChange = {},
            readOnly = true,
            enabled = false,
            placeholder = { Text(placeholder, color = SlateGray.copy(alpha = 0.4f)) },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(8.dp),
            colors = OutlinedTextFieldDefaults.colors(
                disabledBorderColor = Color(0xFFE0E0E0),
                disabledTextColor = SlateGray,
                disabledPlaceholderColor = SlateGray.copy(alpha = 0.4f),
                disabledTrailingIconColor = colorFocus,
                disabledContainerColor = Color.White
            ),
            singleLine = true,
            trailingIcon = { Icon(icon, contentDescription = null, tint = colorFocus) }
        )
        Spacer(modifier = Modifier.height(16.dp))
    }
}