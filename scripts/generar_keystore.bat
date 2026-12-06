@echo off
REM Genera el certificado digital (Keystore). Ejecutar desde la raiz del proyecto.
keytool -genkeypair -v -keystore metro-cdmx-release.jks -alias metro_cdmx -keyalg RSA -keysize 2048 -validity 10000
echo.
echo Huella del certificado (guardala como evidencia en la seccion 5.2):
keytool -list -v -keystore metro-cdmx-release.jks -alias metro_cdmx | findstr /R "SHA1 SHA256 Alias Valid"
echo.
echo Ahora copia keystore.properties.example a keystore.properties y llena las contrasenas.
