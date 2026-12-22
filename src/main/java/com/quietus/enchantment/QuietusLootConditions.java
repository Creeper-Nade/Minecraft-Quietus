package com.quietus.enchantment;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import static com.quietus.Quietus.MODID;

public final class QuietusLootConditions {
    public static final DeferredRegister<MapCodec<? extends LootItemCondition>> LOOT_CONDITION_TYPES =
            DeferredRegister.create(Registries.LOOT_CONDITION_TYPE, MODID);

    public static final DeferredHolder<MapCodec<? extends LootItemCondition>, MapCodec<ImpalingWetStateCondition>> IMPALING_WET_STATE =
            LOOT_CONDITION_TYPES.register("impaling_wet_state", () -> ImpalingWetStateCondition.MAP_CODEC);

    public static final DeferredHolder<MapCodec<? extends LootItemCondition>, MapCodec<ChannelingCanSeeSkyCondition>> CHANNELING_CAN_SEE_SKY =
            LOOT_CONDITION_TYPES.register("channeling_can_see_sky", () -> ChannelingCanSeeSkyCondition.MAP_CODEC);

    private QuietusLootConditions() {
    }

    public static void register(IEventBus eventBus) {
        LOOT_CONDITION_TYPES.register(eventBus);
    }
}
