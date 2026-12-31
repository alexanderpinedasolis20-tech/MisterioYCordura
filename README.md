# MISTERIO Y CORDURA: EL HORROR
### Edición de desarrollo para Minecraft Java 1.15.2

- Minecraft Java Edition **1.15.2**
- Minecraft Forge **31.2.57**
- Java **8**
- ID del mod: misterio_y_cordura

## Estructuras grandes incluidas

En la primera entrada de cada jugador en un mundo, el mod coloca un conjunto de construcciones explorables alrededor de su punto de entrada. No son decoraciones de tres bloques: son edificios con planta, muros, techos, habitaciones, torres, tumbas, túneles y objetos ambientales.

- Pozo de piedra con brocal, soportes y profundidad.
- Cabaña de madera de varios espacios, ventanas y techo escalonado.
- Campamento con varias tiendas, fogata y suministros.
- Torre de vigilancia de varios niveles.
- Cementerio con lápidas, muro perimetral y mausoleo.
- Altar ceremonial con círculo de piedra y decoración.
- Iglesia abandonada con nave y campanario.
- Entrada de mina con túnel reforzado.
- Laboratorio subterráneo.
- Estación abandonada con andén.

Las construcciones se colocan una sola vez por jugador. Se crean cerca de la zona inicial para que puedan encontrarse y explorarse. Esta versión aún usa colocación al primer ingreso; no es todavía un generador de estructuras distribuido en todos los chunks y biomas.

## Sistemas incluidos en esta base

- Cordura guardada en los datos del jugador.
- Eventos ambientales de terror, especialmente de noche o con cordura baja.
- Criaturas hostiles con nombres y comportamiento de persecución.
- Apariciones que pueden producirse mientras el jugador explora o duerme.
- Aldeanos con respuestas contextuales según palabras clave y personalidad determinista.
- Botón de chat HABLAR que propone escribir !talk; también ofrece preguntas rápidas.
- Preguntas libres escribiendo en el chat: !talk ¿qué sabes del pozo?
- Opciones de sonido y lectura:
  - !mycvoz on / !mycvoz off
  - !mycmodo texto, !mycmodo voz, !mycmodo ambos, !mycmodo ninguno
- Diario de campo, amuleto de calma, bolsa de sal y sello ritual.
- Los sonidos vocales actuales usan muestras de aldeano incluidas en Minecraft con variación de tono; todavía no son actuaciones de voz grabadas ni lectura TTS de cada frase.

## Compilar con GitHub Actions

1. Abre la pestaña Actions del repositorio.
2. Selecciona Build Misterio y Cordura 1.15.2.
3. Abre la ejecución más reciente.
4. Descarga el artefacto MisterioYCordura-Forge-1.15.2.
5. Extrae el ZIP y copia el JAR en la carpeta mods de Minecraft Forge 1.15.2.

## Límites conocidos de esta entrega

Esta rama contiene una base funcional ampliada para 1.15.2. No se debe confundir la lista de objetivos Ultimate con funciones ya implementadas: el chat usa un intérprete local de palabras clave (no una IA conversacional real), los aldeanos muestran un indicador emocional sobre su nombre (no un nuevo modelo facial), y las voces son variaciones de sonidos vanilla. La adaptación Bedrock es un proyecto separado y no se incluye en este JAR.
