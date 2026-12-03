package com.create_level_crossings_dev.create_realistic_railroad_crossings.blocks.poland.renderer;

import com.create_level_crossings_dev.create_realistic_railroad_crossings.blocks.poland.PolishGateBlock;
import com.create_level_crossings_dev.create_realistic_railroad_crossings.blocks.poland.entity.PolishGateBlockEntity;
import com.create_level_crossings_dev.create_realistic_railroad_crossings.blocks.poland.model.PolishGateModel;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.footdablit2310.footlib.api.animation.FootAnimatedBlockEntityRenderer;
import com.footdablit2310.footlib.api.rotation.RotationRenderHelper;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import software.bernie.geckolib.renderer.GeoBlockRenderer;

public class PolishGateRender extends GeoBlockRenderer<PolishGateBlockEntity> {

    private final FootAnimatedBlockEntityRenderer<PolishGateBlockEntity> footLibRenderer;

    public PolishGateRender(BlockEntityRendererProvider.Context context) {
        super(new PolishGateModel());
        this.footLibRenderer = new FootAnimatedBlockEntityRenderer<>(context);
    }

    @Override
    public void render(
            PolishGateBlockEntity blockEntity,
            float partialTick,
            PoseStack poseStack,
            MultiBufferSource bufferSource,
            int packedLight,
            int packedOverlay
    ) {
        if (blockEntity.getBlockState().getBlock() instanceof PolishGateBlock) {
            poseStack.pushPose();
            RotationRenderHelper.apply(poseStack, blockEntity);
            footLibRenderer.render(
                    blockEntity,
                    partialTick,
                    poseStack,
                    bufferSource,
                    packedLight,
                    packedOverlay
            );
            poseStack.popPose();
            return;
        }

        // polish_gate_long remains rendered and animated by GeckoLib.
        super.render(blockEntity, partialTick, poseStack, bufferSource, packedLight, packedOverlay);
    }

    @Override
    protected void rotateBlock(Direction facing, PoseStack poseStack) {
        switch (facing) {
            case SOUTH -> poseStack.mulPose(Axis.YP.rotationDegrees(180));
            case WEST -> poseStack.mulPose(com.mojang.math.Axis.YP.rotationDegrees(90));
            case NORTH -> poseStack.mulPose(com.mojang.math.Axis.YP.rotationDegrees(0));
            case EAST -> poseStack.mulPose(com.mojang.math.Axis.YP.rotationDegrees(270));
        }

        // Preserve the long gate's existing quaternion rotation and offset.
        poseStack.translate(-0.5, 0.0, -0.5);
        RotationRenderHelper.apply(poseStack, animatable);
        poseStack.translate(0.5, 0.0, 0.5);
        poseStack.translate(-0.125, 0.0, 0.0);
    }

    @Override
    protected Direction getFacing(PolishGateBlockEntity block) {
        BlockState blockState = block.getBlockState();

        if (blockState.hasProperty(BlockStateProperties.HORIZONTAL_FACING)) {
            return blockState.getValue(BlockStateProperties.HORIZONTAL_FACING);
        }

        return Direction.NORTH;
    }
}
