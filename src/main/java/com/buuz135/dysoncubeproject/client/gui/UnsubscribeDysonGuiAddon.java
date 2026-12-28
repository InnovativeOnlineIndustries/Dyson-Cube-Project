package com.buuz135.dysoncubeproject.client.gui;

import com.buuz135.dysoncubeproject.DysonCubeProject;
import com.buuz135.dysoncubeproject.network.ClientSubscribeSphereMessage;
import com.buuz135.dysoncubeproject.world.ClientDysonSphere;
import com.hrznstudio.titanium.api.client.AssetTypes;
import com.hrznstudio.titanium.client.screen.addon.BasicScreenAddon;
import com.hrznstudio.titanium.client.screen.asset.IAssetProvider;
import com.hrznstudio.titanium.util.AssetUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

import java.util.List;

/**
 * Simple clickable addon that allows cycling the Dyson Sphere subscription.
 * It sends a button message with the selected sphere id to the server container.
 */
public class UnsubscribeDysonGuiAddon extends BasicScreenAddon {


    public UnsubscribeDysonGuiAddon(int posX, int posY) {
        super(posX, posY);
    }

    @Override
    public int getXSize() {
        return 14;
    }

    @Override
    public int getYSize() {
        return 14;
    }

    @Override
    public void drawForegroundLayer(GuiGraphicsExtractor guiGraphics, Screen screen, IAssetProvider iAssetProvider, int guiX, int guiY, int mouseX, int mouseY, float partialTicks) {
        // no-op
    }

    @Override
    public void drawBackgroundLayer(GuiGraphicsExtractor guiGraphics, Screen screen, IAssetProvider assets, int guiX, int guiY, int mouseX, int mouseY, float partialTicks) {
        // Draw simple button rectangle
        int x = guiX + getPosX();
        int y = guiY + getPosY();
        AssetUtil.drawAsset(guiGraphics, screen, assets.getAsset(AssetTypes.BUTTON_SIDENESS_PUSH), x, y);
    }

    private boolean isUsingPersonalSphere() {
        var player = Minecraft.getInstance().player;
        return player != null && !ClientDysonSphere.DYSON_SPHERE_PROGRESS.getSubscribedPlayers().containsKey(player.getStringUUID());
    }

    @Override
    public List<Component> getTooltipLines() {
        return List.of(Component.translatable(isUsingPersonalSphere() ? "gui.dysoncubeproject.unsubscribed" : "gui.dysoncubeproject.unsubscribe"));
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == GLFW.GLFW_MOUSE_BUTTON_LEFT && isMouseOver(mouseX, mouseY)) {
            DysonCubeProject.NETWORK.sendToServer(new ClientSubscribeSphereMessage("-"));
            return true;
        }
        return false;
    }

}
