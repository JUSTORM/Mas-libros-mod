package justorm.templobugeado;

import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class TemploBugeado implements ModInitializer {
    public static final String MOD_ID = "templo_bugeado";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        LOGGER.info("Templo Bugeado se ha iniciado correctamente.");
        MiningEnchantments.register();
        UtilityEnchantments.register();
        SpecialEnchantments.register();
        LOGGER.info("Registradas las siete habilidades de encantamiento de Templo Bugeado.");
    }
}