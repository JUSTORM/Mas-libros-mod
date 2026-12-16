execute as @e[distance=0.1..5,type=!minecraft:item,type=!minecraft:player] run scoreboard players set @s ce_glitch_lvl 2
execute as @e[distance=0.1..5,type=!minecraft:item,type=!minecraft:player] run scoreboard players set @s ce_glitch_time 300
execute as @e[distance=0.1..5,type=!minecraft:item,type=!minecraft:player] run scoreboard players set @s ce_glitch_pulse 0
particle minecraft:portal ~ ~1 ~ 1.5 0.5 1.5 0.1 40
