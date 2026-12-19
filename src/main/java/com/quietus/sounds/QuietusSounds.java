package com.quietus.sounds;

import com.quietus.Quietus;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.item.JukeboxSong;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

public class QuietusSounds {
    public static final DeferredRegister<SoundEvent> SOUND_EVENTS =
            DeferredRegister.create(BuiltInRegistries.SOUND_EVENT, Quietus.MODID);

    public static final Holder<SoundEvent> Steve_UOH = SOUND_EVENTS.register(
            "steve_uoh",
            // Takes in the registry name
            SoundEvent::createVariableRangeEvent
    );
    public static final Holder<SoundEvent> PLAYER_FRAGMENT_HURT = SOUND_EVENTS.register(
            "player_fragment_hurt",
            SoundEvent::createVariableRangeEvent
    );
    public static final Holder<SoundEvent> PLAYER_FRAGMENT_AMBIENCE = SOUND_EVENTS.register(
            "player_fragment_ambience",
            SoundEvent::createVariableRangeEvent
    );
    public static final Holder<SoundEvent> PLAYER_FRAGMENT_ATTACK = SOUND_EVENTS.register(
            "player_fragment_attack",
            SoundEvent::createVariableRangeEvent
    );
    public static final Holder<SoundEvent> PLAYER_FRAGMENT_DEATH = SOUND_EVENTS.register(
            "player_fragment_death",
            SoundEvent::createVariableRangeEvent
    );
    public static final Holder<SoundEvent> PLAYER_FRAGMENT_PRE_SPAWN = SOUND_EVENTS.register(
            "player_fragment_pre_spawn",
            SoundEvent::createVariableRangeEvent
    );
    public static final Holder<SoundEvent> PLAYER_FRAGMENT_SPAWN = SOUND_EVENTS.register(
            "player_fragment_spawn",
            SoundEvent::createVariableRangeEvent
    );
    public static final Holder<SoundEvent> CHANT_SUCCEED = SOUND_EVENTS.register(
            "chant_succeed",
            SoundEvent::createVariableRangeEvent
    );
    public static final Holder<SoundEvent> CHANT_PERFECT = SOUND_EVENTS.register(
            "chant_perfect",
            SoundEvent::createVariableRangeEvent
    );

    public static void register(IEventBus eventBus) {
        SOUND_EVENTS.register(eventBus);
    }
}
