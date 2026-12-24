package com.quietus.tags;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.block.Block;

import static com.quietus.Quietus.MODID;

public class QuietusTags {
    public static class Blocks {
        public static final TagKey<Block> SPELUNKABLE_ORES = createTag("spelunkable_ores");
        /*public static final TagKey<Block> SPELUNKABLE_ORES = TagKey.create(
                // The registry key. The type of the registry must match the generic type of the tag.
                Registries.BLOCK,
                // The location of the tag. This example will put our tag at data/examplemod/tags/blocks/example_tag.json.
                Identifier.fromNamespaceAndPath(MODID, "spelunkable_ores")
        );*/

        private static TagKey<Block> createTag(String name) {
            return BlockTags.create(Identifier.fromNamespaceAndPath(MODID, name));
        }
    }

    public static class Items {
        //this tag is for pure mage-class weapon
        public static final TagKey<Item> MAGIC_WEAPONS = createTag("magic_weapons");
        //this tag is for all weapon that fires custom projectile, which has crit chance (e.g. sword that fires projectile)
        public static final TagKey<Item> PROJECTILE_FIRING_WEAPON = createTag("projectile_firing_weapon");
        //this tag is for any item that consumes mana (e.g. healing wand)
        public static final TagKey<Item> MAGIC_ENCHANTABLE = createTag("magic_enchantable");
        // All grappling hook variants belong here so they share enchantment compatibility.
        public static final TagKey<Item> GRAPPLING_HOOK = createTag("grappling_hook");
        // Extensible allow-list for items that may be stored in the Curios ammo slot.
        public static final TagKey<Item> RANGED_WEAPON_AMMO = createTag("ranged_weapon_ammo");
        public static final TagKey<Item> AMETHYST_UPGRADE_HELMET_BASES = createTag("amethyst_upgrade_helmet_bases");
        public static final TagKey<Item> AMETHYST_UPGRADE_CHESTPLATE_BASES = createTag("amethyst_upgrade_chestplate_bases");
        public static final TagKey<Item> AMETHYST_UPGRADE_LEGGINGS_BASES = createTag("amethyst_upgrade_leggings_bases");
        public static final TagKey<Item> AMETHYST_UPGRADE_BOOTS_BASES = createTag("amethyst_upgrade_boots_bases");
        // All projectile weapons (bows, crossbows, and Quietus ranged/magic projectile weapons)
        public static final TagKey<Item> PROJECTILE_WEAPONS = createTag("projectile_weapons");
        // Items that accept Knockback without pulling in other #minecraft:enchantable/melee_weapon enchantments.
        public static final TagKey<Item> KNOCKBACK_ENCHANTABLE = createTag("enchantable/knockback");
        // Items accepted by the trident holder and intercepted on pickup.
        public static final TagKey<Item> TRIDENTS = createTag("tridents");

        private static TagKey<Item> createTag(String name) {
            return ItemTags.create(Identifier.fromNamespaceAndPath(MODID, name));
        }
    }

    public static class Entity{
        public static final TagKey<EntityType<?>> MAGIC_PROJECTILE= createTag("magic_projectile");
        public static final TagKey<EntityType<?>> BOSS_MONSTER= createTag("boss_monster");
        public static final TagKey<EntityType<?>> IMMUNE_PROJECTILE_FROM_MOB= createTag("immune_projectile_from_mob");
        public static final TagKey<EntityType<?>> TRIDENT_PROJECTILES = createTag("trident_projectiles");

        private static TagKey<EntityType<?>> createTag(String name) {
            return TagKey.create(Registries.ENTITY_TYPE, Identifier.fromNamespaceAndPath(MODID, name));
        }
    }

    public static class Enchantments {
        public static final TagKey<Enchantment> ATTUNEMENT_ACUPUNCTURE_EXCLUSIVE =
                TagKey.create(Registries.ENCHANTMENT,
                        Identifier.fromNamespaceAndPath(MODID, "attunement_acupuncture_exclusive"));
    }

    public static class DamageTypes {
        public static final TagKey<DamageType> BUFFABLE_MAGIC = createTag("buffable_magic");

        private static TagKey<DamageType> createTag(String name) {
            return TagKey.create(Registries.DAMAGE_TYPE, Identifier.fromNamespaceAndPath(MODID, name));
        }
    }

    public static class MobEffects {
        public static final TagKey<MobEffect> DEBUFFS = createTag("debuffs");

        private static TagKey<MobEffect> createTag(String name) {
            return TagKey.create(Registries.MOB_EFFECT, Identifier.fromNamespaceAndPath(MODID, name));
        }
    }
}
