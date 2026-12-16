package justorm.templobugeado;

import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.Set;

import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Habilidades de tala y minería en cadena.
 *
 * Los drops se calculan con el bloque, el jugador y la herramienta originales.
 * Así Minecraft conserva el comportamiento normal de Fortuna y Toque de Seda.
 */
public final class MiningEnchantments {
    private static final ResourceKey<Enchantment> TALADOR =
            enchantmentKey("talador_ayudante");
    private static final ResourceKey<Enchantment> MINADOR =
            enchantmentKey("minador_ayudante");

    private static final int MAX_CHAINED_BLOCKS = 512;
    private static final Direction[] DIRECTIONS = Direction.values();

    private MiningEnchantments() {
    }

    public static void register() {
        PlayerBlockBreakEvents.AFTER.register(MiningEnchantments::afterBlockBreak);
    }

    private static ResourceKey<Enchantment> enchantmentKey(String path) {
        return ResourceKey.create(
                Registries.ENCHANTMENT,
                ResourceLocation.fromNamespaceAndPath(TemploBugeado.MOD_ID, path)
        );
    }

    private static int level(ServerLevel level, ItemStack tool, ResourceKey<Enchantment> key) {
        Holder<Enchantment> enchantment = level.registryAccess()
                .lookupOrThrow(Registries.ENCHANTMENT)
                .get(key)
                .orElse(null);

        return enchantment == null ? 0
                : EnchantmentHelper.getItemEnchantmentLevel(enchantment, tool);
    }

    private static void afterBlockBreak(
            Level world,
            Player player,
            BlockPos pos,
            BlockState originalState,
            BlockEntity blockEntity
    ) {
        if (!(world instanceof ServerLevel level) || player.isCreative()) {
            return;
        }

        ItemStack tool = player.getMainHandItem();

        if (level(level, tool, TALADOR) > 0 && originalState.is(BlockTags.LOGS)) {
            fellConnectedLogs(level, player, tool, pos);
            return;
        }

        if (level(level, tool, MINADOR) > 0 && isSupportedOre(originalState)) {
            mineConnectedOre(level, player, tool, pos, originalState);
        }
    }

    private static void fellConnectedLogs(
            ServerLevel level,
            Player player,
            ItemStack tool,
            BlockPos origin
    ) {
        Set<BlockPos> visited = new HashSet<>();
        ArrayDeque<BlockPos> queue = new ArrayDeque<>();

        for (Direction direction : DIRECTIONS) {
            BlockPos next = origin.relative(direction);
            if (level.getBlockState(next).is(BlockTags.LOGS) && visited.add(next)) {
                queue.addLast(next);
            }
        }

        while (!queue.isEmpty() && visited.size() <= MAX_CHAINED_BLOCKS) {
            BlockPos current = queue.removeFirst();

            for (Direction direction : DIRECTIONS) {
                BlockPos next = current.relative(direction);
                if (visited.size() >= MAX_CHAINED_BLOCKS) {
                    break;
                }
                if (level.getBlockState(next).is(BlockTags.LOGS) && visited.add(next)) {
                    queue.addLast(next);
                }
            }
        }

        dropAndRemove(level, player, tool, visited);
    }

    private static void mineConnectedOre(
            ServerLevel level,
            Player player,
            ItemStack tool,
            BlockPos origin,
            BlockState originalState
    ) {
        TagKey<net.minecraft.world.level.block.Block> oreTag = oreTag(originalState);
        if (oreTag == null || originalState.is(Blocks.ANCIENT_DEBRIS)) {
            return;
        }

        Set<BlockPos> visited = new HashSet<>();
        ArrayDeque<BlockPos> queue = new ArrayDeque<>();

        for (Direction direction : DIRECTIONS) {
            BlockPos next = origin.relative(direction);
            BlockState nextState = level.getBlockState(next);
            if (!nextState.is(Blocks.ANCIENT_DEBRIS)
                    && nextState.is(oreTag)
                    && visited.add(next)) {
                queue.addLast(next);
            }
        }

        while (!queue.isEmpty() && visited.size() <= MAX_CHAINED_BLOCKS) {
            BlockPos current = queue.removeFirst();

            for (Direction direction : DIRECTIONS) {
                BlockPos next = current.relative(direction);
                if (visited.size() >= MAX_CHAINED_BLOCKS) {
                    break;
                }

                BlockState nextState = level.getBlockState(next);
                if (!nextState.is(Blocks.ANCIENT_DEBRIS)
                        && nextState.is(oreTag)
                        && visited.add(next)) {
                    queue.addLast(next);
                }
            }
        }

        dropAndRemove(level, player, tool, visited);
    }

    private static boolean isSupportedOre(BlockState state) {
        return oreTag(state) != null && !state.is(Blocks.ANCIENT_DEBRIS);
    }

    private static TagKey<net.minecraft.world.level.block.Block> oreTag(BlockState state) {
        if (state.is(BlockTags.COAL_ORES)) return BlockTags.COAL_ORES;
        if (state.is(BlockTags.IRON_ORES)) return BlockTags.IRON_ORES;
        if (state.is(BlockTags.COPPER_ORES)) return BlockTags.COPPER_ORES;
        if (state.is(BlockTags.GOLD_ORES)) return BlockTags.GOLD_ORES;
        if (state.is(BlockTags.REDSTONE_ORES)) return BlockTags.REDSTONE_ORES;
        if (state.is(BlockTags.LAPIS_ORES)) return BlockTags.LAPIS_ORES;
        if (state.is(BlockTags.DIAMOND_ORES)) return BlockTags.DIAMOND_ORES;
        if (state.is(BlockTags.EMERALD_ORES)) return BlockTags.EMERALD_ORES;
        return null;
    }

    private static void dropAndRemove(
            ServerLevel level,
            Player player,
            ItemStack tool,
            Set<BlockPos> positions
    ) {
        for (BlockPos pos : positions) {
            BlockState state = level.getBlockState(pos);
            if (state.isAir()) {
                continue;
            }

            BlockEntity blockEntity = level.getBlockEntity(pos);
            Block.dropResources(state, level, pos, blockEntity, player, tool);
            level.destroyBlock(pos, false);
        }
    }
}
