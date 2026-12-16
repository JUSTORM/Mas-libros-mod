package justorm.templobugeado;

import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Punto de entrada del mod Templo Bugeado.
 *
 * Esta clase confirma que Fabric carga el mod. Las mecánicas de los siete
 * encantamientos se implementarán en módulos separados para poder probarlas
 * sin mezclar sus sistemas.
 */
public final class TemploBugeado implements ModInitializer {
    public static final String MOD_ID = "templo_bugeado";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        LOGGER.info("Templo Bugeado se ha iniciado correctamente.");
        MiningEnchantments.register();
        UtilityEnchantments.register();
        LOGGER.info("Habilidades de tala, minería, Tronco Travieso y Volador registradas.");
    }
}
