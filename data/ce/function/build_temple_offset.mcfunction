# Aparece cerca del jugador y ajusta la altura a la superficie del terreno.
# Mantenerlo cerca evita intentar construir en chunks que no estan cargados.
execute positioned ~8 ~ ~8 positioned over motion_blocking_no_leaves run function ce:invocar_templo
