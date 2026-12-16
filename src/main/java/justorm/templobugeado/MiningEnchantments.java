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
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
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
                Identifier.fromNamespaceAndPath(TemploBugeado.MOD_ID, path)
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
            fellConnectedLogs(level, player, tool, pos, originalState);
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
            BlockPos origin,
            BlockState originState
    ) {
        Set<BlockPos> visited = new HashSet<>();
        ArrayDeque<BlockPos> queue = new ArrayDeque<>();

        for (Direction direction : DIRECTIONS) {
            BlockPos next = origin.relative(direction);
            BlockState nextState = level.getBlockState(next);
            if (isSameTreeLog(nextState, originState) && visited.add(next)) {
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
                if (isSameTreeLog(level.getBlockState(next), originState) && visited.add(next)) {
                    queue.addLast(next);
                }
            }
        }

        dropAndRemove(level, player, tool, visited);
    }

    // Evita que dos árboles de especies distintas se talen como si fueran uno.
    // Se admiten todos los estados del mismo bloque (por ejemplo, troncos con eje distinto).
    private static boolean isSameTreeLog(BlockState candidate, BlockState origin) {
        return candidate.is(BlockTags.LOGS) && candidate.getBlock() == origin.getBlock();
    }

    private static void mineConnectedOre(
            ServerLevel level,
            Player player,
            ItemStack tool,
            BlockPos origin,
            BlockState originalState
    ) {
        int oreFamily = oreFamily(originalState);
        if (oreFamily == 0 || originalState.is(Blocks.ANCIENT_DEBRIS)) {
            return;
        }

        Set<BlockPos> visited = new HashSet<>();
        ArrayDeque<BlockPos> queue = new ArrayDeque<>();

        for (Direction direction : DIRECTIONS) {
            BlockPos next = origin.relative(direction);
            BlockState nextState = level.getBlockState(next);
            if (oreFamily(nextState) == oreFamily && visited.add(next)) {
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

                if (oreFamily(level.getBlockState(next)) == oreFamily && visited.add(next)) {
                    queue.addLast(next);
                }
            }
        }

        dropAndRemove(level, player, tool, visited);
    }

    private static boolean isSupportedOre(BlockState state) {
        return oreFamily(state) != 0 && !state.is(Blocks.ANCIENT_DEBRIS);
    }

    // Clasifica por el identificador del bloque para evitar depender de tags
    // que no existen en todas las versiones. También reconoce ores de mods
    // cuando conservan el nombre habitual de la familia (por ejemplo, ruby_ore
    // no se clasifica, pero modid:deepslate_diamond_ore sí).
    private static int oreFamily(BlockState state) {
        if (state.isAir() || state.is(Blocks.ANCIENT_DEBRIS)) return 0;
        String path = net.minecraft.core.registries.BuiltInRegistries.BLOCK
                .getKey(state.getBlock()).getPath().toLowerCase(java.util.Locale.ROOT);
        if (path.contains("coal_ore")) return 1;
        if (path.contains("iron_ore")) return 2;
        if (path.contains("copper_ore")) return 3;
        if (path.contains("gold_ore")) return 4;
        if (path.contains("redstone_ore")) return 5;
        if (path.contains("lapis_ore")) return 6;
        if (path.contains("diamond_ore")) return 7;
        if (path.contains("emerald_ore")) return 8;
        return 0;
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
