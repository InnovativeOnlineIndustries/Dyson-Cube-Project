package com.buuz135.dysoncubeproject.datagen;

import com.buuz135.dysoncubeproject.DCPContent;
import com.buuz135.dysoncubeproject.DysonCubeProject;
import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.data.models.ModelProvider;
import net.minecraft.client.data.models.blockstates.MultiVariantGenerator;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.PackOutput;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

import java.util.stream.Stream;

public class DCPBlockstateProvider extends ModelProvider {
    public DCPBlockstateProvider(PackOutput output) {
        super(output, DysonCubeProject.MODID);
    }

    private Stream<Block> blocks() {
        return Stream.of(DCPContent.Blocks.MULTIBLOCK_STRUCTURE.getBlock(),
                DCPContent.Blocks.EM_RAILEJECTOR_CONTROLLER.getBlock(), DCPContent.Blocks.RAY_RECEIVER_CONTROLLER.getBlock());
    }

    @Override
    protected Stream<? extends Holder<Block>> getKnownBlocks() {
        return blocks().map(Block::builtInRegistryHolder);
    }

    @Override
    protected Stream<? extends Holder<Item>> getKnownItems() {
        return Stream.empty();
    }

    @Override
    protected void registerModels(BlockModelGenerators blockModels, ItemModelGenerators itemModels) {
        blocks().forEach(block -> blockModels.blockStateOutput.accept(MultiVariantGenerator.dispatch(block,
                BlockModelGenerators.plainVariant(BuiltInRegistries.BLOCK.getKey(block).withPrefix("block/")))));
    }
}
