package place.uberhard.client.DataGenProviders;

import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricLanguageProvider;
import net.minecraft.core.HolderLookup;
import place.uberhard.UberHardCraft;
import place.uberhard.reg.UberBlockItemIds;
import place.uberhard.reg.UberItemIds;

import java.util.concurrent.CompletableFuture;

public class UberEnglishLangProvider extends FabricLanguageProvider {

    public UberEnglishLangProvider(FabricPackOutput dataOutput, CompletableFuture<HolderLookup.Provider> registryLookup) {
        super(dataOutput, "en_us", registryLookup);
    }

    @Override
    public void generateTranslations(HolderLookup.Provider holderLookup, TranslationBuilder translationBuilder) {

        String item = "item." + UberHardCraft.MOD_ID + ".";
        String block = "block." + UberHardCraft.MOD_ID + ".";

        translationBuilder.add(block + UberBlockItemIds.ADOBE.item().identifier().getPath(), "Adobe");
        translationBuilder.add(block + UberBlockItemIds.KILN_CAMPFIRE.item().identifier().getPath(), "Kiln Campfire");
        translationBuilder.add(block + UberBlockItemIds.ADOBE_CRUCIBLE.item().identifier().getPath(), "Adobe Crucible");
        translationBuilder.add(block + UberBlockItemIds.CERAMIC_CRUCIBLE.item().identifier().getPath(), "Ceramic Crucible");

        translationBuilder.add(item + UberItemIds.CLAY_CRUCIBLE.identifier().getPath(), "Clay Crucible");
        translationBuilder.add(item + UberItemIds.ADOBE_BALL.identifier().getPath(), "Adobe Lump");
        translationBuilder.add(item + UberItemIds.ADOBE_KILN.identifier().getPath(), "Adobe Kiln");

        translationBuilder.add(item + UberItemIds.COPPER_ROD.identifier().getPath(), "Copper Rod");
        translationBuilder.add(item + UberItemIds.COPPER_HANDLE.identifier().getPath(), "Copper Handle");
        translationBuilder.add(item + UberItemIds.GOLD_ROD.identifier().getPath(), "Gold Rod");
        translationBuilder.add(item + UberItemIds.GOLD_HANDLE.identifier().getPath(), "Gold Handle");
        translationBuilder.add(item + UberItemIds.IRON_ROD.identifier().getPath(), "Iron Rod");
        translationBuilder.add(item + UberItemIds.IRON_HANDLE.identifier().getPath(), "Iron Handle");

        translationBuilder.add(item + UberItemIds.FLINT_PICKHEAD.identifier().getPath(), "Flint Pickaxe Head");
        translationBuilder.add(item + UberItemIds.BARK_FIBER.identifier().getPath(), "Bark Fiber");
        translationBuilder.add(item + UberItemIds.FLINT_PICKAXE.identifier().getPath(), "Flint Pickaxe");
        translationBuilder.add(item + UberItemIds.WOODEN_TONGS.identifier().getPath(), "Wooden Tongs");

        translationBuilder.add(item + "toolinfo", "Quality: %1$s");

        translationBuilder.add("creativeTab.uberhardcraft", "uberHardCraft");
    }
}
