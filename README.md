# Joaco's Mobs (Forge 1.20.1, Java 17)

Mob incluido: **Camello Freezer** (`joacosmobs:freezer_camel`) con 5 formas y poderes de Freezer.

## Cómo compilar
1. Instalá JDK 17.
2. Bajá el MDK de Forge 1.20.1 (47.3.0) desde files.minecraftforge.net y copiá de ahí a esta carpeta: `gradlew`, `gradlew.bat` y `gradle/wrapper/gradle-wrapper.jar`.
   (Si ya tenés Gradle instalado, alcanza con correr `gradle wrapper --gradle-version 8.1.1`.)
3. `./gradlew build` -> el .jar queda en `build/libs/joacosmobs-1.0.0.jar`. Ponelo en `mods/` junto con Terramity.
4. Para probar en desarrollo: `./gradlew runClient`.

## Uso
- Creativo > Huevos de aparición > Huevo de Camello Freezer. También: `/summon joacosmobs:freezer_camel`.
- Ataca solo al Ultra Sniffer (cualquier mob de otro mod con "sniffer" en su ID) y a mobs hostiles; contra jugadores solo si lo golpean.
- El Ultra Sniffer también lo ataca a él.
- Si no querés que la Death Ball/Supernova rompan bloques: `/gamerule mobGriefing false`.

## Poderes
- Death Beam: rayo instantáneo que atraviesa.
- Death Ball: esfera que explota.
- Kiai: onda de choque cuerpo a cuerpo.
- Supernova (forma 3+): carga ~3 s y cae una esfera gigante.
- Formas por vida: >75% / >50% / >25% / >10% / Golden (<=10%). Cada forma sube daño y velocidad.

## Ajustes rápidos
Vida, daño y cooldowns están en `FreezerCamelEntity.java` (`createAttributes`, `DMG_MULT`, `beamCd`, etc).
