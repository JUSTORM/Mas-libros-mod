execute as @e[distance=0.5..6,type=!minecraft:item] run damage @s 6 minecraft:thorns
execute if entity @s[nbt={active_effects:[{id:"minecraft:poison"}]}] as @e[distance=0.5..6,type=!minecraft:item] run effect give @s minecraft:poison 5 0
execute if entity @s[nbt={active_effects:[{id:"minecraft:wither"}]}] as @e[distance=0.5..6,type=!minecraft:item] run effect give @s minecraft:wither 5 0
execute if entity @s[nbt={active_effects:[{id:"minecraft:slowness"}]}] as @e[distance=0.5..6,type=!minecraft:item] run effect give @s minecraft:slowness 5 1
execute if entity @s[nbt={active_effects:[{id:"minecraft:weakness"}]}] as @e[distance=0.5..6,type=!minecraft:item] run effect give @s minecraft:weakness 5 1
execute if entity @s[nbt={active_effects:[{id:"minecraft:blindness"}]}] as @e[distance=0.5..6,type=!minecraft:item] run effect give @s minecraft:blindness 5 0
execute if score @s ce_glitch_time matches 1.. as @e[distance=0.5..6,type=!minecraft:item] run scoreboard players operation @s ce_glitch_lvl = @p ce_glitch_lvl
execute if score @s ce_glitch_time matches 1.. as @e[distance=0.5..6,type=!minecraft:item] run scoreboard players operation @s ce_glitch_time = @p ce_glitch_time