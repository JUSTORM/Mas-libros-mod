# Base y piramide escalonada negra y morada (missing texture)
fill ~-7 ~-1 ~-7 ~7 ~0 ~7 minecraft:black_concrete
fill ~-6 ~1 ~-6 ~6 ~1 ~6 minecraft:purple_concrete
fill ~-5 ~2 ~-5 ~5 ~2 ~5 minecraft:black_concrete
fill ~-4 ~3 ~-4 ~4 ~3 ~4 minecraft:purple_concrete
fill ~-3 ~4 ~-3 ~3 ~4 ~3 minecraft:black_concrete
fill ~-2 ~5 ~-2 ~2 ~5 ~2 minecraft:purple_concrete
fill ~-1 ~6 ~-1 ~1 ~6 ~1 minecraft:black_concrete
setblock ~ ~7 ~ minecraft:crying_obsidian
# Torres frontales estilo templo del desierto
fill ~-7 ~1 ~-7 ~-5 ~6 ~-5 minecraft:polished_blackstone
fill ~5 ~1 ~-7 ~7 ~6 ~-5 minecraft:purple_terracotta
fill ~-6 ~7 ~-6 ~-6 ~7 ~-6 minecraft:amethyst_block
fill ~6 ~7 ~-6 ~6 ~7 ~-6 minecraft:amethyst_block
# Entrada frontal
fill ~-1 ~1 ~-7 ~1 ~3 ~-5 minecraft:air
# Interior hueco de la piramide
fill ~-4 ~1 ~-4 ~4 ~3 ~4 minecraft:air
setblock ~ ~0 ~ minecraft:purple_stained_glass
# Pozo central y camara subterranea
fill ~-1 ~-9 ~-1 ~1 ~-1 ~1 minecraft:obsidian
fill ~ ~-9 ~ ~ ~-1 ~ minecraft:air
fill ~-4 ~-13 ~-4 ~4 ~-9 ~4 minecraft:obsidian
fill ~-3 ~-12 ~-3 ~3 ~-10 ~3 minecraft:air
setblock ~ ~-12 ~ minecraft:crying_obsidian
# 4 Cofres con los porcentajes exactos (100%, 75%, 50%, 20%)
setblock ~ ~-12 ~-2 minecraft:chest[facing=south]
setblock ~ ~-12 ~2 minecraft:chest[facing=north]
setblock ~2 ~-12 ~ minecraft:chest[facing=west]
setblock ~-2 ~-12 ~ minecraft:chest[facing=east]
# Cofre Norte: 100% libro Error
item replace block ~ ~-12 ~-2 container.13 with minecraft:enchanted_book[minecraft:custom_name='{"text":"Error","color":"dark_purple","italic":false}',minecraft:stored_enchantments={levels:{"ce:error":1}}]
# Cofre Sur: 75% libro Error
execute store result score #c2 ce_rng run random value 1..100
execute if score #c2 ce_rng matches ..75 run item replace block ~ ~-12 ~2 container.13 with minecraft:enchanted_book[minecraft:custom_name='{"text":"Error","color":"dark_purple","italic":false}',minecraft:stored_enchantments={levels:{"ce:error":1}}]
# Cofre Este: 50% libro Error
execute store result score #c3 ce_rng run random value 1..100
execute if score #c3 ce_rng matches ..50 run item replace block ~ ~-12 ~ container.13 with minecraft:enchanted_book[minecraft:stored_enchantments={levels:{"ce:error":1}}]
# Cofre Oeste: 20% libro Error
execute store result score #c4 ce_rng run random value 1..100
execute if score #c4 ce_rng matches ..20 run item replace block ~-2 ~-12 ~ container.13 with minecraft:enchanted_book[minecraft:custom_name='{"text":"Error","color":"dark_purple","italic":false}',minecraft:stored_enchantments={levels:{"ce:error":1}}]