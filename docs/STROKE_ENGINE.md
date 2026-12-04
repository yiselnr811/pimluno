# Motor de trazos (Fase 2)

## Principio pedagógico
No exigir precisión perfecta. Enseñar dirección y orden de forma progresiva. **Nunca** reiniciar,
penalizar ni mostrar mensajes negativos: salirse de la línea o ir al revés se ignora; si el niño se
atasca, solo aparece una ayuda (flechas animadas).

## Terminado vs. dominio
| Concepto | Qué significa | Cómo se mide |
|---|---|---|
| **Terminado** (★) | El niño recorrió el trazo, en orden, desde el inicio | Empezar en el punto de inicio, cobertura de segmentos ≥ umbral, alcanzar el final |
| **Dominio** (★★★) | El movimiento fue fluido y correcto | Además: dirección ≥ umbral, economía de movimiento (recorrido dibujado vs. ideal), cercanía a la línea, pocos levantamientos |
| **Dominado (persistente)** | Demostrado varias veces | `masteredCount ≥ 3` por ejercicio y nivel (`ExerciseProgress.MASTERY_REQUIRED`) |

Un garabato (ida y vuelta, cruces, trazos aleatorios) puede *terminar* un trazo si pasa por la
franja en orden, pero **nunca da dominio** (pruebas `backAndForthAlongPath_...`, `crossingScribble_...`,
`randomScribble_...`). Los intentos sin terminar no se guardan ni penalizan.

## Algoritmo (`StrokeTracker`)
1. Coordenadas normalizadas; el guía es una polilínea con posición `s` ∈ [0,1] por longitud de arco.
2. Los gestos se **densifican** (máx. 0,02 entre muestras): un dedo rápido no deja huecos.
3. Solo se empieza dentro del **punto de inicio** (radio grande según nivel).
4. El progreso cuenta en la ventana `[contiguous − 0,10, contiguous + maxJump]`, donde `contiguous`
   es el primer segmento sin cubrir. Proyectar solo en esa ventana evita confusiones en círculos y zigzags.
5. 12 segmentos; cada muestra válida marca su segmento. Levantar el dedo conserva todo; el punto
   brillante marca dónde continuar.
6. `needsHint` tras 30 muestras ignoradas seguidas → feedback `HINT` (demostración). Sin errores.

## Niveles (fracciones del lado del lienzo)
| | Fácil | Medio | Reto |
|---|---|---|---|
| Tolerancia (mitad de la franja) | 0,15 | 0,11 | 0,08 |
| Radio punto inicio | 0,12 | 0,10 | 0,08 |
| Cobertura para terminar | 75 % | 85 % | 90 % |
| Flechas | siempre | al inicio | solo ayuda |
| Máx. levantamientos para dominio | 4 | 3 | 2 |

Todos los valores están en `Difficulty.kt`.

## Modo libre
Lienzo con 5 colores, sin evaluación. `GestureClassifier` reconoce (aprox.) punto, líneas, círculo,
zigzag, ola, curva y garabato solo para dar un mensaje positivo. Sus umbrales son heurísticos y
ajustables; un error de reconocimiento nunca afecta al progreso.

## Ajustar la sensibilidad
1. Cambiar valores en `Difficulty.kt` o constantes de `StrokeTracker`.
2. Ejecutar las pruebas (CI o `gradle testDebugUnitTest`).
3. Si una prueba "dominable con trazo perfecto" falla, el cambio hizo imposible un ejercicio: revertir.

## Pruebas (`app/src/test/.../domain/strokes`)
`GuidePathTest`, `StrokeTrackerTest` (perfecto, deriva, dirección inversa, garabatos, continuación,
levantamientos, salidas de la franja, dedo rápido), `TraceSessionTest`, `StrokeCatalogTest`
(todo ejercicio es dominable y completable con mano temblorosa), `GestureClassifierTest`, `ExerciseProgressTest`.
