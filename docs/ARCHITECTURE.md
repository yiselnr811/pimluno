# Arquitectura

Un solo módulo Gradle (`:app`) con **modularidad por paquetes**. Cada paquete de `feature/` es
autónomo y puede extraerse a un módulo Gradle sin cambiar su API.

```
com.pimluno.app
├── MainActivity.kt          # entrada; aplica idioma elegido
├── core/
│   ├── theme/               # colores y tema Material 3
│   ├── navigation/          # Routes + NavHost
│   ├── locale/              # AppLanguage (es / en / system)
│   └── audio/               # SpeechPlayer (TextToSpeech) + idioma actual
├── data/
│   ├── prefs/               # PreferencesRepository (DataStore: idioma, progreso)
│   └── content/             # ContentLoader (lee assets/content)
├── domain/                  # Kotlin puro: se prueba en JVM sin emulador
│   ├── ActivityCatalog.kt
│   ├── strokes/             # MOTOR DE TRAZOS (Fase 2)
│   └── learning/            # contenido JSON: modelo, parser+validador, direcciones, juegos (Fase 3)
├── feature/
│   ├── home/  activities/
│   ├── strokes/             # UI del motor: selección, guiado (Canvas), libre
│   └── learning/            # menú de letras/números, ficha, demo de trazo, juegos
└── assets/content/          # manifest.json + paquetes JSON
```

Reglas de dependencia: `feature` → `domain`, `core`, `data`. `domain` no depende de `feature`
ni de Compose.

## Integración Fase 2 ↔ Fase 3
Cada letra/número se convierte en un `StrokeExercise` (guías = trazos del JSON) y se traza con el
**mismo** `TraceScreen`/`TraceSession`. El progreso se guarda con la clave del elemento
(`letter_a_upper`, `num_5`) y nivel, en el mismo DataStore. Ningún código de evaluación se duplica.

## Decisiones
- **Offline real:** el manifest no declara INTERNET. Solo `<queries>` para localizar el motor TTS.
- **Contenido como datos:** ampliar el alfabeto = añadir JSON + pruebas, sin tocar código (`docs/CONTENT_FORMAT.md`).
- **Validación estricta en el parser:** direcciones declaradas vs. geometría, rangos, idiomas, ids.
  Un paquete roto se omite en la app y hace fallar el CI.
- **Sin lectura:** las pantallas infantiles usan voz, imágenes (emoji), cantidades y formas.
- **Gradle:** AGP 8.5.2, Kotlin 2.0.20, Compose BOM 2024.09.00, Gradle 8.9 (CI). `org.json` solo en pruebas.
