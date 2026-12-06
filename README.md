# ¿A dónde voy? — Metro CDMX (Android)

App Android nativa (Kotlin, vistas XML + Material Design 3) para orientarse en el Metro de la Ciudad de México:
mapa con las 12 líneas, ruta con menos paradas (BFS), estación más cercana (GPS + Haversine), horarios y tarifa,
reportes de afluencia (Cloud Firestore) y lugares cercanos (API Overpass / OpenStreetMap), con estrategia
Offline-First (Room / SQLite). Incluye tres versiones de arquitectura sobre el mismo modelo: **MVC, MVP y MVVM + Repository**.

IPN – UPIICSA · Unidad de Aprendizaje: Programación Móvil.

## Requisitos
- Android Studio (versión que soporte AGP 9.2.1) y JDK 11 o superior
- Android SDK 36; `minSdk` 24, `targetSdk` 36
- Un dispositivo o emulador con Google Play Services (Firestore) y, para pruebas de GPS, ubicación simulada

## Configuración
1. Copia `local.properties.example` a `local.properties` y llena `sdk.dir` y `carto.key` (el archivo no se sube a git).
2. `app/google-services.json` debe corresponder a tu proyecto de Firebase.
3. Publica las reglas de Firestore de `firebase/firestore.rules` (consola de Firebase > Firestore > Reglas).

## Ejecutar y probar
```
./gradlew assembleDebug            # APK de depuración
./gradlew testDebugUnitTest        # pruebas unitarias (JUnit): modelo, presenter, ViewModel, repositorios
./gradlew connectedDebugAndroidTest  # pruebas instrumentadas (Room y menú); requiere emulador o dispositivo
```

## Firma y empaquetado (Unidad V)
1. Generar el certificado: `scripts/generar_keystore.sh` (Linux/macOS) o `scripts\generar_keystore.bat` (Windows).
2. Copiar `keystore.properties.example` a `keystore.properties` y llenar las contraseñas.
3. Generar y verificar: `scripts/generar_apk_firmado.sh`, o `./gradlew assembleRelease` (APK) y `./gradlew bundleRelease` (AAB).

Nunca subas `*.jks` ni `keystore.properties` al repositorio (ya están en `.gitignore`).

## Estructura
```
app/src/main/java/com/example/prueba/
  model/   Dominio (MetroModel, MetroData) y repositorios (Lugares, Reporte, Preferencias)
  data/    Room: AppDatabase, entidades y DAOs
  mvc/ mvp/ mvvm/   Las tres capas de presentación
  ui/      Mapa, diálogos, permisos, notificaciones, ajuste de insets
firebase/firestore.rules
scripts/
```

## Enlaces (llenar al publicar)
- Repositorio: _pendiente_
- APK firmado: _pendiente_
