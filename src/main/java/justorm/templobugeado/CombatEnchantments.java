package justorm.templobugeado;

import java.util.ArrayList;
import java.util.List;

import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.ItemEnchantments;

/** Mecánicas de Esquivo, Contra Ataque y Super Encantamiento. */
public final class CombatEnchantments {
    private static final ResourceKey<Enchantment> ESQUIVO = key("esquivo");
    private static final ResourceKey<Enchantment> CONTRA_ATAQUE = key("contra_ataque");
    private static final ResourceKey<Enchantment> SUPER = key("super_encantamiento");
    private static final ResourceKey<Enchantment> TRONCO_TRAVIESO = key("tronco_travieso");

    private CombatEnchantments() {}

    public static void register() {
        ServerLivingEntityEvents.ALLOW_DAMAGE.register(CombatEnchantments::tryDodge);
        ServerLivingEntityEvents.AFTER_DAMAGE.register(CombatEnchantments::tryCounterAttack);
        ServerTickEvents.END_SERVER_TICK.register(CombatEnchantments::applySuperEnchantments);
    }

    private static ResourceKey<Enchantment> key(String path) {
        return ResourceKey.create(Registries.ENCHANTMENT,
                Identifier.fromNamespaceAndPath(TemploBugeado.MOD_ID, path));
    }

    private static int level(ServerLevel world, ItemStack stack, ResourceKey<Enchantment> key) {
        Holder<Enchantment> enchantment = world.registryAccess()
                .lookupOrThrow(Registries.ENCHANTMENT).get(key).orElse(null);
        return enchantment == null ? 0
                : EnchantmentHelper.getItemEnchantmentLevel(enchantment, stack);
    }

    // Esquivo: 75% de probabilidad de anular el daño si está en las piernas.
    private static boolean tryDodge(LivingEntity entity,
                                    net.minecraft.world.damagesource.DamageSource source,
                                    float amount) {
        if (!(entity instanceof Player player)
                || !(player.level() instanceof ServerLevel world)
                || player.isCreative() || player.isSpectator()) {
            return true;
        }

        ItemStack leggings = player.getItemBySlot(EquipmentSlot.LEGS);
        return level(world, leggings, ESQUIVO) <= 0
                || world.getRandom().nextFloat() >= 0.75F;
    }

    // Contra Ataque: 40% una sola vez, aunque esté en varias piezas de armadura.
    private static void tryCounterAttack(LivingEntity entity,
                                         net.minecraft.world.damagesource.DamageSource source,
                                         float baseDamageTaken, float damageTaken,
                                         boolean blocked) {
        if (!(entity instanceof Player player)
                || !(player.level() instanceof ServerLevel world)
                || player.isCreative() || player.isSpectator()) {
            return;
        }

        boolean hasCounter = false;
        for (EquipmentSlot slot : List.of(EquipmentSlot.HEAD, EquipmentSlot.CHEST,
                EquipmentSlot.LEGS, EquipmentSlot.FEET)) {
            if (level(world, player.getItemBySlot(slot), CONTRA_ATAQUE) > 0) {
                hasCounter = true;
                break;
            }
        }

        if (!hasCounter || world.getRandom().nextFloat() >= 0.40F) {
            return;
        }

        if (source.getEntity() instanceof LivingEntity attacker
                && attacker != player && attacker.isAlive()) {
            attacker.hurtServer(world, world.damageSources().playerAttack(player), 10.0F);
        }
    }

    // Super Encantamiento añade al objeto los encantamientos positivos compatibles a nivel 255.
    private static void applySuperEnchantments(MinecraftServer server) {
        for (ServerLevel world : server.getAllLevels()) {
            var enchantments = world.registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
            Holder<Enchantment> superHolder = enchantments.get(SUPER).orElse(null);
            if (superHolder == null) {
                continue;
            }

            for (Player player : world.players()) {
                for (int slot = 0; slot < player.getInventory().getContainerSize(); slot++) {
                    ItemStack stack = player.getInventory().getItem(slot);
                    if (stack.isEmpty()
                            || EnchantmentHelper.getItemEnchantmentLevel(superHolder, stack) <= 0) {
                        continue;
                    }

                    ItemEnchantments current = EnchantmentHelper.getEnchantmentsForCrafting(stack);
                    List<Holder<Enchantment>> additions = new ArrayList<>();
                    for (Holder<Enchantment> candidate : enchantments.listElements().toList()) {
                        if (candidate.equals(superHolder)
                                || candidate.is(EnchantmentTags.CURSE)
                                || candidate.is(TRONCO_TRAVIESO)
                                || !candidate.value().canEnchant(stack)) {
                            continue;
                        }

                        boolean compatible = true;
                        for (Holder<Enchantment> existing : current.keySet()) {
                            if (!Enchantment.areCompatible(candidate, existing)) {
                                compatible = false;
                                break;
                            }
                        }
                        if (compatible) {
                            additions.add(candidate);
                        }
                    }

                    if (!additions.isEmpty()) {
                        EnchantmentHelper.updateEnchantments(stack, mutable -> {
                            for (Holder<Enchantment> enchantment : additions) {
                                mutable.set(enchantment, 255);
                            }
                        });
                    }
                }
            }
        }
    }
}
