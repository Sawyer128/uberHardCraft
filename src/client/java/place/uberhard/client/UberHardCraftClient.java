package place.uberhard.client;

import net.fabricmc.api.ClientModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import place.uberhard.client.render.UberBlockEntityRenderer;

public class UberHardCraftClient implements ClientModInitializer {

	public static final Logger LOGGER = LoggerFactory.getLogger("uberhardcraft-client");

	@Override
	public void onInitializeClient() {
		// This entrypoint is suitable for setting up client-specific logic, such as rendering.
		UberBlockEntityRenderer.init();
	}
}