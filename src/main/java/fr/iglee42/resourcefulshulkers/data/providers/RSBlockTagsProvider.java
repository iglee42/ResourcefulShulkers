package fr.iglee42.resourcefulshulkers.data.providers;

import fr.iglee42.resourcefulshulkers.RSIds;
import fr.iglee42.resourcefulshulkers.registries.RSBlocks;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.tags.BlockTags;
import net.minecraftforge.common.data.BlockTagsProvider;
import net.minecraftforge.common.data.ExistingFileHelper;

import java.util.concurrent.CompletableFuture;

public class RSBlockTagsProvider extends BlockTagsProvider {
    public RSBlockTagsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider, ExistingFileHelper helper) {
        super(output, lookupProvider, RSIds.MODID, helper);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        tag(BlockTags.MINEABLE_WITH_PICKAXE)
                .add(
                        RSBlocks.SHULKER_ABSORBER.get(),
                        RSBlocks.SHULKER_INFUSER.get(),
                        RSBlocks.SHULKER_PEDESTAL.get(),
                        RSBlocks.PURPUR_TARGET.get(),
                        RSBlocks.TRAINER.get(),
                        RSBlocks.END_CITY.get(),
                        RSBlocks.END_CITY_TIER_2.get(),
                        RSBlocks.STRUCTURE.get()
                );
    }
}
