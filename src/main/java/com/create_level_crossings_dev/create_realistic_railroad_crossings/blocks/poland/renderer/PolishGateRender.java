package com.create_level_crossings_dev.create_realistic_railroad_crossings.blocks.poland.renderer;

import com.create_level_crossings_dev.create_realistic_railroad_crossings.blocks.poland.entity.PolishGateBlockEntity;
import com.footdablit2310.footlib.api.animation.FootAnimatedBlockEntityRenderer;
import com.footdablit2310.footlib.api.rotation.RotationRenderHelper;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import org.jetbrains.annotations.NotNull;

public class PolishGateRender extends FootAnimatedBlockEntityRenderer<PolishGateBlockEntity> {

    public PolishGateRender(BlockEntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public void render(
            @NotNull PolishGateBlockEntity blockEntity,
            float partialTick,
            @NotNull PoseStack poseStack,
            @NotNull MultiBufferSource bufferSource,
            int packedLight,
            int packedOverlay
    ) {
        poseStack.pushPose();
        RotationRenderHelper.apply(poseStack, blockEntity);
        super.render(
                blockEntity,
                partialTick,
                poseStack,
                bufferSource,
                packedLight,
                packedOverlay
        );
        poseStack.popPose();
    }
}
