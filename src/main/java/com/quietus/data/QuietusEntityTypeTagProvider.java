package com.quietus.data;

import com.quietus.Quietus;
import com.quietus.tags.QuietusTags;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.EntityTypeTagsProvider;
import net.minecraft.world.entity.EntityType;

import java.util.concurrent.CompletableFuture;

public class QuietusEntityTypeTagProvider extends EntityTypeTagsProvider {
    public QuietusEntityTypeTagProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider) {
        super(output, lookupProvider, Quietus.MODID);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        this.tag(QuietusTags.Entity.TRIDENT_PROJECTILES)
                .add(EntityType.TRIDENT);
    }
}
