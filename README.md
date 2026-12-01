# HudForge

Mod cliente para **Minecraft 1.21.4 (Fabric)** con HUD totalmente personalizable y optimizado. Funciona en PC y en Android con Zalith Launcher.

## Qué personaliza
| Elemento | Diseños (originales + 10 nuevos) | Movible/escalable |
|---|---|---|
| Hotbar | 6 + 10 | Sí |
| Inventario | 6 + 10 | No (solo diseño) |
| Barra rápida (bajo el inventario) | 6 + 10 | No (solo diseño) |
| Mira | 8 + 10 | Sí |
| Efectos (reemplaza el vanilla, con tiempo) | 5 + 10 | Sí |
| Vida/hambre/armadura | Vanilla + 10 | Sí |

Los 10 diseños nuevos de hotbar/inventario/barra rápida/efectos son los "looks" compartidos de `Look.java`:
Burbujas, Hielo, Madera, Pergamino, Piedra, Degradado, Pixel retro, Doble borde, Sombra, Arcoíris.

Extras: mira dinámica (recarga de ataque), parpadeo de efectos por acabar, efectos dañinos en rojo, números en slots vacíos, mano secundaria.

## Menú (ventanas estilo burbuja)
- Abre con **Shift derecho** (Controles -> HudForge) o `/hudforge`.
- Arriba hay **ventanas-categoría** en fila (HUD, Sonido, Menú) con sus opciones como píldoras redondas. **Elegir una opción abre su propia ventana de ajustes** (Hotbar, Inventario, Barra rápida, Mira, Efectos, Vida/hambre, Sonidos de golpe, Personalizar menú); tocarla de nuevo la cierra.
- **Todas las ventanas** son independientes: se arrastran por la barra de título, doble clic = minimizar, rueda = scroll. Los botones-burbuja del título cierran / minimizan / cambian el color (clic derecho en la burbuja de color = otro diseño para esa ventana). Cada ventana guarda su posición, tema y color.
- **10 temas** (ventana "Personalizar menú"): Burbujas, Océano, Atardecer, Bosque, Sakura, Medianoche, Hielo, Lava, Pixel, Claro. Cada ventana puede usar un tema/color distinto al global. Opacidad, redondeo, resplandor, acento propio/arcoíris, oscurecer fondo y animación son ajustables.
- **Sonidos de burbujas**: click, hover y abrir/cerrar ventana (10 sonidos de click elegibles, 0 = silencio).
- Opcional: burbujas decorativas de fondo (apagadas por defecto; ajuste "Cantidad" en Personalizar menú). Se pueden reventar con un clic.
- **20 sonidos de combate** para golpe, crítico y barrido (0 = el original de Minecraft; varios son burbujas), con volumen, tono y variación aleatoria. Usan sonidos que ya trae Minecraft: no hay archivos `.ogg`.
- `/hudforge edit` = modo mover; `/hudforge classic <elemento>` = opciones con botones clásicos (`ElementOptionsScreen`).

## Guardado
`config/hudforge.json`: elementos, menú, sonidos, y posición/estado/diseño de cada ventana. Se guarda al soltar el mouse, al cerrar el menú y al cerrar el juego (escritura atómica; si el JSON está dañado se conserva copia en `hudforge.json.bak`).

## Iconos de efectos y texture packs
Cada efecto resuelve una vez cómo dibujar su icono mirando los recursos cargados: sprite del atlas GUI (lo que usa vanilla y los packs modernos) -> textura suelta `textures/mob_effect/*.png` (packs antiguos) -> cuadro de color con la inicial (nunca el magenta).

## Compilar
- PC: `gradle build` (JDK 21, Gradle 8.12) -> `build/libs/hudforge-1.0.0.jar`.
- Sin PC: sube el proyecto a GitHub; el workflow `.github/workflows/build.yml` compila y deja el `.jar` en *Actions -> Artifacts*.
- Versiones: Minecraft 1.21.4, Fabric Loader 0.16.10, Fabric API 0.119.4+1.21.4, Yarn 1.21.4+build.8, Loom 1.9-SNAPSHOT.

## Estado de verificación
Ver `ESTADO.md`: qué está comprobado y qué **no** se ha podido comprobar todavía (compilación real contra Minecraft).
