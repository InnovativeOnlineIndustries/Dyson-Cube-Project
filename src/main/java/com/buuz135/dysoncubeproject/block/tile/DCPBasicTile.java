package com.buuz135.dysoncubeproject.block.tile;

import com.hrznstudio.titanium.block.BasicTileBlock;
import com.hrznstudio.titanium.block.tile.BasicTile;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public abstract class DCPBasicTile<T extends BasicTile<T>> extends BasicTile<T> {
    protected DCPBasicTile(BasicTileBlock<T> base, BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(base, type, pos, state);
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
