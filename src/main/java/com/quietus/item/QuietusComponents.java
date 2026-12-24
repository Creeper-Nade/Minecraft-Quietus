package com.quietus.item;

import java.util.function.Supplier;

import com.quietus.item.component.CanDecay;
import com.quietus.item.component.TridentHolderContents;
import com.quietus.item.component.UsesMana;

import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.Unit;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

import static com.quietus.Quietus.MODID;


public class QuietusComponents {
    public static final DeferredRegister.DataComponents REGISTRAR = DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, MODID);

    /**
     * Consumes mana
     * Operations: 
     *  0 -> addition
     *  1 -> addition of current mana value ratio
     *  2 -> addition of maximum mana ratio
     *  3 -> set to value
     */
    public static final Supplier<DataComponentType<UsesMana>> USES_MANA = REGISTRAR.registerComponentType("uses_mana", builder -> builder.persistent(UsesMana.CODEC).networkSynchronized(UsesMana.STREAM_CODEC));

    /**
     * Decays
     */
    public static final Supplier<DataComponentType<CanDecay>> CAN_DECAY = REGISTRAR.registerComponentType("can_decay", builder -> builder.persistent(CanDecay.CODEC).networkSynchronized(CanDecay.STREAM_CODEC));
    public static final Supplier<DataComponentType<Integer>> DECAY = REGISTRAR.registerComponentType("decay", builder -> builder.persistent(ExtraCodecs.NON_NEGATIVE_INT).networkSynchronized(ByteBufCodecs.VAR_INT));

    public static final Supplier<DataComponentType<Unit>> GRAPPLING_HOOK_CAST = REGISTRAR.registerComponentType(
            "grappling_hook_cast",
            builder -> builder.persistent(Unit.CODEC).networkSynchronized(Unit.STREAM_CODEC)
    );

    /** Marker that inserts a Quietus item legend into vanilla's component tooltip order. */
    public static final Supplier<DataComponentType<Unit>> ITEM_LEGEND = REGISTRAR.registerComponentType(
            "item_legend",
            builder -> builder.persistent(Unit.CODEC).networkSynchronized(Unit.STREAM_CODEC)
    );

    /** Marker applied to rustable equipment that prevents further oxidation. */
    public static final Supplier<DataComponentType<Unit>> WAXED = REGISTRAR.registerComponentType(
            "waxed",
            builder -> builder.persistent(Unit.CODEC).networkSynchronized(Unit.STREAM_CODEC)
    );

    /** Bonded trident state for {@code quietus:trident_holder}. */
    public static final Supplier<DataComponentType<TridentHolderContents>> TRIDENT_HOLDER_CONTENTS = REGISTRAR.registerComponentType(
            "trident_holder_contents",
            builder -> builder.persistent(TridentHolderContents.CODEC).networkSynchronized(TridentHolderContents.STREAM_CODEC)
    );




    public static void register(IEventBus eventBus)
    {
        REGISTRAR.register(eventBus);
    }
}
