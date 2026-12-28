package com.buuz135.dysoncubeproject.item;

import com.buuz135.dysoncubeproject.DCPAttachments;
import com.hrznstudio.titanium.tab.TitaniumTab;
import net.minecraft.world.item.Item;

public class DysonComponentItem extends Item {

    public DysonComponentItem(Properties properties, int solarSail, int beam, TitaniumTab tab) {
        super(properties.component(DCPAttachments.SOLAR_SAIL, solarSail).component(DCPAttachments.BEAM, beam));
        tab.getTabList().add(this);
    }

}
