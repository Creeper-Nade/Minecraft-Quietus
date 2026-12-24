package com.quietus.entity;

import net.minecraft.core.Holder;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.enchantment.ItemEnchantments;

/** Duck interface implemented by {@code ThrownTridentMixin} and shared Channeling check helper. */
public interface ChannelingTridentAccess {
    boolean quietus$isChannelingInFlight();

    static boolean hasChanneling(ItemStack stack) {
        ItemEnchantments enchantments = stack.getTagEnchantments();
        for (Holder<Enchantment> holder : enchantments.keySet()) {
            if (holder.is(Enchantments.CHANNELING) && enchantments.getLevel(holder) > 0) {
                return true;
            }
        }
        return false;
    }
}
