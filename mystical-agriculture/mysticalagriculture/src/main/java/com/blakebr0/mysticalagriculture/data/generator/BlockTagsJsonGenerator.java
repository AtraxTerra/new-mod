package com.blakebr0.mysticalagriculture.data.generator;

import com.blakebr0.mysticalagriculture.MysticalAgriculture;
import com.blakebr0.mysticalagriculture.api.MysticalAgricultureTags;
import com.blakebr0.mysticalagriculture.registry.CropRegistry;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.common.data.BlockTagsProvider;

import java.nio.file.Path;
import java.util.concurrent.CompletableFuture;

public class BlockTagsJsonGenerator extends BlockTagsProvider {
    private final PackOutput output;

    public BlockTagsJsonGenerator(PackOutput output, CompletableFuture<HolderLookup.Provider> lookup, String modId) {
        super(output, lookup, modId);
        this.output = output;
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        for (var crop : CropRegistry.getInstance().getCrops()) {
            this.tag(MysticalAgricultureTags.Blocks.CROPS).add(crop.getCropBlock().builtInRegistryHolder().key());
        }
    }

    @Override
    protected Path getPath(Identifier id) {
        return this.output.getOutputFolder().resolve("data/" + id.getNamespace() + "/tags/block/" + id.getPath() + ".json");
    }

    @Override
    public String getName() {
        return MysticalAgriculture.NAME +  " block tags generator";
    }
}
