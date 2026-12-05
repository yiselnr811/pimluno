# Progreso infantil, panel parental y privacidad (Fase 5)

## Qué NO hace la app
- No hay cuentas, perfiles con nombre, registro ni inicio de sesión.
- No hay servidores, sincronización en la nube, analíticas, publicidad ni rastreadores.
- No envía datos personales ni de ningún tipo: el manifest **no declara permiso INTERNET**.
- No hace diagnósticos ni evalúa el desarrollo: el panel es **orientativo** y lo dice en pantalla.

Las pruebas `PrivacyGuardTest` hacen fallar el CI si alguien añade permisos de red/ubicación/cámara/
micrófono, librerías de analíticas, publicidad o facturación, APIs de red o WebView.

## Qué se guarda (todo local, en DataStore del teléfono)
| Dato | Contenido | Retención |
|---|---|---|
| `stroke_progress` | Contadores por ejercicio y nivel: veces completado / con movimiento fluido | Hasta reinicio |
| `rewards_state` | Estrellas, aventuras completadas, mundos abiertos, accesorio, sonido sí/no | Hasta reinicio |
| `usage_log` | **Segundos de uso por día, solo los últimos 14 días** (sin horas ni sesiones) | 14 días, automático |
| `language` | `system` / `es` / `en` | Hasta cambio |

No se guardan: nombres, edades, fotos, voz, dibujos del niño, identificadores de dispositivo ni ubicación.
Los intentos sin terminar no se registran en absoluto (minimización de datos).

## Panel para padres
Contenido: resumen, progreso por letras (mayúsculas/minúsculas) y números, movimientos practicados,
elementos que conviene repasar, tiempo de juego orientativo, idioma, privacidad y reinicio.

### Estados de práctica (no son notas)
| Estado | Regla (todos los niveles sumados) |
|---|---|
| ✓ Consolidado | Movimiento fluido demostrado 3 veces en algún nivel |
| • Aprendiendo | Completado, pero aún no consolidado |
| ↻ Conviene repasar | Completado ≥ 2 veces **sin ninguna vez con movimiento fluido** |
| – Sin empezar | Nunca completado |

"Conviene repasar" es una sugerencia de práctica, no una señal de dificultad. Se ofrece un botón **Practicar**
que abre directamente esa letra/número.

### Movimientos practicados
Cuenta cuántas veces se completaron ejercicios que trabajan cada movimiento (líneas verticales, horizontales,
diagonales, círculos/curvas y seguir un orden de trazos). Es una **clasificación aproximada** (por dirección
inicial de cada trazo y giro suave acumulado ≥ 120°), pensada para ver variedad de práctica, no capacidad.

### Duración orientativa
Suma el tiempo en primer plano por día (tramos limitados a 30 min). Muestra hoy, media de días activos y barras
de 7 días. Si hoy ≥ 30 min aparece una sugerencia de descanso. **Nunca bloquea ni corta el juego.**

## Protección frente a accesos accidentales
1. El acceso en Inicio es discreto y exige **mantener pulsado 2 segundos** (un toque no hace nada).
2. Después, una **puerta de cálculo para adultos** (suma de dos números de dos cifras con llevada). No guarda PIN.
   Cada fallo cambia la pregunta; **3 fallos** devuelven a Inicio.
3. No existe ninguna ruta directa al panel y **no se recuerda el desbloqueo**: al salir hay que volver a pasar la puerta.
4. El panel no aparece en el catálogo de actividades del niño (probado).
5. Los reinicios piden **confirmación explícita** ("¿Seguro? Esto no se puede deshacer.").

## Reinicio controlado
Letras/números/líneas · Estrellas y recompensas (conserva solo el ajuste de sonido) · Registros de tiempo · Todo.
El idioma no se borra. Nota: si se reinician solo las estrellas pero no el progreso, volver a ganar estrellas
por "primer terminado" no es posible (ya constan como completados); para empezar de cero use "Reiniciar todo".

## Por qué esta fase no registra más
Información adicional (qué actividad, a qué hora, cuántos errores) permitiría perfilar al niño sin aportar valor
educativo claro. Se decidió explícitamente no recogerla; añadirla exigiría revisar esta política.
