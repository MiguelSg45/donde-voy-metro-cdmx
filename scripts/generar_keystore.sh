#!/usr/bin/env bash
# Genera el certificado digital (Keystore) para firmar la app. Ejecutar desde la raiz del proyecto.
set -e
keytool -genkeypair -v -keystore metro-cdmx-release.jks -alias metro_cdmx \
  -keyalg RSA -keysize 2048 -validity 10000
echo
echo "Huella del certificado (guarda esta salida como evidencia en la seccion 5.2):"
keytool -list -v -keystore metro-cdmx-release.jks -alias metro_cdmx | grep -E "SHA1|SHA256|Alias|Valid"
echo
echo "Ahora copia keystore.properties.example a keystore.properties y llena las contrasenas."
