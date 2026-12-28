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

import java.awt.Rectangle;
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

    private static Component value(String value) {
        return Component.literal(value).withStyle(ChatFormatting.WHITE);
    }

    @Override
    public void drawForegroundLayer(GuiGraphicsExtractor guiGraphics, Screen screen, IAssetProvider iAssetProvider, int guiX, int guiY, int mouseX, int mouseY, float partialTicks) {

    }

    @Override
    public void drawBackgroundLayer(GuiGraphicsExtractor guiGraphics, Screen screen, IAssetProvider iAssetProvider, int guiX, int guiY, int mouseX, int mouseY, float partialTicks) {
        var font = Minecraft.getInstance().font;
        var lines = getInformationLines(true);
        Rectangle area = new Rectangle(this.getPosX() + guiX - 4, this.getPosY() + guiY - 4, 112, font.lineHeight * lines.size() + 4);
        guiGraphics.fill(area.x, area.y, area.x + area.width, area.y + area.height, 0xFF20262C);
        for (int y = 0; y < lines.size(); y++) {
            guiGraphics.text(font, lines.get(y), this.getPosX() + guiX, this.getPosY() + guiY + font.lineHeight * y, 0xFFFFFFFF, false);
        }

        AssetUtil.drawHorizontalLine(guiGraphics, area.x, area.x + area.width, area.y, DCPContent.CYAN_COLOR);
        AssetUtil.drawHorizontalLine(guiGraphics, area.x, area.x + area.width, area.y + area.height, DCPContent.CYAN_COLOR);
        AssetUtil.drawVerticalLine(guiGraphics, area.x, area.y, area.y + area.height, DCPContent.CYAN_COLOR);
        AssetUtil.drawVerticalLine(guiGraphics, area.x + area.width, area.y, area.y + area.height, DCPContent.CYAN_COLOR);


    }

    @Override
    public List<Component> getTooltipLines() {
        return getInformationLines(false);
    }

    private List<Component> getInformationLines(boolean compact) {
        var list = new ArrayList<Component>();
        var dyson = ClientDysonSphere.DYSON_SPHERE_PROGRESS.getSpheres().getOrDefault(dysonID.get(), new DysonSphereStructure());
        var format = new DecimalFormat();
        long powerGen = (long) dyson.getSolarPanels() * Config.POWER_PER_SAIL;
        String generation = compact ? NumberUtils.getFormatedBigNumber(powerGen) : format.format(powerGen);
        String consumption = compact ? NumberUtils.getFormatedBigNumber(dyson.getLastConsumedPower()) : format.format(dyson.getLastConsumedPower());
        String maxSails = compact ? NumberUtils.getFormatedBigNumber(dyson.getMaxSolarPanels()) : format.format(dyson.getMaxSolarPanels());
        var energyUnit = Component.literal("FE").withStyle(ChatFormatting.DARK_AQUA);
        list.add(Component.translatable("gui.dysoncubeproject.dyson_information").withStyle(ChatFormatting.GOLD));
        list.add(Component.translatable("gui.dysoncubeproject.progress", value(format.format(dyson.getProgress() * 100)), Component.literal("%").withStyle(ChatFormatting.DARK_AQUA)).withStyle(ChatFormatting.GOLD));
        list.add(Component.translatable("gui.dysoncubeproject.power_gen", value(generation), energyUnit).withStyle(ChatFormatting.GOLD));
        list.add(Component.translatable("gui.dysoncubeproject.power_con", value(consumption), energyUnit).withStyle(ChatFormatting.GOLD));
        list.add(Component.translatable("gui.dysoncubeproject.beams", value(format.format(dyson.getBeams()))).withStyle(ChatFormatting.GOLD));
        list.add(Component.translatable("gui.dysoncubeproject.sails", value(format.format(dyson.getSolarPanels())), value(maxSails)).withStyle(ChatFormatting.GOLD));
        if (dyson.getSolarPanels() >= dyson.getMaxSolarPanels() && dyson.getSolarPanels() < Config.MAX_SOLAR_PANELS) {
            list.add(Component.translatable("gui.dysoncubeproject.needs_more_beams").withStyle(ChatFormatting.RED));
        }
        return list;
    }
}
