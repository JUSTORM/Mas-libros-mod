execute store result score @s ce_rng run random value 1..5
execute if score @s ce_rng matches 1 run effect give @s minecraft:weakness 3 0 true
execute if score @s ce_rng matches 2 run effect give @s minecraft:slowness 3 0 true
execute if score @s ce_rng matches 3 run effect give @s minecraft:mining_fatigue 3 0 true
execute if score @s ce_rng matches 4 run effect give @s minecraft:nausea 3 0 true
execute if score @s ce_rng matches 5 run effect give @s minecraft:darkness 2 0 true
particle minecraft:witch ~ ~1 ~ 0.35 0.5 0.35 0.04 12
