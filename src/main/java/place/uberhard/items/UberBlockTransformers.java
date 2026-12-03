package place.uberhard.items;

import net.fabricmc.fabric.api.item.v1.BlockTransformerEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.component.BlockTransformer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import place.uberhard.UberHardCraft;

public class UberBlockTransformers {

    public static final ResourceKey<BlockTransformer> KILN = createKey("kiln");

    public static ResourceKey<BlockTransformer> createKey (final String id) {
        return ResourceKey.create(Registries.BLOCK_TRANSFORMER, UberHardCraft.id(id));
    }
    /*
    public static BlockTransformer register (ResourceKey<BlockTransformer> transformerKey) {


        Registry.register(Registries.BLOCK_TRANSFORMER, KILN, BlockTransformer::new)
    }

  */
}
