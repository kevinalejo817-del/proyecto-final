# Boleta Escolar — App Android (cliente de API REST real)

App nativa en **Kotlin + Jetpack Compose** que consume una API REST real de
tu institución para mostrar el perfil del estudiante y su boleta de
calificaciones completa (tareas, exámenes, asistencia y notas adicionales).

## 1. Cómo abrir el proyecto

1. Abre **Android Studio** (Hedgehog o más reciente).
2. `File → Open...` → selecciona la carpeta raíz `BoletaEscolar/` (donde está `settings.gradle.kts`).
3. Deja que Gradle sincronice (descargará las dependencias la primera vez, requiere internet).
4. Ejecuta en un emulador o dispositivo físico con **Android 7.0 (API 24)** o superior.

## 2. Configuración obligatoria antes de correrla

Edita **`app/build.gradle.kts`** y cambia la URL base por la de tu API real:

```kotlin
buildConfigField("String", "BASE_URL", "\"https://TU-API-REAL.com/\"")
```

⚠️ Debe terminar en `/`. Retrofit concatena las rutas relativas (`api/v1/auth/login`, etc.) sobre esta base.

Si tu API usa un certificado HTTPS válido (recomendado y ya soportado por
defecto), no necesitas tocar nada más. Si por alguna razón debieras usar HTTP
sin cifrar en desarrollo, tendrías que habilitar `usesCleartextTraffic` en el
manifest — **no se recomienda para producción**.

## 3. Qué implementa cada parte (mapeo al contrato de la API)

| Endpoint | Dónde se usa |
|---|---|
| `POST /api/v1/auth/login` | `AuthRepository.login()` → guarda el token con `TokenManager` |
| `POST /api/v1/auth/logout` | `AuthRepository.logout()` → cierra sesión en el servidor y siempre limpia el token local |
| `GET /api/v1/grades` | `GradesRepository.getGrades()` → alimenta la boleta completa |

**Autenticación Bearer:** `AuthInterceptor` añade automáticamente
`Authorization: Bearer <token>` a cada petición saliente.

**Manejo de errores HTTP:**
- `401` → el interceptor limpia la sesión local automáticamente y la UI regresa al login (`GradesUiState.Error(isUnauthorized = true)`).
- `403` → se muestra el mensaje "Esta cuenta no tiene un perfil de estudiante." tanto en login como al cargar la boleta.

**Cruce de datos para la boleta** (en `GradesViewModel`):
- `assignments[]` + `submissions[]` → se cruzan por `assignmentId` para mostrar cada tarea junto a su calificación y retroalimentación.
- `exams[]` + `examResults[]` → se cruzan por `examId` para mostrar cada examen con su resultado, incidencias (`violations`) y si fue auto-entregado.
- `attendances[]` → se agrupan por `lesson.unit` para presentarlas por unidad temática.
- `customGrades[]` → se listan aparte y también entran al cálculo del promedio general.

## 4. Seguridad de credenciales

El token se guarda con **`EncryptedSharedPreferences`**
(`androidx.security.crypto`), cifrado con una clave respaldada por el
Android Keystore — nunca en texto plano ni en backups automáticos
(ver `xml/backup_rules.xml` y `xml/data_extraction_rules.xml`).

La contraseña del estudiante **nunca se almacena**: solo viaja una vez en el
`POST /auth/login` y se descarta de memoria.

## 5. Estructura del proyecto

```
app/src/main/java/com/boleta/app/
├── AppContainer.kt / BoletaApplication.kt   → inyección manual de dependencias
├── MainActivity.kt                          → punto de entrada, decide login vs boleta
├── data/
│   ├── remote/        (ApiService, AuthInterceptor, NetworkModule, dto/)
│   ├── local/          (TokenManager: almacenamiento seguro)
│   └── repository/     (AuthRepository, GradesRepository, ApiResult)
└── ui/
    ├── login/          (LoginScreen + LoginViewModel)
    ├── profile/        (ProfileScreen + ProfileViewModel)
    ├── grades/          (GradesScreen, GradesViewModel, tarjetas de UI)
    ├── navigation/      (NavGraph con bottom bar Boleta/Perfil)
    ├── common/          (estados de carga/error, ViewModelFactory)
    └── theme/           (Material 3: colores, tipografía)
```

## 6. Siguientes pasos sugeridos (para extender el proyecto)

- Si tu API expone un endpoint dedicado de perfil (`GET /api/v1/profile`), reemplaza el uso del `UserDto` recibido en el login por una llamada real en `ProfileViewModel`.
- Ajusta el umbral de aprobación en `GradeComponents.kt` (`GradeChip`, por defecto 70) según la escala real de tu institución.
- Ajusta la fórmula de `computeAverage()` en `GradesViewModel.kt` si el promedio oficial usa una ponderación distinta.
- Añade pull-to-refresh en `GradesScreen` con `Modifier.pullRefresh` si quieres refrescar sin salir de la pantalla.
