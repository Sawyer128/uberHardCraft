package place.uberhard.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.NonNullList;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;
import place.uberhard.blocks.CrucibleBlock;
import place.uberhard.blocks.CrucibleBlockEntity;
import place.uberhard.blocks.cCrucibleBlock;
import place.uberhard.blocks.cCrucibleBlockEntity;
import place.uberhard.client.UberHardCraftClient;
import place.uberhard.data.CrucibleMappings;

import java.util.List;

public class cCrucibleBlockEntityRenderer implements BlockEntityRenderer<cCrucibleBlockEntity, cCrucibleBlockEntityRenderState> {

    private final ItemModelResolver itemModelResolver;

    public cCrucibleBlockEntityRenderer(final BlockEntityRendererProvider.Context context) {
        this.itemModelResolver = context.itemModelResolver();
    }

    @Override
    public cCrucibleBlockEntityRenderState createRenderState() {
        return new cCrucibleBlockEntityRenderState();
    }

    @Override
    public void extractRenderState(cCrucibleBlockEntity blockEntity, cCrucibleBlockEntityRenderState state, float tickProgress, Vec3 cameraPos, ModelFeatureRenderer.@Nullable CrumblingOverlay crumblingOverlay) {
        BlockEntityRenderer.super.extractRenderState(blockEntity, state, tickProgress, cameraPos, crumblingOverlay);
        state.setHot(blockEntity.getBlockState().getValue(cCrucibleBlock.HOT));
        state.setSeed((int)blockEntity.getBlockPos().asLong());
        state.setItems(blockEntity.getItems());

        state.moltenScore = blockEntity.moltenScore;
        state.level = blockEntity.getLevel();
        state.metalType = blockEntity.metalType;

        /*
        ItemStackRenderState itemState = new ItemStackRenderState();
        this.itemModelResolver.updateForTopItem(itemState, (ItemStack)blockEntity.getTheItem(), ItemDisplayContext.FIXED, blockEntity.getLevel(), null, seed);
        state.setItemState(itemState);
         */


    }

    @Override
    public void submit(cCrucibleBlockEntityRenderState state, PoseStack matrices, SubmitNodeCollector queue, CameraRenderState cameraState) {

        NonNullList<ItemStack> items = state.getItems();

        if (!items.isEmpty()) {

            float offsetHeight = 0.125F;
            float heightPerScore = 0.015625F; // 0.03125F;
            float moltenHeight = Math.min(0.0625F+(heightPerScore*state.moltenScore)+0.001F, 0.42F);
            float h = 0.05F;

            CrucibleMappings.MetalType metalType = state.metalType;

            if (!state.getHot()) {

                for (int slot = 0; slot < items.size(); slot++) {
                    matrices.pushPose();
                    matrices.translate(0.5F, offsetHeight + (h * slot), 0.5F);
                    matrices.scale(0.325F, 0.325F, 0.325F);
                    matrices.rotateDegrees(Axis.XP, 90.0F);
                    matrices.rotate(Axis.ZP, (slot * 137.508F) % 360.0F);
                    ItemStackRenderState itemState = new ItemStackRenderState();
                    this.itemModelResolver.updateForTopItem(itemState, items.get(slot), ItemDisplayContext.FIXED, state.level, null, state.getSeed());
                    itemState.submit(matrices, queue, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
                    matrices.popPose();
                }

            } else if (metalType != null) {

                // UberHardCraftClient.LOGGER.info("hear ye hear ye " + state.moltenScore + " " + moltenHeight);

                List<Integer> color = cCrucibleBlockEntityRenderState.LIQUID_ORE_COLORS.get(metalType);

                matrices.pushPose();
                matrices.translate(0.5F, moltenHeight, 0.5F);
                matrices.scale(0.25F, 1.0F, 0.25F);

                queue.submitCustomGeometry(
                        matrices,
                        RenderTypes.debugQuads(),
                        (pose, buffer) -> {
                            buffer.addVertex(pose, -0.5F, 0.0F, -0.5F).setColor(color.get(0), color.get(1), color.get(2), color.get(3));
                            buffer.addVertex(pose, -0.5F, 0.0F,  0.5F).setColor(color.get(0), color.get(1), color.get(2), color.get(3));
                            buffer.addVertex(pose,  0.5F, 0.0F,  0.5F).setColor(color.get(0), color.get(1), color.get(2), color.get(3));
                            buffer.addVertex(pose,  0.5F, 0.0F, -0.5F).setColor(color.get(0), color.get(1), color.get(2), color.get(3));
                        }
                );

                if (moltenHeight > 0.1875) {

                    // written by chat gpt

                    queue.submitCustomGeometry(
                            matrices,
                            RenderTypes.debugQuads(),
                            (pose, buffer) -> {
                                // North
                                buffer.addVertex(pose, -0.5F, 0.0F, -0.75F).setColor(color.get(0), color.get(1), color.get(2), color.get(3));
                                buffer.addVertex(pose, -0.5F, 0.0F, -0.5F).setColor(color.get(0), color.get(1), color.get(2), color.get(3));
                                buffer.addVertex(pose,  0.5F, 0.0F, -0.5F).setColor(color.get(0), color.get(1), color.get(2), color.get(3));
                                buffer.addVertex(pose,  0.5F, 0.0F, -0.75F).setColor(color.get(0), color.get(1), color.get(2), color.get(3));

                                // South
                                buffer.addVertex(pose, -0.5F, 0.0F, 0.5F).setColor(color.get(0), color.get(1), color.get(2), color.get(3));
                                buffer.addVertex(pose, -0.5F, 0.0F, 0.75F).setColor(color.get(0), color.get(1), color.get(2), color.get(3));
                                buffer.addVertex(pose,  0.5F, 0.0F, 0.75F).setColor(color.get(0), color.get(1), color.get(2), color.get(3));
                                buffer.addVertex(pose,  0.5F, 0.0F, 0.5F).setColor(color.get(0), color.get(1), color.get(2), color.get(3));

                                // West
                                buffer.addVertex(pose, -0.75F, 0.0F, -0.5F).setColor(color.get(0), color.get(1), color.get(2), color.get(3));
                                buffer.addVertex(pose, -0.75F, 0.0F,  0.5F).setColor(color.get(0), color.get(1), color.get(2), color.get(3));
                                buffer.addVertex(pose, -0.5F, 0.0F,  0.5F).setColor(color.get(0), color.get(1), color.get(2), color.get(3));
                                buffer.addVertex(pose, -0.5F, 0.0F, -0.5F).setColor(color.get(0), color.get(1), color.get(2), color.get(3));

                                // East
                                buffer.addVertex(pose, 0.5F, 0.0F, -0.5F).setColor(color.get(0), color.get(1), color.get(2), color.get(3));
                                buffer.addVertex(pose, 0.5F, 0.0F,  0.5F).setColor(color.get(0), color.get(1), color.get(2), color.get(3));
                                buffer.addVertex(pose, 0.75F, 0.0F,  0.5F).setColor(color.get(0), color.get(1), color.get(2), color.get(3));
                                buffer.addVertex(pose, 0.75F, 0.0F, -0.5F).setColor(color.get(0), color.get(1), color.get(2), color.get(3));
                            }
                    );
                }

                matrices.popPose();

            }

        }

    }



}
