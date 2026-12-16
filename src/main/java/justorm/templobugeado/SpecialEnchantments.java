package justorm.templobugeado;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.minecraft.commands.Commands;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.entity.item.ItemEntity;

/**
 * Implementación de Esquivo, Contra Ataque y Super Encantamiento.
 */
public final class SpecialEnchantments {
    private static final ResourceKey<Enchantment> ESQUIVO = key("esquivo");
    private static final ResourceKey<Enchantment> CONTRA_ATAQUE = key("contra_ataque");
    private static final ResourceKey<Enchantment> SUPER = key("super_encantamiento");

    private SpecialEnchantments() {
    }

    public static void register() {
        ServerLivingEntityEvents.ALLOW_DAMAGE.register(SpecialEnchantments::tryDodge);
        ServerLivingEntityEvents.AFTER_DAMAGE.register(SpecialEnchantments::tryCounterAttack);
        ServerTickEvents.END_SERVER_TICK.register(SpecialEnchantments::applySuperEnchantments);
    }

    private static ResourceKey<Enchantment> key(String path) {
        return ResourceKey.create(
                Registries.ENCHANTMENT,
                Identifier.fromNamespaceAndPath(TemploBugeado.MOD_ID, path)
        );
    }

    private static int level(ServerLevel world, ItemStack stack, ResourceKey<Enchantment> key) {
        Holder<Enchantment> enchantment = world.registryAccess()
                .lookupOrThrow(Registries.ENCHANTMENT)
                .get(key)
                .orElse(null);
        return enchantment == null ? 0
                : EnchantmentHelper.getItemEnchantmentLevel(enchantment, stack);
    }

    // Esquivo: 75% de probabilidad de cancelar el golpe si los pantalones lo tienen.
    private static boolean tryDodge(LivingEntity entity,
                                   net.minecraft.world.damagesource.DamageSource source,
                                   float amount) {
        if (!(entity.level() instanceof ServerLevel world) || !(entity instanceof Player player)) {
            return true;
        }
        ItemStack leggings = player.getItemBySlot(EquipmentSlot.LEGS);
        if (level(world, leggings, ESQUIVO) <= 0) {
            return true;
        }
        return world.getRandom().nextFloat() >= 0.75F;
    }

    // Contra Ataque: una sola tirada del 40% aunque varias piezas tengan el encantamiento.
    // El daño se aplica como daño de espinas del juego y no se vuelve a reflejar.
    private static void tryCounterAttack(LivingEntity entity,
                                         net.minecraft.world.damagesource.DamageSource source,
                                         float baseDamageTaken,
                                         float damageTaken,
                                         boolean blocked) {
        if (blocked || damageTaken <= 0.0F || !(entity.level() instanceof ServerLevel world)) {
            return;
        }
        if (source.is(net.minecraft.world.damagesource.DamageTypes.THORNS)) {
            return;
        }

        boolean hasCounterAttack = false;
        for (EquipmentSlot slot : List.of(EquipmentSlot.HEAD, EquipmentSlot.CHEST,
                EquipmentSlot.LEGS, EquipmentSlot.FEET)) {
            ItemStack armor = entity.getItemBySlot(slot);
            if (level(world, armor, CONTRA_ATAQUE) > 0) {
                hasCounterAttack = true;
                break;
            }
        }
        if (!hasCounterAttack || world.getRandom().nextFloat() >= 0.40F) {
            return;
        }

        LivingEntity attacker = source.getEntity() instanceof LivingEntity livingAttacker
                ? livingAttacker : null;
        if (attacker != null && attacker.isAlive() && attacker != entity) {
            attacker.hurtServer(world, world.damageSources().thorns(entity), 10.0F);
        }
    }

    // Super Encantamiento: aplica encantamientos compatibles a nivel real 255.
    // Se excluyen las maldiciones y los encantamientos negativos del propio mod.
    private static void applySuperEnchantments(net.minecraft.server.MinecraftServer server) {
        for (ServerLevel world : server.getAllLevels()) {
            for (Player player : world.players()) {
                // Los administradores pueden conservar varios objetos creados por comandos.
                boolean commandBypass = player instanceof ServerPlayer serverPlayer
                        && serverPlayer.permissions().hasPermission(Commands.LEVEL_ADMINS);
                if (!commandBypass) {
                    enforceSingleSuperItem(world, player);
                }

                // Inventario principal, barra rápida y mano secundaria.
                for (ItemStack stack : player.getInventory().getNonEquipmentItems()) {
                    applySuperIfPresent(world, stack);
                }

                // Super Encantamiento también debe funcionar en armadura equipada.
                for (EquipmentSlot slot : List.of(EquipmentSlot.HEAD, EquipmentSlot.CHEST,
                        EquipmentSlot.LEGS, EquipmentSlot.FEET)) {
                    applySuperIfPresent(world, player.getItemBySlot(slot));
                }
            }
        }
    }

    /**
     * Solo permite un objeto con Super Encantamiento por jugador.
     * Al retirar o desencantar el objeto, el siguiente puede conservarlo.
     */
    private static void enforceSingleSuperItem(ServerLevel world, Player player) {
        boolean found = false;

        for (ItemStack stack : player.getInventory().getNonEquipmentItems()) {
            if (stack.isEmpty() || level(world, stack, SUPER) <= 0) {
                continue;
            }
            if (!found) {
                found = true;
            } else {
                dropExtraSuperItem(world, player, stack);
            }
        }

        for (EquipmentSlot slot : List.of(EquipmentSlot.HEAD, EquipmentSlot.CHEST,
                EquipmentSlot.LEGS, EquipmentSlot.FEET)) {
            ItemStack stack = player.getItemBySlot(slot);
            if (stack.isEmpty() || level(world, stack, SUPER) <= 0) {
                continue;
            }
            if (!found) {
                found = true;
            } else {
                dropExtraSuperItem(world, player, stack);
                player.setItemSlot(slot, ItemStack.EMPTY);
            }
        }
    }

    private static void dropExtraSuperItem(ServerLevel world, Player player, ItemStack stack) {
        ItemStack dropped = stack.copy();
        stack.setCount(0);
        world.addFreshEntity(new ItemEntity(
                world, player.getX(), player.getY() + 0.5D, player.getZ(), dropped
        ));
    }

    private static void applySuperIfPresent(ServerLevel world, ItemStack stack) {
        if (!stack.isEmpty() && level(world, stack, SUPER) > 0) {
            applyPositiveCompatibleEnchantments(world, stack);
        }
    }

    private static void applyPositiveCompatibleEnchantments(ServerLevel world, ItemStack stack) {
        var registry = world.registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
        List<? extends Holder<Enchantment>> candidates = registry.listElements().toList();

        EnchantmentHelper.updateEnchantments(stack, mutable -> {
            Set<Holder<Enchantment>> existing = Set.copyOf(mutable.keySet());
            List<Holder<Enchantment>> accepted = new ArrayList<>(existing);

            for (Holder<Enchantment> candidate : candidates) {
                String path = candidate.unwrapKey()
                        .map(key -> key.identifier().getPath())
                        .orElse("");
                if (isNegative(path) || path.equals("super_encantamiento")) {
                    continue;
                }

                Enchantment enchantment = candidate.value();
                if (!enchantment.canEnchant(stack)) {
                    continue;
                }
                if (!EnchantmentHelper.isEnchantmentCompatible(accepted, candidate)) {
                    continue;
                }

                mutable.set(candidate, 255);
                accepted.add(candidate);
            }
        });
    }

    private static boolean isNegative(String path) {
        return path.equals("binding_curse")
                || path.equals("vanishing_curse")
                || path.equals("tronco_travieso")
                || path.equals("error");
    }
}
