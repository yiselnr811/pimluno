# Arquitectura (Fase 1)

Un solo módulo Gradle (`:app`) con **modularidad por paquetes**. Motivo: compilar en CI sin
wrapper y mantener builds rápidos. Cada paquete de `feature/` es autónomo y puede extraerse
a un módulo Gradle (`:feature:xxx`) sin cambiar su API.

```
com.pimluno.app
├── MainActivity.kt          # entrada; aplica idioma elegido
├── core/
│   ├── theme/               # colores y tema Material 3
│   ├── navigation/          # Routes + NavHost
│   └── locale/              # AppLanguage (es / en / system)
├── data/prefs/              # PreferencesRepository (DataStore)
├── domain/                  # ActivityCatalog (modelo de actividades)
└── feature/
    ├── home/                # pantalla de inicio
    └── activities/          # selección + marcador "muy pronto"
```

Reglas de dependencia: `feature` → `domain`, `core`, `data`. `core` y `domain` no dependen de `feature`.

## Decisiones
- **Offline real:** el manifest no declara permiso INTERNET.
- **Idioma:** recursos `values/` (EN) y `values-es/`. La preferencia (`system|es|en`) vive en DataStore y se aplica sobre el contexto de Compose.
- **Tema:** tema XML de plataforma (sin dependencia Material Components); UI 100% Compose Material 3.
- **Icono:** vector drawable. Pendiente (fase de pulido): icono adaptativo + PNG para API 23–25.
- **Gradle:** AGP 8.5.2, Kotlin 2.0.20 (plugin compose), Compose BOM 2024.09.00, Gradle 8.9 (instalado por CI).

## Cómo añadir una actividad (Fase 2+)
1. Cadenas en `values/` y `values-es/`.
2. Entrada en `ActivityCatalog`.
3. Paquete `feature/<nombre>/` y ruta en `PimlunoNavHost`.
