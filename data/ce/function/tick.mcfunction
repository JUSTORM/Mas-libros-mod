# 1. Saturacion en el casco
execute as @a if items entity @s armor.head *[minecraft:enchantments~{levels:{"ce:saturacion":1}}] run effect give @s minecraft:saturation 1 1 true

# 2. Detectar bebida o lanzamiento de Pocion de Glitch
# Las pociones bebibles se detectan individualmente mediante advancements.
execute as @a[scores={ce_threw_potion=1..}] at @s run function ce:check_splash
scoreboard players reset @a ce_threw_potion

# 3. Error se activa mediante el advancement ce:error_hit al golpear una entidad.

# 4. Efecto Glitch activo (30% lvl 1, 50% lvl 2, 75% lvl 3 de fallar ataques)
execute as @e[scores={ce_glitch_time=1..}] at @s run function ce:process_glitch

# 5. Reflejo en pechera (devuelve daño y efectos negativos)
execute as @a[scores={ce_hurt=1..}] if items entity @s armor.chest *[minecraft:enchantments~{levels:{"ce:reflejo":1}}] at @s run function ce:process_reflejo
scoreboard players reset @a ce_hurt

# 6. Generacion aleatoria y silenciosa del Templo Bugeado
scoreboard players add #timer ce_temple_cd 1
execute if score #timer ce_temple_cd matches 2400.. run function ce:try_spawn_temple
# 7. Generacion aleatoria y silenciosa del Templo blanco y celeste del Super Encantamiento
scoreboard players add #super_timer ce_super_temple_cd 1
execute if score #super_timer ce_super_temple_cd matches 2400.. run function ce:try_spawn_super_temple
