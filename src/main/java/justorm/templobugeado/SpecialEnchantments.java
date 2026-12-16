package justorm.templobugeado;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;

/**
 * Implementación de Esquivo, Contra Ataque y Super Encantamiento.
 */
public final class SpecialEnchantments {
    private static final ResourceKey<Enchantment> ESQUIVO = key("esquivo");
    private static final ResourceKey<Enchantment> CONTRA_ATAQUE = key("contra_ataque");
    private static final ResourceKey<Enchantment> SUPER = key("super_encantamiento");
    private static final ThreadLocal<Boolean> REFLECTING = ThreadLocal.withInitial(() -> false);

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

    // Contra Ataque: la probabilidad se tira una sola vez aunque haya varias piezas encantadas.
    private static void tryCounterAttack(LivingEntity entity,
                                         net.minecraft.world.damagesource.DamageSource source,
                                         float baseDamageTaken,
                                         float damageTaken,
                                         boolean blocked) {
        if (REFLECTING.get() || !(entity.level() instanceof ServerLevel world)
                || !(entity instanceof Player player)) {
            return;
        }

        boolean equipped = false;
        for (EquipmentSlot slot : new EquipmentSlot[] {
                EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET
        }) {
            if (level(world, player.getItemBySlot(slot), CONTRA_ATAQUE) > 0) {
                equipped = true;
                break;
            }
        }
        if (!equipped || world.getRandom().nextFloat() >= 0.40F) {
            return;
        }

        if (source.getEntity() instanceof LivingEntity attacker && attacker.isAlive()) {
            REFLECTING.set(true);
            try {
                attacker.hurtServer(world, attacker.damageSources().generic(), 10.0F);
            } finally {
                REFLECTING.set(false);
            }
        }
    }

    // Super Encantamiento: aplica encantamientos compatibles a nivel real 255.
    // Se excluyen las maldiciones y los encantamientos negativos del propio mod.
    private static void applySuperEnchantments(net.minecraft.server.MinecraftServer server) {
        for (ServerLevel world : server.getAllLevels()) {
            for (Player player : world.players()) {
                for (ItemStack stack : player.getInventory().items) {
                    if (stack.isEmpty() || level(world, stack, SUPER) <= 0) {
                        continue;
                    }
                    applyPositiveCompatibleEnchantments(world, stack);
                }
            }
        }
    }

    private static void applyPositiveCompatibleEnchantments(ServerLevel world, ItemStack stack) {
        var registry = world.registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
        List<Holder<Enchantment>> candidates = registry.listElements().toList();

        EnchantmentHelper.updateEnchantments(stack, mutable -> {
            Set<Holder<Enchantment>> existing = Set.copyOf(mutable.keySet());
            List<Holder<Enchantment>> accepted = new ArrayList<>(existing);

            for (Holder<Enchantment> candidate : candidates) {
                String path = candidate.unwrapKey()
                        .map(key -> key.location().getPath())
                        .orElse("");
                if (isNegative(path) || candidate.is(Registries.ENCHANTMENT)
                        && path.equals("super_encantamiento")) {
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
                || path.equals("soul_speed") && false
                || path.equals("tronco_travieso")
                || path.equals("error");
    }
}
