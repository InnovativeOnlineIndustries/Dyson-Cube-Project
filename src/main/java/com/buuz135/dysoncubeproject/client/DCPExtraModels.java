package com.buuz135.dysoncubeproject.client;

import com.buuz135.dysoncubeproject.DysonCubeProject;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.model.standalone.SimpleUnbakedStandaloneModel;
import net.neoforged.neoforge.client.model.standalone.StandaloneModelKey;

import java.util.LinkedHashMap;
import java.util.Map;

public class DCPExtraModels {
    private static final Map<StandaloneModelKey<BlockStateModelPart>, Identifier> MODELS = new LinkedHashMap<>();
    public static final StandaloneModelKey<BlockStateModelPart> EM_RAILEJECTOR_GUN = model("em_railejector_gun");
    public static final StandaloneModelKey<BlockStateModelPart> EM_RAILEJECTOR_BASE = model("em_railejector_base");
    public static final StandaloneModelKey<BlockStateModelPart> EM_RAILEJECTOR_PROJECTILE = model("em_railejector_projectile");
    public static final StandaloneModelKey<BlockStateModelPart> RAY_RECEIVER_BASE = model("ray_receiver_base");
    public static final StandaloneModelKey<BlockStateModelPart> RAY_RECEIVER_PLATE = model("ray_receiver_plate");
    public static final StandaloneModelKey<BlockStateModelPart> RAY_RECEIVER_LENS = model("ray_receiver_lens");
    public static final StandaloneModelKey<BlockStateModelPart> RAY_RECEIVER_LENS_STANDS = model("ray_receiver_lens_stands");

    private static StandaloneModelKey<BlockStateModelPart> model(String name) {
        var id = Identifier.fromNamespaceAndPath(DysonCubeProject.MODID, "block/" + name);
        var key = new StandaloneModelKey<BlockStateModelPart>(id::toString);
        MODELS.put(key, id);
        return key;
    }

    public static void register(ModelEvent.RegisterStandalone event) {
        MODELS.forEach((key, id) -> event.register(key, SimpleUnbakedStandaloneModel.simpleModelWrapper(id)));
    }
}
