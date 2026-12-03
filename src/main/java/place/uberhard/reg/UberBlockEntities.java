package place.uberhard.reg;

import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import place.uberhard.UberHardCraft;
import place.uberhard.blocks.CrucibleBlockEntity;
import place.uberhard.blocks.KilnCampfireBlockEntity;
import place.uberhard.blocks.cCrucibleBlockEntity;

public class UberBlockEntities {

    public static final BlockEntityType<KilnCampfireBlockEntity> KILN_CAMPFIRE_BLOCK_ENTITY =
            register("kiln_campfire", KilnCampfireBlockEntity::new, UberBlocks.KILN_CAMPFIRE);

    public static final BlockEntityType<CrucibleBlockEntity> CRUCIBLE_BLOCK_ENTITY =
           register("crucible", CrucibleBlockEntity::new, UberBlocks.CERAMIC_CRUCIBLE);

    public static BlockEntityType<cCrucibleBlockEntity> cCRUCIBLE_BLOCK_ENTITY =
            register("kcrucible", cCrucibleBlockEntity::new, UberBlocks.ADOBE_CRUCIBLE);;


    private static <T extends BlockEntity> BlockEntityType<T> register(
            String name,
            FabricBlockEntityTypeBuilder.Factory<? extends T> entityFactory,
            Block... blocks
    ) {
        Identifier id = UberHardCraft.id(name);
        return Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, id, FabricBlockEntityTypeBuilder.<T>create(entityFactory, blocks).build());
    }

    public static void init() {}
}
