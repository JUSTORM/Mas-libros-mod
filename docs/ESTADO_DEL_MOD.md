# Estado de desarrollo

## Base añadida en la rama mod-java-base

- Se añadió el punto de entrada Java de Fabric: `TemploBugeado`.
- Se conectó el punto de entrada en `fabric.mod.json`.
- Se añadió GitHub Actions en `.github/workflows/build.yml`.
- El flujo prepara Java 25, ejecuta Gradle y guarda los JAR generados como artefacto.

## Importante

Esta etapa comprueba y prepara la estructura Java/Fabric. Todavía NO implementa las
habilidades de Esquivo, Contra Ataque, Super Encantamiento, Tronco Travieso,
Talador Ayudante, Minador Ayudante ni Volador. Tampoco debe considerarse un mod
jugable completo hasta añadir esas mecánicas y probarlas dentro de Minecraft 26.3.
