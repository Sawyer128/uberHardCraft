package place.uberhard.client.DataGenProviders;

import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricDynamicRegistryProvider;
import net.fabricmc.fabric.api.item.v1.BlockTransformerHelper;
import net.fabricmc.fabric.impl.item.BlockTransformerHelperImpl;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.BlockTransformer;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.registries.SingleRegistryBootstrap;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.component.BlockTransformers;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.blockpredicates.BlockPredicate;
import place.uberhard.items.UberBlockTransformers;

import java.util.List;
import java.util.concurrent.CompletableFuture;

public class UberBlockTransformerProvider extends FabricDynamicRegistryProvider {
    public UberBlockTransformerProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registriesFuture) {
        super(output, registriesFuture);
    }

    @Override
    protected void configure(HolderLookup.Provider registries, Entries entries) {
        entries.addAll(registries.lookupOrThrow(Registries.BLOCK_TRANSFORMER));
    }

    @Override
    public String getName() {
        return "Block Transformers";
    }

    public static void bootstrap(BootstrapContext<BlockTransformer> context) {

        // Block transformer here was originally gonna be used by the kiln to turn the fire into a kiln fire but i just used a mixin instead.

        /*

        context.register(
                UberBlockTransformers.KILN,
                new BlockTransformer(
                        List.of(
                                BlockTransformer.BlockTransformData.builder(
                                                BlockPredicate.allOf(BlockPredicate.matchesTag(BlockTags.TURNS_INTO_DIRT_PATH), BlockPredicate.matchesTag(Direction.UP, BlockTags.AIR)),
                                                Blocks.DIRT_PATH
                                        )
                                        .sound(SoundEvents.SHOVEL_FLATTEN)
                                        .disallowedFaces(List.of(Direction.DOWN))
                                        .build()
                        )
                )
        );


         */
    }

    public static void register(BootstrapContext<BlockTransformer> context, ResourceKey<BlockTransformer> key, BlockTransformer.BlockTransformData... transforms) {
        context.register(key, new BlockTransformer(List.of(transforms)));
    }
}