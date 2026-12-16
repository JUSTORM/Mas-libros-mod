# Reinicia el temporizador y realiza una comprobacion de aparicion.
scoreboard players set #timer ce_temple_cd 0
execute store result score #chance ce_rng run random value 1..100
# 35% de probabilidad cada 2 minutos; antes era 15% y a 45 bloques.
execute if score #chance ce_rng matches ..35 as @r at @s run function ce:build_temple_offset
