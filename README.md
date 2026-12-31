<p align="center">
    <a href="https://kotlinlang.org/" target="_blank">
        <img src="https://img.shields.io/badge/Kotlin-0095D5?style=for-the-badge&logo=kotlin&logoColor=white" alt="Kotlin">
    </a>
    <a href="https://developer.android.com/jetpack/compose" target="_blank">
        <img src="https://img.shields.io/badge/Jetpack_Compose-4285F4?style=for-the-badge&logo=jetpackcompose&logoColor=white" alt="Jetpack Compose">
    </a>
    <a href="https://developer.android.com/training/data-storage/room" target="_blank">
        <img src="https://img.shields.io/badge/Room_Database-3DDC84?style=for-the-badge&logo=android&logoColor=white" alt="Room SQLite">
    </a>
</p>

<p align="center">
    <a href="https://developer.android.com/studio" target="_blank">
        <img src="https://img.shields.io/badge/Android_Studio-3DDC84?style=for-the-badge&logo=androidstudio&logoColor=white" alt="Android Studio">
    </a>
    <a href="https://git-scm.com" target="_blank">
        <img src="https://img.shields.io/badge/Git-F05033?style=for-the-badge&logo=git&logoColor=white" alt="Git">
    </a>
    <a href="https://m3.material.io/" target="_blank">
        <img src="https://img.shields.io/badge/Material_Design_3-757575?style=for-the-badge&logo=materialdesign&logoColor=white" alt="Material Design 3">
    </a>
</p>

<h1 align="center">FitBS</h1>

<p align="center">
    <strong>Sistema móvil de seguimiento fitness, nutrición y progreso personal</strong><br />
    Desarrollo nativo para Android. Construido con Kotlin, Jetpack Compose y Room SQLite.
</p>

<br />

---

## Características / Features

| Módulo | Descripción |
|------|-------------|
| **Inicio** | Panel diario con peso, ring de progreso, calorías, macronutrientes, hidratación y agenda del día |
| **Alimentación** | Registro de comidas por tipo, catálogo de alimentos, cálculo de macronutrientes, gráfica de calorías y contador de vasos de agua |
| **Entrenamiento** | Rutinas por día de la semana, ejercicios de gimnasio y alternativas en casa, temporizador de descanso compartido y detalle editable de cada ejercicio |
| **Progreso** | Evolución de peso y medidas corporales con gráficas y comparativas calculadas únicamente a partir de registros guardados |
| **Perfil** | Datos personales, objetivos y preferencias editables, foto de perfil y selector de tema (claro / oscuro / sistema) |
| **Agenda y alarmas** | Bloques horarios semanales, recordatorios programados con `AlarmManager`, `WorkManager` y notificaciones locales |
| **Persistencia Local** | Funcionamiento 100% *Offline-First* mediante Room (9 entidades) y DataStore Preferences |
| **Sesión de demostración** | Acceso local sin servidor; las contraseñas nunca se almacenan y la capa `AuthRepository` prepara el proyecto para un futuro backend |

---

## Stack Tecnológico / Technology Stack

| Tecnología | Propósito |
|------------|---------|
| **Kotlin 2.2.10** | Lenguaje nativo, seguro y conciso para Android |
| **Jetpack Compose** | UI declarativa moderna con escala tipográfica y espaciado centralizados en el tema |
| **Material Design 3** | Sistema de diseño con paleta negro/naranja, temas claro, oscuro y de sistema |
| **Room / SQLite 2.7.2** | Base de datos local con 9 entidades y sembrado inicial de datos de ejemplo |
| **KSP** | Procesamiento de anotaciones para la generación de código de Room |
| **DataStore Preferences** | Persistencia del perfil, objetivos, preferencias y modo de tema |
| **Navigation Compose** | Navegación entre las 5 secciones principales y pantallas secundarias |
| **MVVM + Coroutines & Flow** | Separación de UI y lógica con `ViewModel`, `StateFlow` y operaciones asíncronas |
| **WorkManager & AlarmManager** | Recordatorios programados, tareas periódicas de hidratación y recepción tras reinicio |
| **Gradle / AGP** | Compilación con Gradle 9.4.1 y Android Gradle Plugin 9.2.1 |

---

## Requisitos / Requirements

Antes de compilar y ejecutar, asegúrate de contar con lo siguiente:

*   **Android Studio** (Koala o superior recomendado).
*   **Java Development Kit (JDK)** versión 11 o superior (JDK 17 recomendado para Android Studio).
*   **Android SDK** con `compileSdk 37`, `targetSdk 36` y mínimo API Level 26 (Android 8.0 Oreo).
*   Dispositivo físico Android o Emulador (AVD) configurado.

---

## Instalación / Installation

Sigue estos pasos para ejecutar **FitBS** en tu entorno de desarrollo local:

```bash
# 1. Clona este repositorio
git clone https://github.com/BSmithC/fitbs.git
cd fitbs

# 2. Abre el proyecto en Android Studio
# - File -> Open... -> Selecciona la carpeta 'fitbs'

# 3. Sincroniza Gradle
# - Android Studio descargará automáticamente las dependencias (Jetpack Compose, Room, etc.)
# - Espera a que finalice el proceso de "Sync".

# 4. Compila y Ejecuta
# - Conecta tu dispositivo Android vía USB/Wi-Fi o inicia el emulador AVD.
# - Haz clic en el botón "Run 'app'" (Shift + F10) en la barra superior.
```

Compilación desde terminal:

```bash
./gradlew :app:assembleDebug
# En Windows: .\gradlew.bat :app:assembleDebug
```

El APK de depuración se genera en `app/build/outputs/apk/debug/app-debug.apk`.

---

## Notas / Notes

* FitBS funciona sin backend: todos los datos se guardan en el dispositivo y el inicio de sesión es una sesión local de demostración.
* Las pantallas de Progreso y las estadísticas muestran únicamente datos reales registrados por el usuario.
