scoreboard players set @s ce_glitch_pulse 0
execute store result score @s ce_rng run random value 1..100
# Probabilidad por nivel: I 30%, II 50%, III 75%.
execute if score @s ce_glitch_lvl matches 1 if score @s ce_rng matches ..30 run function ce:glitch_debuff
execute if score @s ce_glitch_lvl matches 2 if score @s ce_rng matches ..50 run function ce:glitch_debuff
execute if score @s ce_glitch_lvl matches 3 if score @s ce_rng matches ..75 run function ce:glitch_debuff
