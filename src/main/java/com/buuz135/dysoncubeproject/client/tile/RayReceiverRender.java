package com.buuz135.dysoncubeproject.client.tile;

import com.buuz135.dysoncubeproject.block.RayReceiverControllerBlock;
import com.buuz135.dysoncubeproject.block.tile.RayReceiverBlockEntity;
import com.buuz135.dysoncubeproject.client.DCPExtraModels;
import com.buuz135.dysoncubeproject.client.DCPRenderTypes;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class RayReceiverRender implements BlockEntityRenderer<RayReceiverBlockEntity, RayReceiverRender.State> {

    private static void drawBoxTopFace(PoseStack.Pose pose, VertexConsumer vc, double minX, double minY, double minZ, double maxX, double maxY, double maxZ, float r, float g, float b, float a) {
        // Top (y = maxY)
        emit(vc, pose, minX, maxY, minZ, minX, minZ, r, g, b, a);
        emit(vc, pose, minX, maxY, maxZ, minX, maxZ, r, g, b, a);
        emit(vc, pose, maxX, maxY, maxZ, maxX, maxZ, r, g, b, a);
        emit(vc, pose, maxX, maxY, minZ, maxX, minZ, r, g, b, a);
    }

    private static void drawBoxSideFace(PoseStack.Pose pose, VertexConsumer vc, double minX, double minY, double minZ, double maxX, double maxY, double maxZ, float r, float g, float b, float a) {

        // North (z = minZ)
        emit(vc, pose, minX, minY, minZ, minX, minY, r, g, b, a);
        emit(vc, pose, minX, maxY, minZ, minX, maxY, r, g, b, a);
        emit(vc, pose, maxX, maxY, minZ, maxX, maxY, r, g, b, a);
        emit(vc, pose, maxX, minY, minZ, maxX, minY, r, g, b, a);
        // South (z = maxZ)
        emit(vc, pose, minX, minY, maxZ, minX, minY, r, g, b, a);
        emit(vc, pose, maxX, minY, maxZ, maxX, minY, r, g, b, a);
        emit(vc, pose, maxX, maxY, maxZ, maxX, maxY, r, g, b, a);
        emit(vc, pose, minX, maxY, maxZ, minX, maxY, r, g, b, a);
        // West (x = minX)
        emit(vc, pose, minX, minY, minZ, minZ, minY, r, g, b, a);
        emit(vc, pose, minX, minY, maxZ, maxZ, minY, r, g, b, a);
        emit(vc, pose, minX, maxY, maxZ, maxZ, maxY, r, g, b, a);
        emit(vc, pose, minX, maxY, minZ, minZ, maxY, r, g, b, a);
        // East (x = maxX)
        emit(vc, pose, maxX, minY, minZ, minZ, minY, r, g, b, a);
        emit(vc, pose, maxX, maxY, minZ, minZ, maxY, r, g, b, a);
        emit(vc, pose, maxX, maxY, maxZ, maxZ, maxY, r, g, b, a);
        emit(vc, pose, maxX, minY, maxZ, maxZ, minY, r, g, b, a);
    }

    private static void emit(VertexConsumer vc, PoseStack.Pose pose, double x, double y, double z, double u, double v, float r, float g, float b, float a) {
        vc.addVertex(pose, (float) x, (float) y, (float) z).setUv((float) u, (float) v).setColor(r, g, b, a);
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(RayReceiverBlockEntity entity, State state, float partialTick, Vec3 cameraPosition, ModelFeatureRenderer.CrumblingOverlay breakProgress) {
        BlockEntityRenderer.super.extractRenderState(entity, state, partialTick, cameraPosition, breakProgress);
        state.pitch = entity.getCurrentPitch();
    }

    @Override
    public void submit(State state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        poseStack.pushPose();
        EMRailEjectorRender.submitModel(collector, poseStack, DCPExtraModels.RAY_RECEIVER_BASE, state.lightCoords);
        poseStack.translate(0, 2, 0);
        EMRailEjectorRender.submitModel(collector, poseStack, DCPExtraModels.RAY_RECEIVER_PLATE, state.lightCoords);
        poseStack.pushPose();
        poseStack.translate(0, 2, 1);
        poseStack.mulPose(Axis.YP.rotationDegrees(90));
        EMRailEjectorRender.submitModel(collector, poseStack, DCPExtraModels.RAY_RECEIVER_LENS_STANDS, state.lightCoords);
        poseStack.rotateAround(Axis.XP.rotationDegrees(-90), 0, 0.55f, 0.5f);
        poseStack.rotateAround(Axis.XP.rotationDegrees(180 - state.pitch), 0, 0.55f, 0.5f);
        EMRailEjectorRender.submitModel(collector, poseStack, DCPExtraModels.RAY_RECEIVER_LENS, state.lightCoords);
        poseStack.popPose();
        collector.submitCustomGeometry(poseStack, DCPRenderTypes.holoHex(), (transform, buffer) -> {
            drawBoxTopFace(transform, buffer, -1, 0, -1, 2, 0.3, 2, 0.5f, 0.9f, 0.9f, 0.85f);
            drawBoxSideFace(transform, buffer, 0.2499, 0.5, 0.2499, 0.751, 1.75, 0.751, 0.5f, 0.9f, 0.9f, 0.25f);
        });
        poseStack.popPose();
    }

    @Override
    public AABB getRenderBoundingBox(RayReceiverBlockEntity blockEntity) {
        return RayReceiverControllerBlock.MULTIBLOCK_STRUCTURE.getAABB(blockEntity.getBlockPos());
    }

    public static class State extends BlockEntityRenderState {
        float pitch;
    }
}
