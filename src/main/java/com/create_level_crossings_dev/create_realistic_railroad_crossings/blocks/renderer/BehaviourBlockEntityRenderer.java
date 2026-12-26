package com.create_level_crossings_dev.create_realistic_railroad_crossings.blocks.renderer;

import com.create_level_crossings_dev.create_realistic_railroad_crossings.behaviour.BehaviourBlockEntity;
import com.footdablit2310.footlib.api.animation.FootAnimatedBlockEntityRenderer;
import com.footdablit2310.footlib.api.rotation.RotationRenderHelper;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import org.jetbrains.annotations.NotNull;

public final class BehaviourBlockEntityRenderer extends FootAnimatedBlockEntityRenderer<BehaviourBlockEntity> {
    public BehaviourBlockEntityRenderer(BlockEntityRendererProvider.Context context) { super(context); }

    @Override public void render(@NotNull BehaviourBlockEntity entity, float partialTick,
            @NotNull PoseStack poseStack, @NotNull MultiBufferSource bufferSource,
            int packedLight, int packedOverlay) {
        PolishSignalLoopSound.ensurePlaying(entity.getBlockPos(), entity.getBlockState());
        poseStack.pushPose();
        try {
            RotationRenderHelper.apply(poseStack, entity);
            super.render(entity, partialTick, poseStack, bufferSource, packedLight, packedOverlay);
        } finally {
            poseStack.popPose();
        }
    }
}
