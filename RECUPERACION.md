# HUDForge - paquete de recuperación

Este ZIP contiene el proyecto fuente original `hudforge.zip` recibido del usuario,
con una corrección localizada en `EffectsRenderer.java` para dibujar los iconos
de efectos como texturas independientes en vez de tratarlos como sprites del
atlas GUI (posible causa de los cuadros magenta).

## Base técnica detectada
- Minecraft 1.21.4
- Fabric Loader 0.16.10
- Fabric API 0.119.4+1.21.4
- Yarn 1.21.4+build.8
- Java 21
- Proyecto Gradle/Fabric Loom
- Mod ID: hudforge

## Estado recuperado de la exportación de Claude
La conversación `MOD HUDFORGE UPD` solo contiene el pedido original y un mensaje
de estado de Claude. El pedido menciona un menú de ventanas movibles y
personalizables, 10 diseños por opción, 10 temas del menú y 20 sonidos de
golpe/crítico/barrido. La exportación NO contiene una versión generada de esos
cambios ni el código de respuesta: los bloques de artefactos aparecen como
contenido no compatible. Por eso este paquete no afirma que esas funciones ya
estén implementadas.

## Abrir / compilar
1. Extraer el ZIP.
2. Abrir la carpeta `hudforge` en Android Studio o en un entorno con Gradle.
3. Usar JDK 21.
4. Ejecutar `gradle build` (o `./gradlew build` si se añade el wrapper).

Nota: no se pudo ejecutar una compilación en este entorno; hay que validar la
corrección con el toolchain de Fabric 1.21.4 antes de instalar el JAR.
