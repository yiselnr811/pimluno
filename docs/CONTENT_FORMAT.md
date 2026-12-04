# Formato de contenido (Fase 3)

Todo el contenido educativo vive en `app/src/main/assets/content/` como JSON. Para ampliar el
alfabeto o los numeros **no se toca codigo**: se anade un paquete y se registra en `manifest.json`.

```
content/
├── manifest.json          {"packs": ["letters_vowels.json", "numbers.json"]}
├── letters_vowels.json    A E I O U (mayuscula y minuscula)
└── numbers.json           0 a 9
```

## Paquete de letras
```json
{
  "version": 1, "pack": "letters_vowels", "kind": "letter",
  "items": [{
    "id": "a",
    "speech": {"es": "a", "en": "ay"},
    "words": {
      "es": {"emoji": "✈️", "word": "avión", "speech": "avión"},
      "en": {"emoji": "🍎", "word": "apple", "speech": "apple"}
    },
    "forms": {
      "upper": {"glyph": "A", "strokes": [ ... ]},
      "lower": {"glyph": "a", "strokes": [ ... ]}
    }
  }]
}
```
- `id`: ASCII (`[A-Za-z0-9_]`). Para la ñ usa `n_tilde`. La clave interna es `letter_<id>_<upper|lower>`.
- `speech`: texto que dice el sintetizador. Usa una **respelling** si la lectura es mala
  (en inglés la letra "A" se escribe `ay`, "I" `eye`).
- `words`: imagen (emoji) y palabra por idioma; **es y en son obligatorios**. Puede ser distinta
  en cada idioma (A = avión / apple).

## Paquete de números
Igual, con `"kind": "number"`, `value`, `object` (lo que se cuenta) y una sola forma `digit`:
```json
{"id": "3", "value": 3, "speech": {"es": "tres", "en": "three"},
 "object": {"emoji": "🍓", "name": {"es": "fresas", "en": "strawberries"}},
 "forms": {"digit": {"glyph": "3", "strokes": [ ... ]}}}
```

## Trazos
`strokes` es una lista **en el orden de escritura**. Cada trazo:
```json
{"direction": "down_left", "segments": [ <segmento>, ... ]}
```
Los segmentos se concatenan en una sola polilinea (un trazo = un movimiento continuo del dedo).

| Segmento | Campos |
|---|---|
| `line` | `points`: `[[x,y], [x,y], ...]` (mínimo 2) |
| `arc` | `cx, cy, rx, ry, from, to` (grados) |

- Coordenadas normalizadas: lienzo cuadrado `[0,1]`, **y hacia abajo**. Margen recomendado 0,1–0,9.
- Ángulos del arco: `0` = derecha, `90` = abajo, `180` = izquierda, `-90` = arriba.
  Si el ángulo **aumenta** gira en sentido **horario**; si **disminuye**, **antihorario**.
  Ej.: círculo antihorario desde arriba: `"from": -90, "to": -450`.
- El punto de inicio es el primer punto del trazo (será la estrella grande del motor).

### `direction` (verificada automáticamente)
`down, up, right, left, down_left, down_right, up_left, up_right` = dirección **inicial**
(0–8 % del recorrido, tolerancia 35°). `ccw` / `cw` = sentido de giro de un trazo **cerrado**.
Si la etiqueta no coincide con la geometría, el paquete se rechaza (error claro en las pruebas).

## Reglas que validan las pruebas
version 1 · ids únicos · `es`/`en` completos · todos los puntos en `[0,1]` · cada trazo ≥ 0,18 de
largo (si fuera más corto, el punto de inicio cubriría el trazo y no se podría enseñar la dirección)
· dirección declarada = geométrica · el paquete está en `manifest.json`.

Además (`DirectionalityTest`), para **todo** el contenido: se domina trazando en orden correcto en
los 3 niveles · el trazo al revés nunca se completa · dibujar el 2.º trazo antes que el 1.º no
avanza · una mano temblorosa (0,04 de desviación) termina en Fácil y Medio · tabla *golden* con
el orden/dirección de cada glifo (cambiar un glifo obliga a actualizarla conscientemente).

## Cómo añadir letras (p. ej. B, C, D...)
1. Crear `letters_consonants_1.json` con el mismo formato.
2. Añadirlo a `manifest.json`.
3. Añadir sus claves a la tabla `golden` de `DirectionalityTest`.
4. Subir a GitHub: las pruebas de CI validan geometría y direcciones antes de compilar la APK.

## Audio e imágenes: qué es y qué no es
- **Pronunciación:** voz del dispositivo (`TextToSpeech`). No usa internet, pero necesita una
  voz en español/inglés instalada en el teléfono; si no hay, no suena nada y la app sigue funcionando.
  Para voces grabadas propias, la evolución prevista es un campo `audio` por idioma que apunte a
  archivos en `assets/` (no implementado aún).
- **Imágenes:** emojis del sistema (sin archivos). Su aspecto depende de la versión de Android.
  Ilustraciones propias (SVG/PNG en `assets/` o `res/drawable`) pueden sustituirlos más adelante.
