# LactaCare: app Android para lactarios institucionales

LactaCare gestiona los lactarios (salas de lactancia) de una institución desde el teléfono: la madre reserva un cubículo, el personal de salud registra la extracción y guarda cada contenedor de leche en un refrigerador, y el administrador gestiona instituciones, lactarios, personal y reportes. Incluye un asistente con IA que responde preguntas sobre lactancia.

Proyecto académico de la materia **Desarrollo de Aplicaciones Móviles (M4A)** del Instituto Superior Tecnológico del Azuay, desarrollado de diciembre de 2025 a enero de 2026 por un equipo de 8 personas: 2 en la app móvil, 3 en el frontend web y 3 en el backend. Este repositorio contiene la app móvil; el backend está en [LactaCare-Backend](https://github.com/Farez16/LactaCare-Backend).

## Capturas

Capturas tomadas en el emulador con el backend en local y datos ficticios.

| Elección de rol | Inicio de sesión | Paciente: inicio |
| --- | --- | --- |
| <img src="docs/capturas/01-eleccion-de-rol.png" width="220"> | <img src="docs/capturas/02-login-paciente.png" width="220"> | <img src="docs/capturas/03-paciente-inicio.png" width="220"> |

| Paciente: inventario | Médico: inicio | Médico: reservas |
| --- | --- | --- |
| <img src="docs/capturas/04-paciente-inventario.png" width="220"> | <img src="docs/capturas/05-medico-inicio.png" width="220"> | <img src="docs/capturas/06-medico-reservas.png" width="220"> |

| Administrador: panel | Administrador: lactarios | Administrador: refrigeradores |
| --- | --- | --- |
| <img src="docs/capturas/07-admin-panel.png" width="220"> | <img src="docs/capturas/09-admin-lactarios.png" width="220"> | <img src="docs/capturas/08-admin-refrigeradores.png" width="220"> |

## Funciones

| Rol | Qué puede hacer |
| --- | --- |
| Autenticación | Inicio de sesión con correo y contraseña o con Google en los tres roles, registro de pacientes, recuperación de contraseña con código de 6 dígitos por correo y cambio obligatorio de la contraseña temporal del personal |
| Paciente | Buscar lactarios cercanos y abrirlos en Google Maps, reservar fecha, horario y cubículo, ver y cancelar sus reservas, consultar su inventario de leche almacenada y pedir retirarla, datos del bebé y chat con el asistente de IA |
| Médico | Agenda y estadísticas del día, atención de reservas con registro de los contenedores extraídos (ml), ubicación de cada contenedor en un refrigerador (piso, fila y columna), solicitudes de retiro, directorio de pacientes y reportes en PDF |
| Administrador | Panel con estadísticas por día, semana o mes, gestión de personal con horarios, instituciones, lactarios con cubículos y ubicación en el mapa, refrigeradores, alertas de temperatura, tips informativos, documentos para el asistente de IA y reportes en PDF |

## Arquitectura

```mermaid
flowchart LR
    UI[Pantallas Compose por rol] --> VM[ViewModels con StateFlow]
    VM --> R[Repositorios]
    R --> API[Retrofit + interceptor JWT]
    R --> DS[(DataStore: sesión)]
    API --> B[Backend Spring Boot]
```

- MVVM por capas: `vistas` (UI y ViewModels), `dominio` (modelos e interfaces de repositorio) y `datos` (DTOs, repositorios, Retrofit y sesión).
- Inyección de dependencias con Hilt.
- La app se conecta al backend en Spring Boot del mismo proyecto, publicado en [LactaCare-Backend](https://github.com/Farez16/LactaCare-Backend). Usa 69 de sus endpoints REST. El token JWT se envía en cada petición con un interceptor.
- Los reportes en PDF se generan en el propio dispositivo.

## Stack

| Tecnología | Versión |
| --- | --- |
| Kotlin / KSP | 2.0.21 |
| Jetpack Compose (BOM) con Material 3 | 2024.10.00 |
| Navigation Compose | 2.8.2 |
| Hilt | 2.55 |
| Retrofit / OkHttp | 2.9.0 / 4.11.0 |
| DataStore Preferences | 1.0.0 |
| Google Sign-In, Location y Maps Compose | 21.0.0, 21.0.1 y 4.3.0 |
| Android | minSdk 26, targetSdk 34, compileSdk 35 |

## Cómo ejecutarla

1. Clona el repositorio y ábrelo en Android Studio (JDK 17 o superior).
2. Crea o completa `local.properties` en la raíz (no se sube al repositorio):

   ```properties
   # URL del backend. Por defecto: http://10.0.2.2:8080/ (el equipo, visto desde el emulador)
   BACKEND_URL=http://10.0.2.2:8080/
   # Opcional: ID de cliente OAuth web para el login con Google (vacío = desactivado)
   WEB_CLIENT_ID=
   # Opcional: clave de Google Maps para el mapa de lactarios
   MAPS_API_KEY=
   ```

3. Opcional: para Firebase/Google, copia `app/google-services.example.json` a `app/google-services.json` con los datos de tu proyecto. Sin ese archivo la app compila igual.
4. Ejecuta en un emulador o dispositivo con Android 8.0 (API 26) o superior. Para pasar del inicio de sesión hace falta el backend corriendo en `BACKEND_URL`: sigue las instrucciones de [LactaCare-Backend](https://github.com/Farez16/LactaCare-Backend), que incluyen MySQL en Docker y usuarios de ejemplo para los tres roles.

```bash
./gradlew assembleDebug
```

## Mi rol

Fui **Scrum Master del equipo móvil** y desarrollé la app junto con un compañero. Según el historial de git, me encargué sobre todo de:

- **Autenticación:** inicio de sesión con correo y contraseña y con Google en los tres roles, registro, cambio de contraseña y cambio obligatorio en el primer ingreso del personal.
- **Pantallas de paciente y médico:** reservas, inventario y retiro de contenedores, atención de reservas y mejoras del módulo del médico.
- **DTOs y conexión con el backend:** mapeo de los DTOs y su integración con la API.

También participé en el **backend** ([LactaCare-Backend](https://github.com/Farez16/LactaCare-Backend)) para integrarlo con la app (DTOs y endpoints que faltaban) y desarrollé el **asistente con IA** usando la API de Gemini, que responde con base en los documentos que carga el administrador.

## Estado

Proyecto académico terminado. Se probó dentro del equipo; no se usó con usuarios reales.

## Revisión posterior (diciembre de 2026)

Después de la entrega revisé el repositorio para dejarlo publicable:

- **Secretos fuera del repositorio:** `google-services.json` salió del repositorio y de todo el historial de git; se agregó un archivo de ejemplo.
- **Configuración local:** la URL del backend, el ID de cliente de Google y la clave de Google Maps se leen de `local.properties` en lugar de estar escritos en el código.
- **Tráfico de red:** el release solo permite HTTPS (antes permitía HTTP hacia cualquier dirección). HTTP queda para el emulador y las compilaciones de prueba.
- **Sesión fuera de las copias de seguridad:** el token JWT ya no se incluye en el backup de Android ni en la transferencia entre dispositivos.
- **El release compila:** se desactivó un detector de lint que fallaba internamente con Kotlin 2.0 y rompía `assembleRelease`.
- **Limpieza:** se quitaron 4 dependencias sin uso (el APK de release pasó de 27,9 MB a 19,2 MB), se unificaron dos servicios de PDF en uno, se sacaron del repositorio los archivos de configuración del IDE y se corrigieron textos con codificación rota.
- **Ramas:** el repositorio quedó solo con la rama `master`.

Pendiente:

- Migrar el login con Google de `GoogleSignIn` (obsoleto) a Credential Manager.
- Cifrar el token guardado en el dispositivo.
- Agregar pruebas de ViewModels y repositorios: hoy solo están las de ejemplo de Android Studio.
