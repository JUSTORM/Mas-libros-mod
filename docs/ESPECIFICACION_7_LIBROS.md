# Especificación de los 7 libros (versión 0.2.0)

Esta especificación conserva las reglas acordadas. Los JSON de `data/ce/enchantment/`
registran los siete encantamientos en los datos del proyecto; **no implementan por sí
solos sus habilidades**. Las mecánicas marcadas como pendientes requieren código
Java/Fabric y pruebas en Minecraft 26.3.

## 1. Esquivo
- Aplicación: pantalones.
- Al recibir un golpe: 75% de probabilidad de anularlo por completo.
- Requiere interceptar el daño antes de aplicarlo.

## 2. Contra Ataque
- Aplicación: cualquier pieza de armadura.
- Al recibir un golpe: 40% de probabilidad de devolver 10 puntos de daño al atacante.
- Daño fijo, sin escalar por la armadura del atacante.
- Si está en varias piezas, la probabilidad sigue siendo 40%, no se acumula.
- El objetivo es cualquier entidad que haya causado el golpe.

## 3. Super Encantamiento
- Aplicación: equipo compatible.
- Añade al objeto todos los encantamientos positivos compatibles, incluidos los
  encantamientos personalizados añadidos posteriormente, al nivel real 255.
- La interfaz debe mostrar 1000 en números romanos cuando el nivel real sea 255.
- Excluye todas las maldiciones/encantamientos negativos, incluido Tronco Travieso.
- Respeta incompatibilidades. No debe combinar Tronco Travieso con Talador Ayudante.
- Restricción de un objeto: si se recibe otro objeto Super Encantamiento, se suelta
  automáticamente, excepto cuando se obtiene por comandos. Al desencantarlo o al
  desaparecer el objeto, se libera la restricción.
- La asignación dinámica de encantamientos y la restricción requieren lógica Java.

## 4. Tronco Travieso
- Aplicación: hachas.
- Maldición: cada tronco/tallo talado se reemplaza por un tipo aleatorio distinto.
- Incluye maderas del Overworld, tallos carmesíes y distorsionados del Nether y
  maderas de otras dimensiones que existan en el mundo/modpack.
- No es compatible con Talador Ayudante.

## 5. Talador Ayudante
- Aplicación: hachas.
- Probabilidad: 100%.
- Al romper un tronco, tala el árbol completo.
- Debe detectar árboles de cualquier tipo/dimensión sin romper bloques ajenos al árbol.
- No es compatible con Tronco Travieso.

## 6. Minador Ayudante
- Aplicación: picos.
- Probabilidad: 100%.
- Al romper un bloque de una mena compatible, rompe toda la veta conectada.
- Cada bloque debe soltar sus drops normales usando el pico y sus encantamientos.
- Toque de Seda debe funcionar solo donde Minecraft lo permite; no inventa un efecto
  para bloques en los que no cambia los drops.
- Fortuna debe conservar las cantidades y probabilidades normales de Fortuna.
- Excluye escombros ancestrales (Ancient Debris).

## 7. Volador
- Aplicación: pechera.
- Siempre activo (100%, sin tirada de probabilidad).
- Permite vuelo libre equivalente al vuelo de Creativo, sin añadir contenido de Avaritia.
- Requiere sincronización de habilidades de jugador entre servidor y cliente.

## Estado técnico de 0.2.0
- Añadidos los siete registros de encantamiento y sus tags de compatibilidad.
- Tronco Travieso y Talador Ayudante comparten un grupo de incompatibilidad de datos.
- Conservados los tres registros existentes: Error, Reflejo y Saturación.
- Conservados los recursos de Templo Bugeado y las pociones Glitch.
- Pendiente: implementar las habilidades en código Java/Fabric, completar el libro Super
  Encantamiento (incluido nivel 255/visualización romana), y probar todo dentro del juego.
