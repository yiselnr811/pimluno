# Gamificación (Fase 4)

Objetivo: motivar con **satisfacción de aprender**, no con presión. Los criterios están
codificados en `domain/rewards` y verificados por pruebas, no solo declarados.

## Reglas de diseño → cómo se cumplen
| Regla | Implementación / prueba |
|---|---|
| Sin castigos | No existe estado negativo. `RewardEngine` suma `max(0, …)`. `starsNeverDecrease_overRandomHistories` |
| Sin vidas | No hay vidas ni intentos limitados; equivocarse solo atenúa la tarjeta (sin sonido ni mensaje) |
| Sin temporizadores | No hay cuenta atrás. El avance tras acertar (1,1 s) es una transición, no un límite |
| Sin competición | Sin rankings, comparaciones, ni progreso entre usuarios. Solo "mis estrellas" |
| Sin azar en recompensas | Recompensa fija por acción (`rewards_areDeterministic`). El azar solo varía el ejercicio |
| Sin compras / anuncios / monedas | No hay código ni permiso de red ni facturación. Las estrellas no se pueden comprar |
| Offline | Todo en DataStore local; sonidos sintetizados en código; sin INTERNET |
| Sin recompensas excesivas | Celebración calmada ~1,5 s, sin destellos ni confeti, no bloquea el juego; respeta "quitar animaciones" del sistema; volumen máx. 30 %; sin sonido de error |
| Sin presión de vuelta | La mascota no tiene hambre ni se pone triste; sin rachas ni recompensas diarias |

## Estrellas (`RewardEngine`)
| Acción | Estrellas |
|---|---|
| Primer terminado de un ejercicio (por nivel) | +1 |
| Primer dominio del movimiento | +1 |
| Dominio consolidado (3 veces) | +1 |
| Viaje de juego completado | +2 |
| Repetir algo ya conocido | 0 (se celebra con calma) |

Se premia **lo nuevo**: así repetir el mismo trazo cien veces no infla las estrellas.
Los juegos no miran aciertos a la primera: el viaje completo siempre da lo mismo.

## Mundos (`Worlds`)
Jardín (0 ★, Oruga) · Bosque (6 ★, gorro) · Espacio (15 ★, Cohete, antena) · Océano (30 ★, gafas).
Se abren y **nunca se cierran**. Solo desbloquean extras: trazos, letras y números siempre están disponibles.
Un mundo cerrado muestra una invitación amable con cuántas estrellas faltan (sin cuenta atrás).

## Juegos
Ambos usan el mismo esqueleto (`JourneyScreen`): 5–6 preguntas variadas, la escena avanza con cada acierto.
- **La Oruga Aventurera** (6 pasos): oír letra/número, ver objeto → letra, cantidad → número, "¿qué número sigue?".
- **El Cohete de las Letras** (5 pasos): emparejar mayúscula ↔ minúscula, oír letra, objeto → letra.
`GamePlanner` garantiza opciones válidas, respuesta única y sin repetir la misma respuesta seguida.

## Mascota Pim
Dibujada en Canvas. Crece en 3 etapas con las estrellas y se viste con accesorios de los mundos abiertos.
Tocarla: salta, suena un tono suave y dice "¡Hola! ¡Soy Pim!" (voz del dispositivo).

## Sonidos
`ToneSynth` genera tonos suaves (escala mayor, registro medio, ataque/caída graduales) y `SoundPlayer`
los reproduce con `AudioTrack`. Sin archivos de audio. Se pueden silenciar en la pantalla de Pim.
Los acierto/celebración suenan; **los errores no suenan**.

## Ampliar
- Nuevo tipo de ejercicio: añadir subclase en `GameRound`, generarlo en `GamePlanner` y mostrarlo en `RoundPlayer`.
- Con más letras (consonantes) los juegos las incorporan solos: leen `ContentLibrary`.
- Ajustar umbrales de mundos o estrellas: `Worlds.kt` / `RewardEngine.kt` (las pruebas validan la coherencia).
