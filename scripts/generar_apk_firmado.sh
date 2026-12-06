#!/usr/bin/env bash
# Empaqueta la app firmada (requiere keystore.properties). Ejecutar desde la raiz del proyecto.
set -e
./gradlew assembleRelease bundleRelease
echo "APK: app/build/outputs/apk/release/app-release.apk"
echo "AAB: app/build/outputs/bundle/release/app-release.aab"
BT=$(ls -d "$ANDROID_HOME"/build-tools/* 2>/dev/null | tail -1)
if [ -n "$BT" ]; then "$BT/apksigner" verify --verbose --print-certs app/build/outputs/apk/release/app-release.apk; fi
