package place.uberhard.reg;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.references.BlockItemId;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RailBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.MapColor;
import place.uberhard.blocks.CrucibleBlock;
import place.uberhard.blocks.KilnCampfireBlock;
import place.uberhard.blocks.cCrucibleBlock;
import place.uberhard.data.CrucibleType;

import java.util.function.Function;

public class UberBlocks {

    public static Block register(BlockItemId id, Function<BlockBehaviour.Properties, Block> blockFactory, BlockBehaviour.Properties properties) {

        Block block = register(id.block(), blockFactory, properties);

        BlockItem blockItem = new BlockItem(block, new Item.Properties().useBlockDescriptionPrefix().setId(id.item()));
        Registry.register(BuiltInRegistries.ITEM, id.item(), blockItem);

        return block;

    }

    public static Block register(ResourceKey<Block> id, Function<BlockBehaviour.Properties, Block> blockFactory, BlockBehaviour.Properties properties) {
        Block block = blockFactory.apply(properties.setId(id));

        return Registry.register(BuiltInRegistries.BLOCK, id, block);
    }

    public static final Block ADOBE = register(
            UberBlockItemIds.ADOBE,
            Block::new,
            BlockBehaviour.Properties.of()
                    .instrument(NoteBlockInstrument.FLUTE)
                    .strength(0.6F)
                    .sound(SoundType.MUD_BRICKS)
                    .mapColor(MapColor.COLOR_ORANGE)
    );

    public static final Block KILN_CAMPFIRE = register(
            UberBlockItemIds.KILN_CAMPFIRE,
            KilnCampfireBlock::new,
            BlockBehaviour.Properties.of()
                    .mapColor(MapColor.PODZOL)
                    .instrument(NoteBlockInstrument.BASS)
                    .sound(SoundType.WOOD)
                    .strength(2.0F)
                    .lightLevel(blockState -> blockState.getValue(KilnCampfireBlock.LIT) ? 15 : 0)
                    .noOcclusion()
    );

    public static final Block CERAMIC_CRUCIBLE = register(
            UberBlockItemIds.CERAMIC_CRUCIBLE,
            p -> new CrucibleBlock(1.0F, 7, CrucibleType.CERAMIC, p),
            BlockBehaviour.Properties.of()
                    .mapColor(MapColor.TERRACOTTA_ORANGE)
    );

    public static final Block ADOBE_CRUCIBLE = register(
            UberBlockItemIds.ADOBE_CRUCIBLE,
            p -> new cCrucibleBlock(0.5F, 5, CrucibleType.ADOBE, p),
            BlockBehaviour.Properties.of()
                    .mapColor(MapColor.TERRACOTTA_YELLOW)
    );


    public static void init() {}


}
