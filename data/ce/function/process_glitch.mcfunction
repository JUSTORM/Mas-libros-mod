# Efecto visual continuo y pulsos de interferencia cada 2 segundos.
scoreboard players remove @s ce_glitch_time 1
scoreboard players add @s ce_glitch_pulse 1
particle minecraft:portal ~ ~1 ~ 0.18 0.35 0.18 0.01 1
execute if score @s ce_glitch_pulse matches 40.. run function ce:glitch_pulse
execute if score @s ce_glitch_time matches ..0 run scoreboard players reset @s ce_glitch_lvl
execute if score @s ce_glitch_time matches ..0 run scoreboard players reset @s ce_glitch_pulse
