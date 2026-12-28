package com.buuz135.dysoncubeproject.client;

import com.buuz135.dysoncubeproject.DysonCubeProject;
import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.ColorTargetState;
import com.mojang.blaze3d.pipeline.DepthStencilState;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.platform.CompareOp;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.client.event.RegisterRenderPipelinesEvent;

public class DCPRenderTypes {
    private static final RenderPipeline SUN_PIPELINE = pipeline("dyson_sun", "holo_hex", VertexFormat.Mode.QUADS, true);
    private static final RenderPipeline HOLOGRAM_PIPELINE = pipeline("hologram", "hologram", VertexFormat.Mode.QUADS, false);
    private static final RenderPipeline HEX_PIPELINE = pipeline("holo_hex", "holo_hex", VertexFormat.Mode.QUADS, false);
    private static final RenderPipeline ELECTRIC_PIPELINE = pipeline("rail_electric", "rail_electric", VertexFormat.Mode.QUADS, false);
    private static final RenderPipeline BEAM_PIPELINE = pipeline("rail_beam", "rail_beam", VertexFormat.Mode.QUADS, false);

    private static final RenderType DYSON_SUN = type("dyson_sun", SUN_PIPELINE);
    private static final RenderType HOLOGRAM = type("hologram", HOLOGRAM_PIPELINE);
    private static final RenderType HOLO_HEX = type("holo_hex", HEX_PIPELINE);
    private static final RenderType RAIL_ELECTRIC_LINES = type("rail_electric", ELECTRIC_PIPELINE);
    private static final RenderType RAIL_BEAM = type("rail_beam", BEAM_PIPELINE);

    private static RenderPipeline pipeline(String name, String shaderName, VertexFormat.Mode mode, boolean sky) {
        var shader = Identifier.fromNamespaceAndPath(DysonCubeProject.MODID, "core/" + shaderName);
        boolean electric = name.equals("rail_electric");
        boolean usesTextureCoordinates = electric || name.equals("rail_beam") || name.equals("holo_hex");
        var builder = RenderPipeline.builder(RenderPipelines.MATRICES_PROJECTION_SNIPPET, RenderPipelines.GLOBALS_SNIPPET)
                .withLocation(Identifier.fromNamespaceAndPath(DysonCubeProject.MODID, "pipeline/" + name))
                .withVertexShader(shader)
                .withFragmentShader(shader)
                .withColorTargetState(new ColorTargetState(electric ? BlendFunction.LIGHTNING : BlendFunction.TRANSLUCENT))
                .withDepthStencilState(new DepthStencilState(CompareOp.LESS_THAN_OR_EQUAL, false))
                .withCull(false)
                .withVertexFormat(usesTextureCoordinates ? DefaultVertexFormat.POSITION_TEX_COLOR : DefaultVertexFormat.POSITION_COLOR, mode);
        if (sky) builder.withShaderDefine("DYSON_SUN");
        return builder.build();
    }

    private static RenderType type(String name, RenderPipeline pipeline) {
        var setup = RenderSetup.builder(pipeline);
        if (pipeline.getVertexFormatMode() == VertexFormat.Mode.QUADS && pipeline != ELECTRIC_PIPELINE)
            setup.sortOnUpload();
        return RenderType.create("dysoncubeproject_" + name, setup.createRenderSetup());
    }

    public static void register(RegisterRenderPipelinesEvent event) {
        event.registerPipeline(SUN_PIPELINE);
        event.registerPipeline(HOLOGRAM_PIPELINE);
        event.registerPipeline(HEX_PIPELINE);
        event.registerPipeline(ELECTRIC_PIPELINE);
        event.registerPipeline(BEAM_PIPELINE);
    }

    public static RenderType dysonSun() {
        return DYSON_SUN;
    }

    public static RenderType hologram() {
        return HOLOGRAM;
    }

    public static RenderType holoHex() {
        return HOLO_HEX;
    }

    public static RenderType railElectricLines() {
        return RAIL_ELECTRIC_LINES;
    }

    public static RenderType railBeam() {
        return RAIL_BEAM;
    }
}
