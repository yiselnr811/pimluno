# Arquitectura

Un solo módulo Gradle (`:app`) con **modularidad por paquetes**. Cada paquete de `feature/` es
autónomo y puede extraerse a un módulo Gradle sin cambiar su API.

```
com.pimluno.app
├── MainActivity.kt          # entrada; aplica idioma elegido
├── core/
│   ├── theme/  locale/     # tema Material 3, AppLanguage
│   ├── navigation/         # Routes + NavHost
│   └── audio/              # SpeechPlayer (TextToSpeech), SoundPlayer (tonos), idioma actual
├── data/
│   ├── prefs/              # PreferencesRepository (DataStore: idioma, progreso, recompensas)
│   └── content/            # ContentLoader (lee assets/content)
├── domain/                 # Kotlin puro: se prueba en JVM sin emulador
│   ├── ActivityCatalog.kt
│   ├── strokes/            # motor de trazos (Fase 2)
│   ├── learning/           # contenido JSON, parser/validador, rondas de reconocimiento (Fase 3)
│   ├── rewards/            # estrellas, mundos, mascota: reglas éticas verificadas (Fase 4)
│   ├── games/              # rondas y planificador de La Oruga / El Cohete (Fase 4)
│   └── sound/              # ToneSynth: tonos sintetizados (Fase 4)
├── feature/
│   ├── home/  activities/
│   ├── strokes/            # UI del motor de trazos
│   ├── learning/           # menú, ficha, demo de trazo, juego de reconocimiento
│   ├── rewards/            # Mascot, CelebrationOverlay/Host, PimScreen
│   └── games/              # RoundPlayer, JourneyScreen (oruga y cohete), mundo cerrado
└── assets/content/         # manifest.json + paquetes JSON
```

Reglas de dependencia: `feature` → `domain`, `core`, `data`. `domain` no depende de `feature`
ni de Compose (solo `R` para textos en los catálogos).

## Integración entre fases
- Fase 3 reutiliza el motor de la Fase 2: cada letra/número es un `StrokeExercise`.
- Fase 4 envuelve `TraceScreen` con `CelebrationHost` **sin modificarlo**: el resultado del trazo pasa por
  `PreferencesRepository.applyTraceReward`, que guarda el progreso y calcula la recompensa en una
  única operación atómica de DataStore.
- Los juegos reutilizan `RoundGenerator` (Fase 3) y el catálogo de contenido: al añadir letras, aparecen solos.

## Decisiones
- **Offline real:** sin permiso INTERNET. `<queries>` solo para localizar el motor de voz.
- **Ética por código:** las reglas de recompensa viven en `RewardEngine` y se prueban (ver `GAMIFICATION.md`).
- **Sin lectura:** las pantallas infantiles usan voz, imágenes, cantidades, formas y sonidos.
- **Gradle:** AGP 8.5.2, Kotlin 2.0.20, Compose BOM 2024.09.00, Gradle 8.9 (CI). `org.json` solo en pruebas.
