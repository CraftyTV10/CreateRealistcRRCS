package com.create_level_crossings_dev.create_realistic_railroad_crossings.blocks.cz_sk.renderer;

import com.create_level_crossings_dev.create_realistic_railroad_crossings.blocks.cz_sk.entity.CzSkBarrierBlockEntity;
import com.footdablit2310.footlib.api.animation.FootAnimatedBlockEntityRenderer;
import com.footdablit2310.footlib.api.rotation.RotationRenderHelper;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import org.jetbrains.annotations.NotNull;

public class CzSkBarrierRender extends FootAnimatedBlockEntityRenderer<CzSkBarrierBlockEntity> {

    public CzSkBarrierRender(BlockEntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public void render(
            @NotNull CzSkBarrierBlockEntity blockEntity,
            float partialTick,
            @NotNull PoseStack poseStack,
            @NotNull MultiBufferSource bufferSource,
            int packedLight,
            int packedOverlay
    ) {
        poseStack.pushPose();
        try {
            RotationRenderHelper.apply(poseStack, blockEntity);
            super.render(blockEntity, partialTick, poseStack, bufferSource, packedLight, packedOverlay);
        } finally {
            poseStack.popPose();
        }
    }
}
