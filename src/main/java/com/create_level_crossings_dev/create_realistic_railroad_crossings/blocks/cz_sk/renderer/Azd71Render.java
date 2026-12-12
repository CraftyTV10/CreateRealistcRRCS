package com.create_level_crossings_dev.create_realistic_railroad_crossings.blocks.cz_sk.renderer;

import com.create_level_crossings_dev.create_realistic_railroad_crossings.blocks.cz_sk.entity.Azd71BlockEntity;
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

public class Azd71Render implements BlockEntityRenderer<Azd71BlockEntity> {

    private static final long RANDOM_SEED = 42L;

    public Azd71Render(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(
            @NotNull Azd71BlockEntity blockEntity,
            float partialTick,
            @NotNull PoseStack poseStack,
            @NotNull MultiBufferSource bufferSource,
            int packedLight,
            int packedOverlay
    ) {
        BlockState state = blockEntity.getBlockState();
        BakedModel model = Minecraft.getInstance().getBlockRenderer().getBlockModel(state);
        RenderType renderType = ItemBlockRenderTypes.getRenderType(state, false);
        VertexConsumer consumer = bufferSource.getBuffer(renderType);
        ModelData modelData = blockEntity.getModelData();

        poseStack.pushPose();
        try {
            for (Direction direction : Direction.values()) {
                renderDirection(
                        blockEntity, model, state, direction, modelData,
                        renderType, consumer, poseStack, packedLight, packedOverlay
                );
            }

            renderDirection(
                    blockEntity, model, state, null, modelData,
                    renderType, consumer, poseStack, packedLight, packedOverlay
            );
        } finally {
            poseStack.popPose();
        }
    }

    private void renderDirection(
            Azd71BlockEntity blockEntity,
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

        boolean rotated = RotationRenderHelper.rotateQuads(
                blockEntity,
                model,
                state,
                direction,
                random,
                modelData,
                renderType,
                quad -> renderQuad(quad, consumer, poseStack, packedLight, packedOverlay)
        );

        if (!rotated) {
            random.setSeed(RANDOM_SEED);
            for (BakedQuad quad : model.getQuads(state, direction, random, modelData, renderType)) {
                renderQuad(quad, consumer, poseStack, packedLight, packedOverlay);
            }
        }
    }

    private static void renderQuad(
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
