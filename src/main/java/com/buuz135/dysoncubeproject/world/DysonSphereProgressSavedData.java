package com.buuz135.dysoncubeproject.world;


import com.buuz135.dysoncubeproject.DysonCubeProject;
import net.minecraft.SharedConstants;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.minecraft.world.level.storage.LevelResource;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.util.HashMap;

public class DysonSphereProgressSavedData extends SavedData {

    public static final String ID = "dyson_sphere_progress";

    private static final SavedDataType<DysonSphereProgressSavedData> TYPE = new SavedDataType<>(
            Identifier.fromNamespaceAndPath(DysonCubeProject.MODID, ID), context -> new DysonSphereProgressSavedData(),
            context -> CompoundTag.CODEC.xmap(tag -> load(context.registryAccess(), tag),
                    data -> data.save(new CompoundTag(), context.registryAccess())));
    private final HashMap<String, DysonSphereStructure> spheres;
    private final HashMap<String, String> subscribedPlayers;

    public DysonSphereProgressSavedData() {
        super();
        this.spheres = new HashMap<>();
        this.subscribedPlayers = new HashMap<>();
    }

    public static DysonSphereProgressSavedData get(Level level) {
        if (level instanceof ServerLevel serverLevel) {
            ServerLevel serverWorld = serverLevel.getServer().getLevel(Level.OVERWORLD);
            var storage = serverWorld.getDataStorage();
            var data = storage.get(TYPE);
            if (data != null) return data;
            var legacyFile = serverWorld.getServer().getWorldPath(LevelResource.ROOT).resolve("data").resolve(ID + ".dat");
            if (Files.isRegularFile(legacyFile)) {
                try {
                    var tag = storage.readTagFromDisk(legacyFile, null, SharedConstants.getCurrentVersion().dataVersion().version());
                    data = load(serverWorld.registryAccess(), tag.getCompoundOrEmpty("data"));
                    storage.set(TYPE, data);
                    data.setDirty();
                    return data;
                } catch (IOException exception) {
                    throw new UncheckedIOException("Failed to load " + legacyFile, exception);
                }
            }
            return storage.computeIfAbsent(TYPE);
        }
        return null;
    }

    public static DysonSphereProgressSavedData load(HolderLookup.Provider provider, CompoundTag compoundTag) {
        var data = new DysonSphereProgressSavedData();
        var spheres = compoundTag.getCompoundOrEmpty("spheres");
        for (String key : spheres.keySet()) {
            data.spheres.put(key, new DysonSphereStructure());
            data.spheres.get(key).deserializeNBT(provider, spheres.getCompoundOrEmpty(key));
        }
        var subscribedPlayers = compoundTag.getCompoundOrEmpty("subscribedPlayers");
        for (String key : subscribedPlayers.keySet()) {
            data.subscribedPlayers.put(key, subscribedPlayers.getStringOr(key, key));
        }
        return data;
    }

    public CompoundTag save(CompoundTag compoundTag, HolderLookup.Provider provider) {
        var spheres = new CompoundTag();
        for (String key : this.spheres.keySet()) {
            spheres.put(key, this.spheres.get(key).serializeNBT(provider));
        }
        var subscribedPlayers = new CompoundTag();
        for (String key : this.subscribedPlayers.keySet()) {
            subscribedPlayers.putString(key, this.subscribedPlayers.get(key));
        }

        var tag = new CompoundTag();
        tag.put("spheres", spheres);
        tag.put("subscribedPlayers", subscribedPlayers);
        return tag;
    }

    public HashMap<String, DysonSphereStructure> getSpheres() {
        return spheres;
    }

    public HashMap<String, String> getSubscribedPlayers() {
        return subscribedPlayers;
    }

    public String getSubscribedFor(String playerUUID) {
        return subscribedPlayers.getOrDefault(playerUUID, playerUUID);
    }
}
