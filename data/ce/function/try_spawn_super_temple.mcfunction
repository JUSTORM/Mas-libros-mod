# Reinicia el temporizador y realiza una comprobacion de aparicion del templo Super.
scoreboard players set #super_timer ce_super_temple_cd 0
execute store result score #super_chance ce_rng run random value 1..100
execute if score #super_chance ce_rng matches ..35 as @r at @s run function ce:build_super_temple_offset
