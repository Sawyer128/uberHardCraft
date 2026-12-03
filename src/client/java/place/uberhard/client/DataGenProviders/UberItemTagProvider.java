package place.uberhard.client.DataGenProviders;

import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagsProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.references.ItemIds;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import place.uberhard.UberHardCraft;
import place.uberhard.blocks.CrucibleBlock;
import place.uberhard.data.UberToolParts;
import place.uberhard.reg.UberItemIds;
import place.uberhard.reg.UberItems;

import java.util.concurrent.CompletableFuture;

public class UberItemTagProvider extends FabricTagsProvider.ItemTagsProvider {
    public UberItemTagProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registriesFuture) {
        super(output, registriesFuture);
    }

    // if you plan to use the tags outside the client side move these definitions to main

    public static final TagKey<Item> HANDLES = TagKey.create(Registries.ITEM, UberHardCraft.id("handle_items"));
    public static final TagKey<Item> ATTACHERS = TagKey.create(Registries.ITEM, UberHardCraft.id("attacher_items"));

    //public static final TagKey<Item> TOOL_HEADS = TagKey.create(Registries.ITEM, UberHardCraft.id("tool_heads"));

    @Override
    protected void addTags(HolderLookup.Provider wrapperLookup) {


        builder(HANDLES).addAll(UberToolParts.HANDLE_QUALITIES.keySet());
        builder(ATTACHERS).addAll(UberToolParts.ATTACHER_QUALITIES.keySet());
        builder(UberItems.TONGS).add(UberItemIds.WOODEN_TONGS);

        //builder(TOOL_HEADS).addAll(UberToolParts.TOOL_HEAD_QUALITIES.keySet());
    }
}
