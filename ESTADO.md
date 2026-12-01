# HUDForge – estado (etapa 1, revisión 2)

Corrección de diseño: el menú son **ventanas redondas estilo burbuja** (categorías en fila; cada opción abre su ventana). Las burbujas flotantes de fondo quedaron como ajuste opcional, apagado por defecto.

## Comprobado (en el entorno de trabajo)
- Todas las clases de la capa de menú (`Gfx`, `Look`, `Cfg`, `Sounds`, `ui/*`, `HudMenuScreen`) **compilan** con javac 21 contra *stubs* mínimos de la API de Minecraft.
- Captura aproximada renderizada con un `DrawContext` de prueba (no es el juego real) para revisar el diseño.
- Prueba de humo en ejecución (con stubs): menú abierto, 300 fotogramas con los 10 temas, 6000 clics/arrastres/scrolls aleatorios sobre todas las ventanas -> sin excepciones.
- Los JSON de recursos (`fabric.mod.json`, mixins, lang) son válidos; las 3 clases mixin declaradas existen.

## NO comprobado
- **Compilación real con Gradle/Fabric Loom contra Minecraft 1.21.4.** El entorno no tiene acceso a maven.fabricmc.net ni a los servidores de Mojang. Los stubs solo validan tipos y lógica interna, no las firmas reales de Minecraft.
- Renderizadores (`HotbarRenderer`, `InventoryStyles`, `CrosshairRenderer`, `BarsRenderer`, `EffectsRenderer`), mixins y `ElementOptionsScreen`: revisados leyendo el código contra Yarn 1.21.4, pero **no compilados ni ejecutados**.
- Nada se ha visto dentro del juego (apariencia del menú, iconos de efectos con texture packs, sonidos de combate).
- Posibles puntos de fallo si el compilador se queja: `InGameHudMixin` (nombres de método), `InventoryScreenMixin` (firma de `drawTexture`, usa `require = 0`: si no engancha, el inventario simplemente no cambia de diseño), `SoundManagerMixin`.

## Cambios de esta etapa
- Categorías en fila (`Pages.CATS`), opciones como píldoras (`Widgets.Entry`), más redondeo en los temas redondos.
- NUEVO `ui/Theme` (10 temas), `ui/Skin`, `ui/Ctx`, `ui/Bubbles`: faltaban en el ZIP y sin ellas `Win`/`Widgets`/`Pages`/`Cfg` no podían compilar.
- `HudMenuScreen` reescrito: ahora usa las ventanas (antes seguía el menú de botones). Todas sus funciones pasan a la ventana principal.
- `Win`: marca si está desplegada para el redondeo del título.
- `EditHudScreen`: volver a "Opciones" reutiliza el menú existente (no apila menús).
- `Cfg`: guardado atómico y copia `.bak` si el JSON está dañado.
- `HudForgeClient`: guarda al cerrar el juego; `/hudforge classic <elemento>` mantiene accesible `ElementOptionsScreen`.
- No se eliminó ninguna función original.

## Pendiente para etapas siguientes
1. Que el usuario ejecute el build (GitHub Actions o Gradle) y pase los errores reales de compilación, si los hay.
2. Probar en juego y ajustar: tamaño de ventanas en pantallas pequeñas (Android), rendimiento de las burbujas.
3. Falta el wrapper de Gradle (`gradlew`); el workflow de GitHub usa Gradle 8.12 instalado.
