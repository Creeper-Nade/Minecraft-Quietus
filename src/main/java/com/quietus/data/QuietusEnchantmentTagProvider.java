package com.quietus.data;

import com.quietus.enchantment.QuietusEnchantments;
import com.quietus.tags.QuietusTags;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.EnchantmentTagsProvider;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.world.item.enchantment.Enchantments;

import java.util.concurrent.CompletableFuture;

public class QuietusEnchantmentTagProvider extends EnchantmentTagsProvider {

    public QuietusEnchantmentTagProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider) {
        super(output, lookupProvider);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        this.tag(QuietusTags.Enchantments.ATTUNEMENT_ACUPUNCTURE_EXCLUSIVE)
                .add(QuietusEnchantments.ACUPUNCTURE)
                .add(QuietusEnchantments.ATTUNEMENT);

        this.tag(EnchantmentTags.RIPTIDE_EXCLUSIVE)
                .remove(Enchantments.LOYALTY, Enchantments.CHANNELING);

        this.tag(EnchantmentTags.NON_TREASURE)
                .add(QuietusEnchantments.IMPACT)
                .add(QuietusEnchantments.HEX)
                .add(QuietusEnchantments.ACUPUNCTURE)
                .add(QuietusEnchantments.ATTUNEMENT)
                .add(QuietusEnchantments.CONSERVATION)
                .add(QuietusEnchantments.ELONGATION)
                .add(QuietusEnchantments.RESILIENCE);
        this.tag(EnchantmentTags.TRADES_SWAMP_COMMON)
                .add(QuietusEnchantments.HEX);
        this.tag(EnchantmentTags.TRADES_SAVANNA_COMMON)
                .add(QuietusEnchantments.ACUPUNCTURE);
        this.tag(EnchantmentTags.TRADES_SNOW_COMMON)
                .add(QuietusEnchantments.IMPACT);
        this.tag(EnchantmentTags.TRADES_JUNGLE_COMMON)
                .add(QuietusEnchantments.CONSERVATION);
    }
}
