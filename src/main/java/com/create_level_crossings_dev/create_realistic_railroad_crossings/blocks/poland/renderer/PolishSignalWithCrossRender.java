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

public class PolishSignalWithCrossRender implements BlockEntityRenderer<PolishSignalWithCrossBlockEntity> {

    private static final long QUAD_RANDOM_SEED = 42L;

    public PolishSignalWithCrossRender(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(
            PolishSignalWithCrossBlockEntity blockEntity,
            float partialTick,
            PoseStack poseStack,
            MultiBufferSource bufferSource,
            int packedLight,
            int packedOverlay
    ) {
        BlockState state = blockEntity.getBlockState();
        BakedModel model = Minecraft.getInstance()
                .getBlockRenderer()
                .getBlockModel(state);

        RenderType renderType = ItemBlockRenderTypes.getRenderType(state, false);
        VertexConsumer consumer = bufferSource.getBuffer(renderType);
        RandomSource random = RandomSource.create();

        poseStack.pushPose();
        boolean rotated = RotationRenderHelper.apply(poseStack, blockEntity);

        for (Direction direction : Direction.values()) {
            renderQuadsForFace(
                    blockEntity, model, state, direction, random,
                    consumer, poseStack, packedLight, packedOverlay, rotated
            );
        }

        renderQuadsForFace(
                blockEntity, model, state, null, random,
                consumer, poseStack, packedLight, packedOverlay, rotated
        );

        poseStack.popPose();
    }

    private static void renderQuadsForFace(
            PolishSignalWithCrossBlockEntity blockEntity,
            BakedModel model,
            BlockState state,
            Direction direction,
            RandomSource random,
            VertexConsumer consumer,
            PoseStack poseStack,
            int packedLight,
            int packedOverlay,
            boolean poseRotated
    ) {
        random.setSeed(QUAD_RANDOM_SEED);

        boolean quadsRotated = RotationRenderHelper.rotateQuads(
                blockEntity,
                model,
                state,
                direction,
                random,
                quad -> renderTintedQuad(
                        blockEntity, state, quad, consumer,
                        poseStack, packedLight, packedOverlay
                )
        );

        if (quadsRotated) {
            return;
        }

        // If FootLib has no active rotation for this block, render the
        // original quads through the same content-mod tint path.
        random.setSeed(QUAD_RANDOM_SEED);
        for (BakedQuad quad : model.getQuads(state, direction, random)) {
            renderTintedQuad(
                    blockEntity, state, quad, consumer,
                    poseStack, packedLight, packedOverlay
            );
        }
    }

    private static void renderTintedQuad(
            PolishSignalWithCrossBlockEntity blockEntity,
            BlockState state,
            BakedQuad quad,
            VertexConsumer consumer,
            PoseStack poseStack,
            int packedLight,
            int packedOverlay
    ) {
        int tint = CRRCBlockColors.getDualLightColor(
                state,
                blockEntity.getLevel(),
                blockEntity.getBlockPos(),
                quad.getTintIndex()
        );

        float red = ((tint >> 16) & 0xFF) / 255.0F;
        float green = ((tint >> 8) & 0xFF) / 255.0F;
        float blue = (tint & 0xFF) / 255.0F;

        // putBulkData multiplies the supplied tint with the quad's
        // original per-vertex colours, preserving model shading.
        consumer.putBulkData(
                poseStack.last(),
                quad,
                red,
                green,
                blue,
                packedLight,
                packedOverlay
        );
    }
}
