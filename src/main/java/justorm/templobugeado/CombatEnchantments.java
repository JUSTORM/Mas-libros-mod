package justorm.templobugeado;

import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;

/**
 * Efectos de combate de los encantamientos defensivos.
 */
public final class CombatEnchantments {
    private static final ResourceKey<Enchantment> CONTRA_ATAQUE = ResourceKey.create(
        Registries.ENCHANTMENT,
        Identifier.fromNamespaceAndPath(TemploBugeado.MOD_ID, "contra_ataque")
    );

    private CombatEnchantments() {}

    public static void register() {
        ServerLivingEntityEvents.AFTER_DAMAGE.register(CombatEnchantments::afterDamage);
    }

    private static void afterDamage(LivingEntity wearer, DamageSource source,
                                    float baseDamage, float damageTaken, boolean blocked) {
        if (!(wearer.level() instanceof ServerLevel level) || wearer.isRemoved()) return;

        Entity attacker = source.getEntity();
        if (!(attacker instanceof LivingEntity livingAttacker)
                || livingAttacker == wearer || livingAttacker.isRemoved()) return;

        // Se comprueba toda la armadura una sola vez: varias piezas no acumulan el 40%.
        boolean hasCounter = false;
        for (EquipmentSlot slot : new EquipmentSlot[] {
                EquipmentSlot.HEAD, EquipmentSlot.CHEST,
                EquipmentSlot.LEGS, EquipmentSlot.FEET
        }) {
            ItemStack armor = wearer.getItemBySlot(slot);
            Holder<Enchantment> enchantment = level.registryAccess()
                    .lookupOrThrow(Registries.ENCHANTMENT)
                    .get(CONTRA_ATAQUE).orElse(null);
            if (enchantment != null
                    && EnchantmentHelper.getItemEnchantmentLevel(enchantment, armor) > 0) {
                hasCounter = true;
                break;
            }
        }

        if (!hasCounter || level.getRandom().nextFloat() >= 0.40F) return;

        // Daño fijo de 10 puntos (5 corazones), independiente de la armadura rival.
        livingAttacker.hurtServer(level, level.damageSources().magic(), 10.0F);
    }
}
