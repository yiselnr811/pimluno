# Mantenimiento

## Flujo de trabajo desde Termux
```bash
cd ~/pimluno
git pull --rebase
# ... editar archivos ...
git add -A && git commit -m "Describe el cambio"
git push
```
GitHub Actions compila y ejecuta las pruebas. Si falla, revisa el log en la pestaña Actions.

## Obtener la APK
Actions → último run verde de **Android CI** → Artifacts → `pimluno-debug-apk` → descomprimir e instalar
(permitir "instalar apps desconocidas").

## Actualizar versiones
Edita `build.gradle.kts` (AGP/Kotlin), `app/build.gradle.kts` (librerías) y `gradle-version` en
`.github/workflows/android.yml`. Respeta la compatibilidad AGP ↔ Gradle ↔ Kotlin.

## Seguridad
- Nunca subas `*.jks`, `*.keystore` ni `keystore.properties` (ya están en `.gitignore`).
- Las firmas de release irán como GitHub Secrets en una fase posterior.

## Respaldos
El script de arranque guarda copias en `.backup/<fecha>/` (ignorado por git).
