package com.buuz135.dysoncubeproject.network;

import com.buuz135.dysoncubeproject.DysonCubeProject;
import com.buuz135.dysoncubeproject.block.tile.EMRailEjectorBlockEntity;
import com.buuz135.dysoncubeproject.block.tile.RayReceiverBlockEntity;
import com.buuz135.dysoncubeproject.world.DysonSphereProgressSavedData;
import com.buuz135.dysoncubeproject.world.DysonSphereStructure;
import com.hrznstudio.titanium.container.BasicAddonContainer;
import com.hrznstudio.titanium.network.Message;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public class ClientSubscribeSphereMessage extends Message {

    public String sphereId;

    public ClientSubscribeSphereMessage() {
    }

    public ClientSubscribeSphereMessage(String sphereId) {
        this.sphereId = sphereId;
    }

    @Override
    protected void handleServerMessage(IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer sp) || sphereId == null
                    || !(sp.containerMenu instanceof BasicAddonContainer menu)) return;
            String targetSphere;
            if (menu.getProvider() instanceof EMRailEjectorBlockEntity ejector) {
                targetSphere = ejector.getDysonSphereId();
            } else if (menu.getProvider() instanceof RayReceiverBlockEntity receiver) {
                targetSphere = receiver.getDysonSphereId();
            } else {
                return;
            }

            var data = DysonSphereProgressSavedData.get(sp.level());
            if (data == null) return;
            if (sphereId.equals("-")) {
                data.getSubscribedPlayers().remove(sp.getStringUUID());
                sp.sendSystemMessage(Component.translatable("gui.dysoncubeproject.unsubscribed"), true);
            } else {
                if (targetSphere == null || targetSphere.isBlank()) {
                    sp.sendSystemMessage(Component.translatable("gui.dysoncubeproject.sphere_unavailable"), true);
                    return;
                }
                data.getSpheres().computeIfAbsent(targetSphere, id -> new DysonSphereStructure());
                data.getSubscribedPlayers().put(sp.getStringUUID(), targetSphere);
                sp.sendSystemMessage(Component.translatable("gui.dysoncubeproject.subscribed"), true);
            }
            data.setDirty();
            DysonCubeProject.NETWORK.sendTo(new DysonSphereSyncMessage(data.save(new CompoundTag(), sp.level().registryAccess())), sp);
        });
    }
}
