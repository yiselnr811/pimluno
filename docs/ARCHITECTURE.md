# Arquitectura

Un solo módulo Gradle (`:app`) con **modularidad por paquetes**. Cada paquete de `feature/` es
autónomo y puede extraerse a un módulo Gradle sin cambiar su API.

```
com.pimluno.app
├── MainActivity.kt          # entrada; aplica idioma elegido
├── core/
│   ├── theme/               # colores y tema Material 3
│   ├── navigation/          # Routes + NavHost
│   └── locale/              # AppLanguage (es / en / system)
├── data/prefs/              # PreferencesRepository (DataStore: idioma, progreso de trazos)
├── domain/
│   ├── ActivityCatalog.kt   # catálogo de actividades
│   └── strokes/             # MOTOR DE TRAZOS: Kotlin puro, sin Android (salvo R en el catálogo)
└── feature/
    ├── home/                # pantalla de inicio
    ├── activities/          # selección de actividades + marcador "muy pronto"
    └── strokes/             # UI del motor: selección, guiado (Canvas), libre
```

Reglas de dependencia: `feature` → `domain`, `core`, `data`. `domain` no depende de `feature`
ni de Compose. La lógica de evaluación vive en `domain/strokes` para probarla en JVM, sin emulador.

## Decisiones
- **Offline real:** el manifest no declara permiso INTERNET.
- **Idioma:** `values/` (EN) y `values-es/`; preferencia `system|es|en` en DataStore.
- **Motor puro:** coordenadas normalizadas (lienzo cuadrado de lado 1) => independiente de la pantalla.
- **Progreso:** un único string en DataStore (`stroke_progress`) con codec tolerante a corrupción.
- **Gradle:** AGP 8.5.2, Kotlin 2.0.20 (plugin compose), Compose BOM 2024.09.00, Gradle 8.9 (CI).

## Añadir una actividad o ejercicio
1. Cadenas en `values/` y `values-es/`.
2. Ejercicio de trazo: forma en `Shapes` + entrada en `StrokeCatalog`. La prueba
   `everyExercise_isMasterableWithPerfectTrace` lo valida automáticamente.
3. Actividad nueva: entrada en `ActivityCatalog`, paquete `feature/<nombre>/`, ruta en `PimlunoNavHost`.
