package place.uberhard;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.item.v1.ItemComponentTooltipProviderRegistry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import place.uberhard.component.ComponentWithTooltip;
import place.uberhard.reg.*;

public class UberHardCraft implements ModInitializer {
	public static final String MOD_ID = "uberhardcraft";

	/*

        /\ \__                         /\  _`\ /\  __`\
        \ \ ,_\   ___                  \ \ \/\ \ \ \/\ \
         \ \ \/  / __`\     _______     \ \ \ \ \ \ \ \ \
          \ \ \_/\ \L\ \   /\______\     \ \ \_\ \ \ \_\ \
           \ \__\ \____/   \/______/      \ \____/\ \_____\
            \/__/\/___/                    \/___/  \/_____/


        KilnCampfireBlockEntity.java needs logic for smelting the stuff in the crucible
        when inner crucible FINISHED smelting, make it sounds like LAVA!!!!!!!!!!!!!!!!!
        also the hot crucible should sound like LAVA!!!!!!!!!!!! as well.

        Gonna have to calculate the time to melt the metal in the crucible and send it to the others........

        ex.

        TypedEntityData<?> data = getComponents().get(DataComponents.BLOCK_ENTITY_DATA);
        CompoundTag tag = data.copyTag();
        ListTag items = tag.getList("Items", Tag.TAG_COMPOUND);

	 */



	// This logger is used to write text to the console and the log file.
	// It is considered best practice to use your mod id as the logger's name.
	// That way, it's clear which mod wrote info, warnings, and errors.
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		// This code runs as soon as Minecraft is in a mod-load-ready state.
		// However, some things (like resources) may still be uninitialized.
		// Proceed with mild caution.


		//[13:40:37] [Server thread/WARN] (TranslationConventionLogWarnings)
		//	Dev warning - Untranslated Item Tags detected. Please translate your item tags so other mods such as recipe viewers can properly display your tag's name.
		//	The format desired is tag.item.<namespace>.<path> for the translation key with slashes in path turned into periods.
		//	To disable this message, set this system property in your runs: `-Dfabric-tag-conventions-v2.missingTagTranslationWarning=SILENCED`.
		//	To see individual untranslated item tags found, set the system property to `-Dfabric-tag-conventions-v2.missingTagTranslationWarning=VERBOSE`.
		//	Default is `SHORT`.

		UberItemIds.init();
		UberItems.init();

		UberBlockItemIds.init();
		UberBlocks.init();
		UberBlockEntities.init();

		UberComponents.init();
		UberRecipes.init();

		//LOGGER.info("Hello Fabric world!");
	}

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}
}
