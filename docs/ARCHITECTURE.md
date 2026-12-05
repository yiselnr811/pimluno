# Arquitectura

Un solo módulo Gradle (`:app`) con **modularidad por paquetes**. Cada paquete de `feature/` es
autónomo y puede extraerse a un módulo Gradle sin cambiar su API.

```
com.pimluno.app
├── MainActivity.kt          # entrada; aplica idioma elegido
├── core/
│   ├── theme/  locale/     # tema Material 3, AppLanguage
│   ├── navigation/         # Routes + NavHost (+ medición orientativa de uso)
│   └── audio/              # SpeechPlayer (TextToSpeech), SoundPlayer (tonos), idioma actual
├── data/
│   ├── prefs/              # PreferencesRepository (DataStore: idioma, progreso, recompensas, uso)
│   └── content/            # ContentLoader (lee assets/content)
├── domain/                 # Kotlin puro: se prueba en JVM sin emulador
│   ├── ActivityCatalog.kt
│   ├── strokes/            # motor de trazos (Fase 2)
│   ├── learning/           # contenido JSON, parser/validador, rondas de reconocimiento (Fase 3)
│   ├── rewards/            # estrellas, mundos, mascota (Fase 4)
│   ├── games/  sound/      # planes de juego y tonos sintetizados (Fase 4)
│   ├── progress/           # informe parental, habilidades, uso por día (Fase 5)
│   └── parents/            # puerta para adultos, alcance de reinicio (Fase 5)
├── feature/
│   ├── home/  activities/
│   ├── strokes/  learning/  rewards/  games/
│   └── parents/            # ParentGateScreen, ParentPanelScreen (Fase 5)
└── assets/content/         # manifest.json + paquetes JSON
```

Reglas de dependencia: `feature` → `domain`, `core`, `data`. `domain` no depende de `feature` ni de Compose.

## Datos locales y privacidad (resumen; ver `PARENTS_PRIVACY.md`)
Un único `PreferencesRepository` accede a DataStore. Solo contadores; ningún identificador. El informe parental
se **calcula** a partir de esos contadores (`ProgressAnalyzer`), no añade almacenamiento. Las pruebas
`PrivacyGuardTest` vigilan permisos, dependencias y APIs de red.

## Integración entre fases
- Fase 3 reutiliza el motor de la Fase 2 (cada letra/número = `StrokeExercise`).
- Fase 4 envuelve `TraceScreen` con `CelebrationHost` sin modificarlo; `applyTraceReward` guarda progreso y recompensa atómicamente.
- Fase 5 reutiliza esos mismos contadores para el panel; el único cambio en pantallas infantiles es el acceso discreto en Inicio.

## Decisiones
- **Offline real:** sin permiso INTERNET (`<queries>` solo para localizar el motor de voz).
- **Ética por código:** recompensas (`RewardEngine`) y privacidad (`PrivacyGuardTest`) se verifican con pruebas.
- **Sin lectura:** las pantallas infantiles usan voz, imágenes, cantidades, formas y sonidos.
- **Gradle:** AGP 8.5.2, Kotlin 2.0.20, Compose BOM 2024.09.00, Gradle 8.9 (CI). `org.json` solo en pruebas.
