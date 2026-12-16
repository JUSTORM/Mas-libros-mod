# Pocion Glitch 1: 15 segundos
scoreboard players set @s ce_glitch_lvl 1
scoreboard players set @s ce_glitch_time 300
scoreboard players set @s ce_glitch_pulse 0
particle minecraft:portal ~ ~1 ~ 0.4 0.5 0.4 0.1 25
advancement revoke @s only ce:drink_glitch_1
