package justorm.templobugeado;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public final class UtilityEnchantments {
    private static final ResourceKey<Enchantment> TRONCO_TRAVIESO = key("tronco_travieso");
    private static final ResourceKey<Enchantment> VOLADOR = key("volador");
    private static final Set<UUID> FLIGHT_GRANTED_BY_MOD = new HashSet<>();

    private UtilityEnchantments() {
    }

    public static void register() {
        PlayerBlockBreakEvents.BEFORE.register(UtilityEnchantments::replaceLogDrop);
        ServerTickEvents.END_SERVER_TICK.register(UtilityEnchantments::updateFlight);
    }

    private static ResourceKey<Enchantment> key(String path) {
        return ResourceKey.create(
                Registries.ENCHANTMENT,
                Identifier.fromNamespaceAndPath(TemploBugeado.MOD_ID, path)
        );
    }

    private static int enchantmentLevel(ServerLevel world, ItemStack stack,
                                        ResourceKey<Enchantment> key) {
        Holder<Enchantment> enchantment = world.registryAccess()
                .lookupOrThrow(Registries.ENCHANTMENT)
                .get(key)
                .orElse(null);
        return enchantment == null ? 0
                : EnchantmentHelper.getItemEnchantmentLevel(enchantment, stack);
    }

    // Tronco Travieso sustituye el bloque talado por otro tronco/tallo registrado.
    private static boolean replaceLogDrop(net.minecraft.world.level.Level world,
                                          Player player, BlockPos pos,
                                          BlockState state,
                                          net.minecraft.world.level.block.entity.BlockEntity blockEntity) {
        if (!(world instanceof ServerLevel level) || player.isCreative()
                || !state.is(BlockTags.LOGS)) {
            return true;
        }

        if (enchantmentLevel(level, player.getMainHandItem(), TRONCO_TRAVIESO) <= 0) {
            return true;
        }

        List<Block> alternatives = BuiltInRegistries.BLOCK.stream()
                .filter(block -> block != state.getBlock())
                .filter(block -> block.defaultBlockState().is(BlockTags.LOGS))
                .filter(block -> !block.asItem().equals(net.minecraft.world.item.Items.AIR))
                .toList();

        if (!alternatives.isEmpty()) {
            Block chosen = alternatives.get(level.getRandom().nextInt(alternatives.size()));
            Block.popResource(level, pos, new ItemStack(chosen.asItem()));
        }

        level.setBlock(pos, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 3);
        return false;
    }

    // Volador concede vuelo en supervivencia mientras la pechera encantada esté equipada.
    private static void updateFlight(MinecraftServer server) {
        for (ServerLevel world : server.getAllLevels()) {
            for (Player player : world.players()) {
                UUID id = player.getUUID();
                if (player.isCreative() || player.isSpectator()) {
                    continue;
                }

                ItemStack chest = player.getItemBySlot(EquipmentSlot.CHEST);
                boolean hasVolador = enchantmentLevel(world, chest, VOLADOR) > 0;

                if (hasVolador) {
                    if (!player.getAbilities().mayfly) {
                        player.getAbilities().mayfly = true;
                        player.onUpdateAbilities();
                    }
                    FLIGHT_GRANTED_BY_MOD.add(id);
                } else if (FLIGHT_GRANTED_BY_MOD.remove(id)) {
                    player.getAbilities().mayfly = false;
                    player.getAbilities().flying = false;
                    player.onUpdateAbilities();
                }
            }
        }
    }
}
