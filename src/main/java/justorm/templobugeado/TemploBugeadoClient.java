package justorm.templobugeado;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.minecraft.network.chat.Component;

/**
 * Ajusta la visualización del nivel 255 otorgado por Super Encantamiento.
 * En números romanos, mil se representa como M.
 */
public final class TemploBugeadoClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ItemTooltipCallback.EVENT.register((stack, context, type, lines) -> {
            boolean hasSuperEnchant = lines.stream()
                    .anyMatch(line -> line.getString().contains("Super Encantamiento"));
            if (!hasSuperEnchant) {
                return;
            }

            for (int i = 0; i < lines.size(); i++) {
                Component line = lines.get(i);
                String original = line.getString();
                if (original.contains("255")) {
                    lines.set(i, Component.literal(original.replace("255", "M"))
                            .withStyle(line.getStyle()));
                }
            }
        });
    }
}
