package com.buuz135.dysoncubeproject.client.tile;

import com.buuz135.dysoncubeproject.block.EMRailEjectorControllerBlock;
import com.buuz135.dysoncubeproject.block.tile.EMRailEjectorBlockEntity;
import com.buuz135.dysoncubeproject.client.DCPExtraModels;
import com.buuz135.dysoncubeproject.client.DCPRenderTypes;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.model.standalone.StandaloneModelKey;

import java.util.List;

public class EMRailEjectorRender implements BlockEntityRenderer<EMRailEjectorBlockEntity, EMRailEjectorRender.State> {
    private static final float BARREL_START = 11f / 16f;
    private static final float BARREL_END = 2f;
    private static final float BARREL_LENGTH = BARREL_END - BARREL_START;
    private static final float BARREL_CENTER_Y = 6f / 16f;
    private static final float BARREL_CENTER_Z = 0.5f;
    private static final float RAIL_GAP = 3f / 16f;

    private static void drawChargingEnergy(PoseStack.Pose pose, VertexConsumer buffer, float charge, double time) {
        float intensity = charge * charge;
        float chargedLength = BARREL_LENGTH;
        float coreWidth = 0.025f + 0.085f * intensity;
        drawElectricSegment(pose, buffer, Vec3.ZERO, new Vec3(chargedLength, 0, 0), coreWidth,
                0.12f, 0.65f, 1f, 0.04f + 0.45f * intensity);

        int arcCount = 2 + Math.round(10 * charge);
        double flow = time * (0.022 + 0.065 * intensity);
        for (int arc = 0; arc < arcCount; arc++) {
            double phase = flow + arc / (double) arcCount;
            double x = 0.045 + (phase - Math.floor(phase)) * (chargedLength - 0.09);
            double seed = arc * 4.731 + Math.floor(time * 0.35) * 1.817;
            double height = Math.sin(time * 0.23 + arc * 2.1) * 0.25;
            float opacity = (0.09f + 0.58f * intensity) * (0.65f + 0.35f * (float) Math.sin(time * 0.67 + seed));
            Vec3 previous = new Vec3(x, height, -RAIL_GAP + 0.006);
            for (int segment = 1; segment <= 6; segment++) {
                double fraction = segment / 6.0;
                double envelope = Math.sin(fraction * Math.PI);
                double jitterX = Math.sin(seed + segment * 3.73) * 0.09 * envelope;
                double jitterY = Math.sin(seed * 1.37 + segment * 4.31) * (0.055 + 0.04 * intensity) * envelope;
                Vec3 next = new Vec3(Mth.clamp(x + jitterX, 0, BARREL_LENGTH), height * (1 - 0.8 * envelope) + jitterY,
                        -RAIL_GAP + 0.006 + fraction * (2 * RAIL_GAP - 0.012));
                drawElectricSegment(pose, buffer, previous, next, 0.016f + 0.026f * intensity, 0.25f, 0.75f, 1f, opacity);
                previous = next;
            }
        }

        int pulseCount = 2 + Math.round(4 * charge);
        for (int pulse = 0; pulse < pulseCount; pulse++) {
            double phase = flow * 1.8 + pulse / (double) pulseCount;
            double x = (phase - Math.floor(phase)) * chargedLength;
            double end = Math.min(chargedLength, x + 0.07 + 0.14 * intensity);
            if (end > x) {
                drawElectricSegment(pose, buffer, new Vec3(x, 0, 0), new Vec3(end, 0, 0), coreWidth * 1.25f,
                        0.5f, 0.9f, 1f, 0.12f + 0.58f * intensity);
            }
        }

    }

    private static void drawElectricRing(PoseStack.Pose pose, VertexConsumer buffer, double x, float radius, float width, float alpha) {
        for (int segment = 0; segment < 24; segment++) {
            double start = segment * Math.PI * 2 / 24;
            double end = (segment + 1) * Math.PI * 2 / 24;
            drawElectricSegment(pose, buffer, new Vec3(x, Math.cos(start) * radius, Math.sin(start) * radius),
                    new Vec3(x, Math.cos(end) * radius, Math.sin(end) * radius), width, 0.35f, 0.85f, 1f, alpha);
        }
    }

    private static void drawElectricSegment(PoseStack.Pose pose, VertexConsumer buffer, Vec3 start, Vec3 end,
                                            float width, float red, float green, float blue, float alpha) {
        Vec3 direction = end.subtract(start).normalize();
        Vec3 side = direction.cross(Math.abs(direction.y) > 0.9 ? new Vec3(1, 0, 0) : new Vec3(0, 1, 0)).normalize().scale(width);
        Vec3 other = direction.cross(side);
        drawElectricRibbon(pose, buffer, start, end, side, red, green, blue, alpha);
        drawElectricRibbon(pose, buffer, start, end, other, red, green, blue, alpha * 0.75f);
    }

    private static void drawElectricRibbon(PoseStack.Pose pose, VertexConsumer buffer, Vec3 start, Vec3 end,
                                           Vec3 side, float red, float green, float blue, float alpha) {
        float u0 = (float) (start.x / BARREL_LENGTH);
        float u1 = (float) (end.x / BARREL_LENGTH);
        Vec3 a = start.subtract(side);
        Vec3 b = end.subtract(side);
        Vec3 c = end.add(side);
        Vec3 d = start.add(side);
        buffer.addVertex(pose, (float) a.x, (float) a.y, (float) a.z).setUv(u0, -1).setColor(red, green, blue, alpha);
        buffer.addVertex(pose, (float) b.x, (float) b.y, (float) b.z).setUv(u1, -1).setColor(red, green, blue, alpha);
        buffer.addVertex(pose, (float) c.x, (float) c.y, (float) c.z).setUv(u1, 1).setColor(red, green, blue, alpha);
        buffer.addVertex(pose, (float) d.x, (float) d.y, (float) d.z).setUv(u0, 1).setColor(red, green, blue, alpha);
    }

    static void submitModel(SubmitNodeCollector collector, PoseStack pose, StandaloneModelKey<BlockStateModelPart> key, int light) {
        var model = Minecraft.getInstance().getModelManager().getStandaloneModel(key);
        collector.submitBlockModel(pose, RenderTypes.itemCutout(TextureAtlas.LOCATION_BLOCKS), List.of(model), new int[0], light, OverlayTexture.NO_OVERLAY, 0);
    }

    private static void crossBeam(PoseStack.Pose pose, VertexConsumer buffer, float start, float end, float width, float alpha) {
        buffer.addVertex(pose, start, -width, 0).setUv(start, -width).setColor(0.9f, 1f, 1f, alpha);
        buffer.addVertex(pose, end, -width, 0).setUv(end, -width).setColor(0.9f, 1f, 1f, alpha);
        buffer.addVertex(pose, end, width, 0).setUv(end, width).setColor(0.9f, 1f, 1f, alpha);
        buffer.addVertex(pose, start, width, 0).setUv(start, width).setColor(0.9f, 1f, 1f, alpha);
        buffer.addVertex(pose, start, 0, -width).setUv(start, -width).setColor(0.9f, 1f, 1f, alpha);
        buffer.addVertex(pose, end, 0, -width).setUv(end, -width).setColor(0.9f, 1f, 1f, alpha);
        buffer.addVertex(pose, end, 0, width).setUv(end, width).setColor(0.9f, 1f, 1f, alpha);
        buffer.addVertex(pose, start, 0, width).setUv(start, width).setColor(0.9f, 1f, 1f, alpha);
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(EMRailEjectorBlockEntity entity, State state, float partialTick, Vec3 cameraPosition,
                                   ModelFeatureRenderer.CrumblingOverlay breakProgress) {
        BlockEntityRenderer.super.extractRenderState(entity, state, partialTick, cameraPosition, breakProgress);
        state.yaw = entity.getCurrentYaw();
        state.pitch = entity.getCurrentPitch();
        state.progress = entity.getProgressBarComponent().getProgress();
        state.period = entity.getProgressBarComponent().getMaxProgress();
        if (state.progress > 0) state.progress = Math.min(state.period, state.progress + partialTick);
        state.time = entity.getLevel().getGameTime() + partialTick;
        state.shootTime = entity.getLastExecution() > 0 ? (float) (state.time - entity.getLastExecution()) : Float.POSITIVE_INFINITY;
    }

    @Override
    public void submit(State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        pose.pushPose();
        submitModel(collector, pose, DCPExtraModels.EM_RAILEJECTOR_BASE, state.lightCoords);
        pose.translate(0, 2.5, 0);
        pose.mulPose(Axis.YP.rotationDegrees(-90));
        pose.translate(1, 0, 0);
        pose.mulPose(Axis.YP.rotationDegrees(-90));
        pose.mulPose(Axis.ZP.rotationDegrees(90));
        pose.rotateAround(Axis.XP.rotationDegrees(360 - state.yaw), 0, 0.5f, 0.5f);
        pose.rotateAround(Axis.ZP.rotationDegrees(360 - state.pitch), 0, 0.5f, 0.5f);
        submitModel(collector, pose, DCPExtraModels.EM_RAILEJECTOR_GUN, state.lightCoords);

        float charge = state.period > 0 ? Mth.clamp(state.progress / state.period, 0f, 1f) : 0f;
        if (charge > 0) {
            pose.pushPose();
            pose.translate(BARREL_START, BARREL_CENTER_Y, BARREL_CENTER_Z);
            collector.submitCustomGeometry(pose, DCPRenderTypes.railElectricLines(),
                    (transform, buffer) -> drawChargingEnergy(transform, buffer, charge, state.time % 36000));
            pose.popPose();
        }

        float progress = state.shootTime / 28;
        if (progress > 0 && progress < 1) {
            pose.pushPose();
            pose.translate(0, BARREL_CENTER_Y, BARREL_CENTER_Z);
            collector.submitCustomGeometry(pose, DCPRenderTypes.railBeam(), (transform, buffer) -> {
                float length = 320 * (1 - progress);
                float width = 0.1f + 0.06f * (1 - progress);
                crossBeam(transform, buffer, 0, length, width, 1 - progress);
            });
            if (state.shootTime < 6) {
                collector.submitCustomGeometry(pose, DCPRenderTypes.railElectricLines(), (transform, buffer) -> {
                    float shockProgress = state.shootTime / 6;
                    float radius = 0.15f + 0.8f * shockProgress;
                    for (int ring = 0; ring < 3; ring++) {
                        drawElectricRing(transform, buffer, ring * 0.28 + shockProgress * 0.5, radius * (1 - ring * 0.15f),
                                0.055f * (1 - shockProgress) + 0.01f, 0.75f * (1 - shockProgress) / (ring + 1));
                    }
                });
            }
            pose.popPose();
            pose.pushPose();
            pose.translate(0.5 + progress * 1000, BARREL_CENTER_Y - 0.5, BARREL_CENTER_Z - 0.5);
            submitModel(collector, pose, DCPExtraModels.EM_RAILEJECTOR_PROJECTILE, state.lightCoords);
            pose.translate(0.5, 0.5, 0.5);
            collector.submitCustomGeometry(pose, DCPRenderTypes.railBeam(), (transform, buffer) -> crossBeam(transform, buffer, -0.18f, 0.18f, 0.18f, 1));
            pose.popPose();
        }
        pose.popPose();
    }

    @Override
    public AABB getRenderBoundingBox(EMRailEjectorBlockEntity entity) {
        return EMRailEjectorControllerBlock.MULTIBLOCK_STRUCTURE.getAABB(entity.getBlockPos());
    }

    public static class State extends BlockEntityRenderState {
        float yaw, pitch, progress, period, shootTime;
        double time;
    }
}
