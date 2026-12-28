package com.buuz135.dysoncubeproject.client.render;

import com.buuz135.dysoncubeproject.DysonCubeProject;
import com.buuz135.dysoncubeproject.block.DefaultMultiblockControllerBlock;
import com.buuz135.dysoncubeproject.client.DCPRenderTypes;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.minecraft.util.context.ContextKey;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.ExtractLevelRenderStateEvent;
import net.neoforged.neoforge.client.event.SubmitCustomGeometryEvent;
import org.joml.Matrix4f;
import org.joml.Vector4f;

public class HologramRender {

    private static final ContextKey<Preview> PREVIEW = new ContextKey<>(Identifier.fromNamespaceAndPath(DysonCubeProject.MODID, "multiblock_preview"));

    public static void extract(ExtractLevelRenderStateEvent event) {
        var mc = Minecraft.getInstance();
        Player player = mc.player;
        if (player == null || !(mc.hitResult instanceof BlockHitResult hit) || hit.getType() != HitResult.Type.BLOCK)
            return;
        var controller = getHeldController(player.getMainHandItem());
        if (controller == null) controller = getHeldController(player.getOffhandItem());
        if (controller == null) return;
        var anchor = hit.getBlockPos().relative(hit.getDirection());
        var structure = controller.getMultiblockStructure();
        int sizeX = structure.sizeX(), sizeY = structure.sizeY(), sizeZ = structure.sizeZ();
        if (sizeX <= 0 || sizeY <= 0 || sizeZ <= 0) return;
        var min = anchor.offset(-sizeX / 2, 0, -sizeZ / 2);
        var box = new AABB(Vec3.atLowerCornerOf(min), Vec3.atLowerCornerOf(min.offset(sizeX, sizeY, sizeZ)));
        var center = new AABB(anchor).deflate(0.002);
        boolean valid = structure.validateSpace(event.getLevel(), anchor);
        float pulse = (float) (0.5 + 0.5 * Math.sin(event.getLevel().getGameTime() * 0.02));
        event.getRenderState().setRenderData(PREVIEW, new Preview(box, center, valid, pulse));
    }

    public static void submit(SubmitCustomGeometryEvent event) {
        var preview = event.getLevelRenderState().getRenderData(PREVIEW);
        if (preview == null) return;
        var pose = event.getPoseStack();
        var camera = event.getLevelRenderState().cameraRenderState.pos;
        pose.pushPose();
        pose.translate(-camera.x, -camera.y, -camera.z);
        event.getSubmitNodeCollector().submitCustomGeometry(pose, DCPRenderTypes.hologram(), (transform, buffer) -> {
            float r = preview.valid ? 0.2f + 0.3f * (1 - preview.pulse) : 0.8f + 0.2f * preview.pulse;
            float g = preview.valid ? 0.9f * preview.pulse + 0.4f * (1 - preview.pulse) : 0.2f;
            float b = preview.valid ? 0.9f : 0.2f;
            var box = preview.box;
            drawBoxFaces(transform, buffer, box.minX, box.minY + 0.001, box.minZ, box.maxX, box.maxY, box.maxZ, r, g, b, 0.85f);
            var center = preview.controller;
            drawBoxFaces(transform, buffer, center.minX, center.minY, center.minZ, center.maxX, center.maxY, center.maxZ,
                    preview.valid ? 0.35f : 1f, preview.valid ? 1f : 0.35f, preview.valid ? 1f : 0.25f, 0.95f);
        });
        pose.popPose();
    }

    private static DefaultMultiblockControllerBlock<?> getHeldController(ItemStack stack) {
        if (stack == null) return null;
        if (stack.getItem() instanceof BlockItem blockItem && blockItem.getBlock() instanceof DefaultMultiblockControllerBlock<?> controller) {
            return controller;
        }
        return null;
    }

    private static void drawBoxFaces(PoseStack.Pose pose, VertexConsumer vc, double minX, double minY, double minZ, double maxX, double maxY, double maxZ, float r, float g, float b, float a) {
        // Bottom (y = minY)
        emit(vc, pose, (float) minX, (float) minY, (float) minZ, r, g, b, a);
        emit(vc, pose, (float) maxX, (float) minY, (float) minZ, r, g, b, a);
        emit(vc, pose, (float) maxX, (float) minY, (float) maxZ, r, g, b, a);
        emit(vc, pose, (float) minX, (float) minY, (float) maxZ, r, g, b, a);
        // Top (y = maxY)
        emit(vc, pose, (float) minX, (float) maxY, (float) minZ, r, g, b, a);
        emit(vc, pose, (float) minX, (float) maxY, (float) maxZ, r, g, b, a);
        emit(vc, pose, (float) maxX, (float) maxY, (float) maxZ, r, g, b, a);
        emit(vc, pose, (float) maxX, (float) maxY, (float) minZ, r, g, b, a);
        // North (z = minZ)
        emit(vc, pose, (float) minX, (float) minY, (float) minZ, r, g, b, a);
        emit(vc, pose, (float) minX, (float) maxY, (float) minZ, r, g, b, a);
        emit(vc, pose, (float) maxX, (float) maxY, (float) minZ, r, g, b, a);
        emit(vc, pose, (float) maxX, (float) minY, (float) minZ, r, g, b, a);
        // South (z = maxZ)
        emit(vc, pose, (float) minX, (float) minY, (float) maxZ, r, g, b, a);
        emit(vc, pose, (float) maxX, (float) minY, (float) maxZ, r, g, b, a);
        emit(vc, pose, (float) maxX, (float) maxY, (float) maxZ, r, g, b, a);
        emit(vc, pose, (float) minX, (float) maxY, (float) maxZ, r, g, b, a);
        // West (x = minX)
        emit(vc, pose, (float) minX, (float) minY, (float) minZ, r, g, b, a);
        emit(vc, pose, (float) minX, (float) minY, (float) maxZ, r, g, b, a);
        emit(vc, pose, (float) minX, (float) maxY, (float) maxZ, r, g, b, a);
        emit(vc, pose, (float) minX, (float) maxY, (float) minZ, r, g, b, a);
        // East (x = maxX)
        emit(vc, pose, (float) maxX, (float) minY, (float) minZ, r, g, b, a);
        emit(vc, pose, (float) maxX, (float) maxY, (float) minZ, r, g, b, a);
        emit(vc, pose, (float) maxX, (float) maxY, (float) maxZ, r, g, b, a);
        emit(vc, pose, (float) maxX, (float) minY, (float) maxZ, r, g, b, a);
    }

    private static void emit(VertexConsumer vc, PoseStack.Pose pose, float x, float y, float z, float r, float g, float b, float a) {
        // Manually transform by the current pose since VertexConsumer may not accept matrix directly in this version
        Matrix4f m = pose.pose();
        Vector4f v = new Vector4f(x, y, z, 1.0f);
        v.mul(m);
        vc.addVertex(v.x, v.y, v.z).setColor(r, g, b, a);
    }

    private record Preview(AABB box, AABB controller, boolean valid, float pulse) {
    }
}
