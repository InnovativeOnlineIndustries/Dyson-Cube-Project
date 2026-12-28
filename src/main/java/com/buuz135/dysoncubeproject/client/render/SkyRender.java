package com.buuz135.dysoncubeproject.client.render;

import com.buuz135.dysoncubeproject.Config;
import com.buuz135.dysoncubeproject.DysonCubeProject;
import com.buuz135.dysoncubeproject.client.DCPRenderTypes;
import com.buuz135.dysoncubeproject.world.ClientDysonSphere;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.minecraft.util.context.ContextKey;
import net.minecraft.world.level.dimension.DimensionType;
import net.neoforged.neoforge.client.event.ExtractLevelRenderStateEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;

public class SkyRender {
    private static final ContextKey<Float> PROGRESS = new ContextKey<>(Identifier.fromNamespaceAndPath(DysonCubeProject.MODID, "sky_progress"));

    public static void extract(ExtractLevelRenderStateEvent event) {
        var player = Minecraft.getInstance().player;
        if (player == null || event.getLevel().isRainingAt(player.getOnPos())) return;
        var data = ClientDysonSphere.DYSON_SPHERE_PROGRESS;
        var sphere = data.getSpheres().get(data.getSubscribedFor(player.getStringUUID()));
        if (sphere != null) {
            event.getRenderState().setRenderData(PROGRESS, Config.SHOW_AT_MAX_PROGRESS ? 1f : (float) sphere.getProgress());
        }
    }

    public static void onRenderStage(RenderLevelStageEvent.AfterSky event) {
        var state = event.getLevelRenderState();
        var progress = state.getRenderData(PROGRESS);
        if (progress == null || progress <= 0 || state.skyRenderState.skybox != DimensionType.Skybox.OVERWORLD) return;
        var pose = new PoseStack();
        pose.mulPose(Axis.YP.rotationDegrees(-90));
        pose.mulPose(Axis.XP.rotationDegrees(90));
        pose.mulPose(Axis.XP.rotation(state.skyRenderState.sunAngle));
        pose.translate(-30, 0, -310);
        var buffer = Minecraft.getInstance().renderBuffers().bufferSource();
        var type = DCPRenderTypes.dysonSun();
        var vc = buffer.getBuffer(type);
        float alpha = 0.7f * state.skyRenderState.rainBrightness;
        var transform = pose.last().pose();
        vc.addVertex(transform, 0, 30, 0).setColor(0.5f, 0.9f, 0.9f, alpha);
        vc.addVertex(transform, 60 * progress, 30, 0).setColor(0.5f, 0.9f, 0.9f, alpha);
        vc.addVertex(transform, 60 * progress, -30, 0).setColor(0.5f, 0.9f, 0.9f, alpha);
        vc.addVertex(transform, 0, -30, 0).setColor(0.5f, 0.9f, 0.9f, alpha);
        buffer.endBatch(type);
    }
}
