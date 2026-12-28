package com.buuz135.dysoncubeproject.client.gui;

import com.buuz135.dysoncubeproject.Config;
import com.buuz135.dysoncubeproject.DCPContent;
import com.buuz135.dysoncubeproject.util.NumberUtils;
import com.buuz135.dysoncubeproject.world.ClientDysonSphere;
import com.buuz135.dysoncubeproject.world.DysonSphereStructure;
import com.hrznstudio.titanium.client.screen.addon.BasicScreenAddon;
import com.hrznstudio.titanium.client.screen.asset.IAssetProvider;
import com.hrznstudio.titanium.util.AssetUtil;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.awt.*;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

public class DysonProgressGuiAddon extends BasicScreenAddon {

    private final Supplier<String> dysonID;

    public DysonProgressGuiAddon(Supplier<String> dysonID, int posX, int posY) {
        super(posX, posY);
        this.dysonID = dysonID;
    }

    @Override
    public int getXSize() {
        return 112;
    }

    @Override
    public int getYSize() {
        return 8 * 6 + 4;
    }

    @Override
    public void drawBackgroundLayer(GuiGraphicsExtractor guiGraphics, Screen screen, IAssetProvider iAssetProvider, int guiX, int guiY, int mouseX, int mouseY, float partialTicks) {
        var dyson = ClientDysonSphere.DYSON_SPHERE_PROGRESS.getSpheres().getOrDefault(dysonID.get(), new DysonSphereStructure());
        var y = 0;
        guiGraphics.text(Minecraft.getInstance().font, Component.translatable("gui.dysoncubeproject.dyson_information").withStyle(ChatFormatting.BLUE), this.getPosX() + guiX, this.getPosY() + guiY, 0xFFFFFFFF, false);
        ++y;
        guiGraphics.text(Minecraft.getInstance().font, Component.translatable("gui.dysoncubeproject.progress", new DecimalFormat().format(dyson.getProgress() * 100)).withStyle(ChatFormatting.BLUE), this.getPosX() + guiX, this.getPosY() + guiY + Minecraft.getInstance().font.lineHeight * y, 0xFFFFFFFF, false);
        ++y;
        guiGraphics.text(Minecraft.getInstance().font, Component.translatable("gui.dysoncubeproject.power_gen", NumberUtils.getFormatedBigNumber(dyson.getSolarPanels() * Config.POWER_PER_SAIL)).withStyle(ChatFormatting.BLUE), this.getPosX() + guiX, this.getPosY() + guiY + Minecraft.getInstance().font.lineHeight * y, 0xFFFFFFFF, false);
        ++y;
        guiGraphics.text(Minecraft.getInstance().font, Component.translatable("gui.dysoncubeproject.power_con", NumberUtils.getFormatedBigNumber(dyson.getLastConsumedPower())).withStyle(ChatFormatting.BLUE), this.getPosX() + guiX, this.getPosY() + guiY + Minecraft.getInstance().font.lineHeight * y, 0xFFFFFFFF, false);
        ++y;
        guiGraphics.text(Minecraft.getInstance().font, Component.translatable("gui.dysoncubeproject.beams", new DecimalFormat().format(dyson.getBeams())).withStyle(ChatFormatting.BLUE), this.getPosX() + guiX, this.getPosY() + guiY + Minecraft.getInstance().font.lineHeight * y, 0xFFFFFFFF, false);
        ++y;
        guiGraphics.text(Minecraft.getInstance().font, Component.translatable("gui.dysoncubeproject.sails", new DecimalFormat().format(dyson.getSolarPanels()), NumberUtils.getFormatedBigNumber(dyson.getMaxSolarPanels())).withStyle(ChatFormatting.BLUE), this.getPosX() + guiX, this.getPosY() + guiY + Minecraft.getInstance().font.lineHeight * y, 0xFFFFFFFF, false);
        ++y;
        if (dyson.getSolarPanels() >= dyson.getMaxSolarPanels() && dyson.getSolarPanels() < Config.MAX_SOLAR_PANELS) {
            guiGraphics.text(Minecraft.getInstance().font, Component.translatable("gui.dysoncubeproject.needs_more_beams").withStyle(ChatFormatting.RED), this.getPosX() + guiX, this.getPosY() + guiY + Minecraft.getInstance().font.lineHeight * y, 0xFFFFFFFF, false);
            ++y;
        }


        Rectangle area = new Rectangle(this.getPosX() + guiX - 4, this.getPosY() + guiY - 4, 112, Minecraft.getInstance().font.lineHeight * y + 4);
        AssetUtil.drawHorizontalLine(guiGraphics, area.x, area.x + area.width, area.y, DCPContent.CYAN_COLOR);
        AssetUtil.drawHorizontalLine(guiGraphics, area.x, area.x + area.width, area.y + area.height, DCPContent.CYAN_COLOR);
        AssetUtil.drawVerticalLine(guiGraphics, area.x, area.y, area.y + area.height, DCPContent.CYAN_COLOR);
        AssetUtil.drawVerticalLine(guiGraphics, area.x + area.width, area.y, area.y + area.height, DCPContent.CYAN_COLOR);


    }

    @Override
    public void drawForegroundLayer(GuiGraphicsExtractor guiGraphics, Screen screen, IAssetProvider iAssetProvider, int guiX, int guiY, int mouseX, int mouseY, float partialTicks) {

    }

    @Override
    public List<Component> getTooltipLines() {
        var list = new ArrayList<Component>();
        var dyson = ClientDysonSphere.DYSON_SPHERE_PROGRESS.getSpheres().getOrDefault(dysonID.get(), new DysonSphereStructure());
        list.add(Component.translatable("gui.dysoncubeproject.dyson_information").withColor(DCPContent.CYAN_COLOR & 0xFFFFFF));
        list.add(Component.translatable("gui.dysoncubeproject.progress", new DecimalFormat().format(dyson.getProgress() * 100)).withStyle(ChatFormatting.WHITE));
        list.add(Component.translatable("gui.dysoncubeproject.power_gen", new DecimalFormat().format((long) dyson.getSolarPanels() * Config.POWER_PER_SAIL)).withStyle(ChatFormatting.WHITE));
        list.add(Component.translatable("gui.dysoncubeproject.power_con", new DecimalFormat().format(dyson.getLastConsumedPower())).withStyle(ChatFormatting.WHITE));
        list.add(Component.translatable("gui.dysoncubeproject.beams", new DecimalFormat().format(dyson.getBeams())).withStyle(ChatFormatting.WHITE));
        list.add(Component.translatable("gui.dysoncubeproject.sails", new DecimalFormat().format(dyson.getSolarPanels()), new DecimalFormat().format(dyson.getMaxSolarPanels())).withStyle(ChatFormatting.WHITE));
        if (dyson.getSolarPanels() >= dyson.getMaxSolarPanels() && dyson.getSolarPanels() < Config.MAX_SOLAR_PANELS) {
            list.add(Component.translatable("gui.dysoncubeproject.needs_more_beams").withStyle(ChatFormatting.RED));
        }
        return list;
    }
}
