
package com.create_level_crossings_dev.create_realistic_railroad_crossings.blocks.poland.renderer;

import com.create_level_crossings_dev.create_realistic_railroad_crossings.blocks.poland.entity.PolishSignalWithCrossBlockEntity;
import com.create_level_crossings_dev.create_realistic_railroad_crossings.model.render.color.CRRCBlockColors;
import com.footdablit2310.footlib.api.rotation.RotationRenderHelper;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;

public class PolishSignalWithCrossRender
        implements BlockEntityRenderer<PolishSignalWithCrossBlockEntity> {

    private static final long RANDOM_SEED = 42L;

    public PolishSignalWithCrossRender(
            BlockEntityRendererProvider.Context context
    ) {
    }

    @Override
    public void render(
            @NotNull PolishSignalWithCrossBlockEntity blockEntity,
            float partialTick,
            PoseStack poseStack,
            @NotNull MultiBufferSource bufferSource,
            int packedLight,
            int packedOverlay
    ) {
        BlockState state = blockEntity.getBlockState();

        Minecraft minecraft = Minecraft.getInstance();

        BakedModel model = minecraft.getBlockRenderer()
                .getBlockModel(state);

        RenderType renderType = ItemBlockRenderTypes.getRenderType(state, false);

        VertexConsumer consumer = bufferSource.getBuffer(renderType);

        poseStack.pushPose();

        try {
            for (Direction direction : Direction.values()) {
                renderDirection(
                        blockEntity,
                        model,
                        state,
                        direction,
                        consumer,
                        poseStack,
                        packedLight,
                        packedOverlay
                );
            }

            // Render unculled quads.
            renderDirection(
                    blockEntity,
                    model,
                    state,
                    null,
                    consumer,
                    poseStack,
                    packedLight,
                    packedOverlay
            );
        } finally {
            poseStack.popPose();
        }
    }

    private void renderDirection(
            PolishSignalWithCrossBlockEntity blockEntity,
            BakedModel model,
            BlockState state,
            Direction direction,
            VertexConsumer consumer,
            PoseStack poseStack,
            int packedLight,
            int packedOverlay
    ) {
        RandomSource random = RandomSource.create();
        random.setSeed(RANDOM_SEED);

        boolean rotated = RotationRenderHelper.rotateQuads(
                blockEntity,
                model,
                state,
                direction,
                random,
                quad -> renderQuad(
                        quad,
                        consumer,
                        poseStack,
                        packedLight,
                        packedOverlay
                )
        );

        // No configured rotation: render the original quads.
        if (!rotated) {
            random.setSeed(RANDOM_SEED);

            for (BakedQuad quad : model.getQuads(
                    state,
                    direction,
                    random
            )) {
                renderQuad(
                        quad,
                        consumer,
                        poseStack,
                        packedLight,
                        packedOverlay
                );
            }
        }
    }

    private void renderQuad(
            BakedQuad quad,
            VertexConsumer consumer,
            PoseStack poseStack,
            int packedLight,
            int packedOverlay
    ) {
        consumer.putBulkData(
                poseStack.last(),
                quad,
                1.0F,
                1.0F,
                1.0F,
                1.0F,
                packedLight,
                packedOverlay
        );
    }
}
