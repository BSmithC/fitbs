# Guías visuales de ejercicios (FitBS)

Estructura preparada para incorporar fotografías o ilustraciones propias de cada ejercicio.
No se incluyen enlaces externos ni imágenes genéricas asignadas a todos los ejercicios.

## Cómo agregar imágenes

1. Coloca los archivos en `app/src/main/res/drawable/` (o `drawable-nodpi/`) con nombres:
   - `exercise_<slug>_start.png` / `.jpg` → posición inicial
   - `exercise_<slug>_end.png` / `.jpg` → posición final o ejecución
   - `<slug>` se obtiene del nombre del ejercicio en minúsculas y sin acentos,
     sustituyendo espacios y símbolos por `_` (por ejemplo `Press de banca` → `press_de_banca`).
   - Ejemplo: `exercise_press_de_banca_start.png`, `exercise_press_de_banca_end.png`.

2. Alternativamente, para un ejercicio personalizado, guarda el nombre del recurso
   (sin extensión) en los campos `imageStartResName` / `imageEndResName` del ejercicio.

3. Para la imagen representativa de una rutina, usa `routine_<nombre>.png` y asígnalo
   en `workout_routines.imageResName`, o selecciónalo desde «Mis rutinas».

## Comportamiento cuando no existe imagen

`ExerciseDiagram` resuelve primero el recurso local correspondiente al ejercicio.
Si no está disponible, muestra un diagrama técnico vectorial diferenciado por patrón de
movimiento (empuje, sentadilla, zancada, bisagra de cadera, tirón, curl, core, elevación
o personalizado) con posición inicial y final, junto con las indicaciones escritas.
