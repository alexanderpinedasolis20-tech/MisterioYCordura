# MISTERIO Y CORDURA: EL HORROR
### Edición de desarrollo para Minecraft Java 1.15.2

- Minecraft Java Edition **1.15.2**
- Minecraft Forge **31.2.57**
- Java **8**
- ID: `misterio_y_cordura`

## Estructuras grandes

Al entrar por primera vez en el mundo se crea un conjunto de diez lugares explorables alrededor de la posición inicial. Son construcciones con planta, muros, techo, habitaciones, torre, tumbas, túneles y decoración; no son montones de tres bloques.

- Pozo de piedra con brocal y profundidad.
- Cabaña de madera con varias habitaciones, ventanas, ático y chimenea.
- Campamento con tres tiendas, fogata y almacén.
- Torre de vigilancia de varios niveles.
- Cementerio amurallado con lápidas y mausoleo.
- Altar ceremonial con círculo y pilares.
- Iglesia abandonada con nave, bancos y campanario.
- Mina con entrada reforzada y túnel profundo.
- Búnker/laboratorio subterráneo con cámaras y pasillos.
- Estación abandonada con andén, techo y vías.

Se colocan una sola vez alrededor del punto inicial. Esta entrega todavía no genera estructuras de forma natural en cada bioma/chunk.

## Sistemas incluidos en esta base

- Cordura guardada en los datos del jugador.
- Eventos ambientales, especialmente de noche o con cordura baja.
- Enemigos hostiles basados en Husk con nombres y persecución.
- Evento de visitante nocturno mientras el jugador duerme.
- Aldeanos con respuestas locales por categorías y variaciones por UUID.
- Al hacer clic derecho en un aldeano aparecen opciones rápidas y el botón de chat **[HABLAR]**.
- Pregunta libre en el chat: `!talk ¿qué sabes del pozo?`
- Modos de diálogo: `!mycmodo texto`, `voz`, `ambos` o `ninguno`.
- Controles de sonido: `!mycvoz on` / `!mycvoz off`.
- Diario, amuleto de calma, bolsa de sal y sello ritual.

## Límites conocidos

Esta rama es una base ampliada, no la lista completa de 100 funciones. Las preguntas usan un intérprete local por palabras clave, no una IA conversacional. Los estados emocionales se muestran como iconos en el nombre del aldeano; no reemplazan el modelo facial. Los sonidos son variaciones de tono de la voz ambiental vanilla, no líneas de voz grabadas ni TTS. Los enemigos actuales reutilizan el Husk vanilla con nombres distintos. Las diez estructuras aparecen al primer ingreso alrededor del spawn, no mediante generación natural en todos los biomas. Bedrock requiere un Add-on aparte y no está incluido en este JAR.

## Compilar

Abre la pestaña **Actions**, selecciona **Build Misterio y Cordura 1.15.2**, entra en la ejecución terminada correctamente y descarga el artefacto **MisterioYCordura-Forge-1.15.2**. Extrae el ZIP y copia el JAR en `mods` de tu instancia Forge 1.15.2.
