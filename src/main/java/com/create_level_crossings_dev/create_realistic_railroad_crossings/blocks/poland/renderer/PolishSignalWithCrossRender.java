
package com.create_level_crossings_dev.create_realistic_railroad_crossings.blocks.poland.renderer;

import com.create_level_crossings_dev.create_realistic_railroad_crossings.blocks.poland.entity.PolishSignalWithCrossBlockEntity;
import com.create_level_crossings_dev.create_realistic_railroad_crossings.blocks.state_properties.CRRCBlockStateProperties;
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
import net.neoforged.neoforge.client.model.data.ModelData;
import org.jetbrains.annotations.NotNull;

public class PolishSignalWithCrossRender
        implements BlockEntityRenderer<PolishSignalWithCrossBlockEntity> {

    private static final long RANDOM_SEED = 42L;
    private static final int WHITE = 0xFFFFFFFF;

    public PolishSignalWithCrossRender(BlockEntityRendererProvider.Context context) {
    }

    private static int getTintColor(BlockState state, int tintIndex) {
        if (tintIndex < 0 || tintIndex >= 2
                || !state.hasProperty(CRRCBlockStateProperties.DUAL_LIGHT_STATUS)) {
            return WHITE;
        }

        int[] colors = PolishSignalWithCrossBlockEntity.LIGHT_TINTS.get(
                state.getValue(CRRCBlockStateProperties.DUAL_LIGHT_STATUS)
        );

        return colors == null ? WHITE : colors[tintIndex];
    }

    @Override
    public void render(
            @NotNull PolishSignalWithCrossBlockEntity blockEntity,
            float partialTick,
            @NotNull PoseStack poseStack,
            @NotNull MultiBufferSource bufferSource,
            int packedLight,
            int packedOverlay
    ) {
        BlockState state = blockEntity.getBlockState();

        BakedModel model = Minecraft.getInstance()
                .getBlockRenderer()
                .getBlockModel(state);

        RenderType renderType = ItemBlockRenderTypes.getRenderType(state, false);
        VertexConsumer consumer = bufferSource.getBuffer(renderType);
        ModelData modelData = blockEntity.getModelData();

        poseStack.pushPose();

        try {
            for (Direction direction : Direction.values()) {
                renderDirection(
                        blockEntity, model, state, direction,
                        modelData, renderType, consumer,
                        poseStack, packedLight, packedOverlay
                );
            }

            renderDirection(
                    blockEntity, model, state, null,
                    modelData, renderType, consumer,
                    poseStack, packedLight, packedOverlay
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
            ModelData modelData,
            RenderType renderType,
            VertexConsumer consumer,
            PoseStack poseStack,
            int packedLight,
            int packedOverlay
    ) {
        RandomSource random = RandomSource.create();
        random.setSeed(RANDOM_SEED);

        int[] rotatedQuadCount = {0};

        boolean rotated = RotationRenderHelper.rotateQuads(
                blockEntity,
                model,
                state,
                direction,
                random,
                modelData,
                renderType,
                quad -> {
                    rotatedQuadCount[0]++;
                    renderQuad(
                            state, quad, consumer, poseStack,
                            packedLight, packedOverlay
                    );
                }
        );

        if (!rotated) {
            random.setSeed(RANDOM_SEED);

            int count = 0;

            for (BakedQuad quad : model.getQuads(
                    state, direction, random, modelData, renderType
            )) {
                count++;

                renderQuad(
                        state, quad, consumer, poseStack,
                        packedLight, packedOverlay
                );
            }
        }
    }

    private void renderQuad(
            BlockState state,
            @NotNull BakedQuad quad,
            @NotNull VertexConsumer consumer,
            @NotNull PoseStack poseStack,
            int packedLight,
            int packedOverlay
    ) {
        int tint = getTintColor(state, quad.getTintIndex());

        float red = ((tint >> 16) & 0xFF) / 255.0F;
        float green = ((tint >> 8) & 0xFF) / 255.0F;
        float blue = (tint & 0xFF) / 255.0F;
        float alpha = ((tint >> 24) & 0xFF) / 255.0F;

        consumer.putBulkData(
                poseStack.last(),
                quad,
                red,
                green,
                blue,
                alpha,
                packedLight,
                packedOverlay
        );
    }
}
