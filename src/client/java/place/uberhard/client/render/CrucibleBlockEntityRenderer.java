package place.uberhard.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;
import place.uberhard.blocks.CrucibleBlock;
import place.uberhard.blocks.CrucibleBlockEntity;
import place.uberhard.client.UberHardCraftClient;

import java.util.List;

public class CrucibleBlockEntityRenderer implements BlockEntityRenderer<CrucibleBlockEntity, CrucibleBlockEntityRenderState> {

    private final ItemModelResolver itemModelResolver;

    public CrucibleBlockEntityRenderer(final BlockEntityRendererProvider.Context context) {
        this.itemModelResolver = context.itemModelResolver();
    }

    @Override
    public CrucibleBlockEntityRenderState createRenderState() {
        return new CrucibleBlockEntityRenderState();
    }

    @Override
    public void extractRenderState(CrucibleBlockEntity blockEntity, CrucibleBlockEntityRenderState state, float tickProgress, Vec3 cameraPos, ModelFeatureRenderer.@Nullable CrumblingOverlay crumblingOverlay) {
        BlockEntityRenderer.super.extractRenderState(blockEntity, state, tickProgress, cameraPos, crumblingOverlay);
        state.setHot(blockEntity.getBlockState().getValue(CrucibleBlock.HOT));
        state.setSlots(blockEntity.slots);
        state.setItem(blockEntity.getTheItem());

        int seed = (int)blockEntity.getBlockPos().asLong();
        ItemStackRenderState itemState = new ItemStackRenderState();
        this.itemModelResolver.updateForTopItem(itemState, (ItemStack)blockEntity.getTheItem(), ItemDisplayContext.FIXED, blockEntity.getLevel(), null, seed);
        state.setItemState(itemState);

    }

    @Override
    public void submit(CrucibleBlockEntityRenderState state, PoseStack matrices, SubmitNodeCollector queue, CameraRenderState cameraState) {

        boolean hot = state.getHot();
        int slots = state.getSlots();
        ItemStack item = state.getItem();
        ItemStackRenderState itemState = state.getItemState();

        if (!item.isEmpty()) {

            float offsetHeight = 0.125F;
            float dh = (0.4375F- offsetHeight)/slots;
            float h = 0.05F;

            if (!hot) {

                for (int slot = 0; slot < item.count(); slot++) {
                    matrices.pushPose();
                    matrices.translate(0.5F, offsetHeight + (h * slot), 0.5F);
                    matrices.scale(0.325F, 0.325F, 0.325F);
                    matrices.rotateDegrees(Axis.XP, 90.0F);
                    itemState.submit(matrices, queue, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
                    matrices.popPose();
                }
            } else {

                List<Integer> color = CrucibleBlockEntityRenderState.LIQUID_ORE_COLORS.get(item.getItem());

                matrices.pushPose();
                matrices.translate(0.5F, offsetHeight + dh*item.count(), 0.5F);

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

                if (offsetHeight + dh*item.count() > 0.1875) {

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
