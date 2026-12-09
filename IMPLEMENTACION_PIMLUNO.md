# Implementación PIMLUNO

## Hecho
- Añadidas Ñ, P, Q, R, S, T, V, W, X, Y, Z (mayúscula, minúscula, trazos, pronunciación y palabra).
- La Ñ solo aparece en español (campo `languages`); en inglés hay 26 letras. Orden: N, Ñ, O.
- El filtro por idioma alcanza menús, siguiente, juegos y panel de padres.
- Eliminados archivos accidentales: `h origin main` y dos `.bak`.

- Colores y Formas ya son juegos (antes "Próximamente"): 6 colores y 6 formas, voz, reintento. No guardan progreso ni dan estrellas.
- Nuevos: `Concepts.kt`, `ConceptGameScreen.kt`, `ConceptsTest.kt`.

- Mundos: 4 ambientes (fondo) y 4 mascotas compañeras, elegibles en la pantalla de Pim y desbloqueados con estrellas. Archivos: `Ambience.kt`, `PreferencesRepository.kt`, `PimScreen.kt`, `AmbienceTest.kt`.

## Archivos
- Nuevo: `assets/content/letters_enye_p_to_z.json`
- Modificados: `manifest.json`, `Models.kt`, `ContentParser.kt`, `ContentLibrary.kt`, `PimlunoNavHost.kt`, `ShippedContentTest.kt`, `ProgressAnalyzerTest.kt`
- Pruebas: nueva prueba de alfabetos; actualizadas las que asumían que U era la última letra y 42 elementos (ahora 64).

## Pruebas realizadas
- Réplica en Python de límites, longitud y dirección de los trazos nuevos: sin errores.
- Pruebas Gradle y compilación del APK: **NO ejecutadas** (sin Gradle ni Android SDK).

## Pendiente
- Auditoría de pantallas, botones, juegos, persistencia, accesibilidad y workflow: solo parcial o sin hacer.
- Revisar en un dispositivo la forma de los trazos nuevos y la voz.
- Revisar palabras e imágenes aproximadas: ñame (🍠), xilófono/xylophone (🎼), yate (🛥️), wifi (📶).
