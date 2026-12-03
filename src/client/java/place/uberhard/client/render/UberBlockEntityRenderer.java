package place.uberhard.client.render;

import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import place.uberhard.reg.UberBlockEntities;

public class UberBlockEntityRenderer {

    public static void init() {
        BlockEntityRenderers.register(UberBlockEntities.CRUCIBLE_BLOCK_ENTITY, CrucibleBlockEntityRenderer::new);
        BlockEntityRenderers.register(UberBlockEntities.cCRUCIBLE_BLOCK_ENTITY, cCrucibleBlockEntityRenderer::new);
    }
}
