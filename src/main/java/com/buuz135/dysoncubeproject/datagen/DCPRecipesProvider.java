package com.buuz135.dysoncubeproject.datagen;


import com.buuz135.dysoncubeproject.DCPContent;
import com.buuz135.dysoncubeproject.DysonCubeProject;
import com.hrznstudio.titanium.recipe.generator.TitaniumShapedRecipeBuilder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.component.DataComponentInitializers;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.RegistryDataLoader;
import net.minecraft.server.packs.PackLocationInfo;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.PathPackResources;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraft.server.packs.resources.MultiPackResourceManager;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.tags.TagLoader;
import net.minecraft.util.Util;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.common.Tags;

import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Stream;

public class DCPRecipesProvider extends RecipeProvider {

    public DCPRecipesProvider(HolderLookup.Provider registries, RecipeOutput output) {
        super(registries, output);
    }

    public static Runner runner(PackOutput packOutput, CompletableFuture<HolderLookup.Provider> registries, ResourceManager existingResources) {
        return new Runner(packOutput, registries) {
            @Override
            protected RecipeProvider createRecipeProvider(HolderLookup.Provider provider, RecipeOutput recipeOutput) {
                var location = new PackLocationInfo(DysonCubeProject.MODID, Component.empty(), PackSource.BUILT_IN, Optional.empty());
                var generatedPack = new PathPackResources(location, packOutput.getOutputFolder());
                var packs = Stream.concat(existingResources.listPacks(), Stream.of(generatedPack)).toList();
                var resources = new MultiPackResourceManager(PackType.SERVER_DATA, packs);
                var staticRegistries = RegistryAccess.fromRegistryOfRegistries(BuiltInRegistries.REGISTRY);
                var tags = TagLoader.loadTagsForExistingRegistries(resources, staticRegistries);
                tags.forEach(Registry.PendingTags::apply);
                var registryData = RegistryDataLoader.load(resources, staticRegistries.listRegistries().toList(),
                        RegistryDataLoader.WORLDGEN_REGISTRIES, Util.backgroundExecutor(), tags).join();
                var componentsContext = HolderLookup.Provider.create(Stream.concat(staticRegistries.listRegistries(), registryData.listRegistries()));
                BuiltInRegistries.DATA_COMPONENT_INITIALIZERS.build(componentsContext)
                        .forEach(DataComponentInitializers.PendingComponents::apply);
                return new DCPRecipesProvider(provider, recipeOutput);
            }

            @Override
            public String getName() {
                return "Dyson Cube Project recipes";
            }
        };
    }

    @Override
    public void buildRecipes() {
        var consumer = this.output;
        TitaniumShapedRecipeBuilder.shapedRecipe(DCPContent.Blocks.EM_RAILEJECTOR_CONTROLLER.block().get())
                .pattern("DRB")
                .pattern("RCB")
                .pattern("SSS")
                .define('D', Tags.Items.GEMS_DIAMOND)
                .define('R', Tags.Items.DUSTS_REDSTONE)
                .define('B', DCPContent.Items.BEAM.get())
                .define('C', Tags.Items.STORAGE_BLOCKS_COPPER)
                .define('S', Items.SMOOTH_STONE_SLAB)
                .save(consumer);
        TitaniumShapedRecipeBuilder.shapedRecipe(DCPContent.Items.SOLAR_SAIL.get())
                .pattern("GCG")
                .pattern("GCG")
                .pattern("LCL")
                .define('G', Tags.Items.GLASS_PANES_COLORLESS)
                .define('C', Tags.Items.INGOTS_COPPER)
                .define('L', Tags.Items.GEMS_LAPIS)
                .save(consumer);
        TitaniumShapedRecipeBuilder.shapedRecipe(DCPContent.Items.SOLAR_SAIL_PACKAGE.get())
                .pattern("GGG")
                .pattern("GIG")
                .pattern("GGG")
                .define('G', DCPContent.Items.SOLAR_SAIL.get())
                .define('I', Tags.Items.STORAGE_BLOCKS_IRON)
                .save(consumer);
        TitaniumShapedRecipeBuilder.shapedRecipe(DCPContent.Items.BEAM.get(), 2)
                .pattern("NIN")
                .pattern("BIB")
                .pattern("NIN")
                .define('N', Tags.Items.NUGGETS_IRON)
                .define('I', Tags.Items.STORAGE_BLOCKS_IRON)
                .define('B', Items.IRON_BARS)
                .save(consumer);
        TitaniumShapedRecipeBuilder.shapedRecipe(DCPContent.Items.BEAM_PACKAGE.get())
                .pattern(" G ")
                .pattern("GIG")
                .pattern(" G ")
                .define('G', DCPContent.Items.BEAM.get())
                .define('I', Tags.Items.STORAGE_BLOCKS_COPPER)
                .save(consumer);
        TitaniumShapedRecipeBuilder.shapedRecipe(DCPContent.Blocks.RAY_RECEIVER_CONTROLLER.asItem())
                .pattern("SSS")
                .pattern("NBN")
                .pattern("III")
                .define('S', DCPContent.Items.SOLAR_SAIL.get())
                .define('N', Items.SMOOTH_STONE_SLAB)
                .define('I', Tags.Items.STORAGE_BLOCKS_IRON)
                .define('B', DCPContent.Items.BEAM.get())
                .save(consumer);
    }
}
