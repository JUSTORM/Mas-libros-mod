# ERROR: activar solo si el golpe se hizo con un arma encantada.
execute if items entity @s weapon.mainhand *[minecraft:enchantments~{levels:{"ce:error":1}}] at @s as @e[type=!minecraft:player,distance=0.1..6,sort=nearest,limit=1,nbt={HurtTime:10s}] run scoreboard players set @s ce_glitch_lvl 2
execute if items entity @s weapon.mainhand *[minecraft:enchantments~{levels:{"ce:error":1}}] at @s as @e[type=!minecraft:player,distance=0.1..6,sort=nearest,limit=1,nbt={HurtTime:10s}] run scoreboard players set @s ce_glitch_time 300
execute if items entity @s weapon.mainhand *[minecraft:enchantments~{levels:{"ce:error":1}}] at @s as @e[type=!minecraft:player,distance=0.1..6,sort=nearest,limit=1,nbt={HurtTime:10s}] run scoreboard players set @s ce_glitch_pulse 0
execute if items entity @s weapon.mainhand *[minecraft:enchantments~{levels:{"ce:error":1}}] at @s as @e[type=!minecraft:player,distance=0.1..6,sort=nearest,limit=1,nbt={HurtTime:10s}] at @s run particle minecraft:witch ~ ~1 ~ 0.3 0.5 0.3 0.05 20
advancement revoke @s only ce:error_hit
