package justorm.templobugeado;

import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Punto de entrada del mod Templo Bugeado.
 */
public final class TemploBugeado implements ModInitializer {
    public static final String MOD_ID = "templo_bugeado";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        LOGGER.info("Templo Bugeado se ha iniciado correctamente.");
        MiningEnchantments.register();
        UtilityEnchantments.register();
        CombatEnchantments.register();
        LOGGER.info("Habilidades de tala, minería, Tronco Travieso, Volador y Contra Ataque registradas.");
    }
}
