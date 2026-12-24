package com.quietus.item;

import com.quietus.entity.projectiles.QuietusProjectiles;
import com.quietus.item.tool.*;
import com.quietus.magic.MagicChantingPattern;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Unit;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ProjectileWeaponItem;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

import static com.quietus.Quietus.MODID;
import static com.quietus.block.QuietusBlocks.EXAMPLE_BLOCK;

import com.quietus.item.component.UsesMana;
import com.quietus.item.equipment.AmethystArmorItem;
import com.quietus.item.equipment.QuietusArmorMaterials;

import java.util.List;


public class QuietusItems {


    public static void init() {
        QuietusFoods.init();
        QuietusConsumables.init();
    }

    /** Attribute modifier identifiers shared by Quietus item properties. */
    public static final Identifier BASE_MAX_MANA_ID = Identifier.fromNamespaceAndPath(MODID, "base_max_mana");
    public static final Identifier BASE_MANA_REGEN_BONUS_ID = Identifier.fromNamespaceAndPath(MODID, "base_mana_regen_bonus");

    // Create a Deferred Register to hold Items which will all be registered under the "quietus" namespace
    public static final DeferredRegister.Items REGISTRAR = DeferredRegister.createItems(MODID);
    
    //#region Materials
    public static final DeferredItem<Item> AMETHYST_RESONATOR = REGISTRAR.registerItem("amethyst_resonator", Item::new);
    public static final DeferredItem<AmethystUpgradeSmithingTemplateItem> AMETHYST_UPGRADE_SMITHING_TEMPLATE =
            REGISTRAR.registerItem(
                    "amethyst_upgrade_smithing_template",
                    AmethystUpgradeSmithingTemplateItem::new,
                    () -> new Item.Properties().rarity(Rarity.UNCOMMON)
            );
    public static final DeferredItem<Item> IRON_ROD = REGISTRAR.registerItem("iron_rod", Item::new);
    public static final DeferredItem<Item> VOID_ORRERY = REGISTRAR.registerItem(
            "void_orrery", VoidOrreryItem::new, () -> new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON));
    public static final DeferredItem<BlockItem> EXAMPLE_BLOCK_ITEM = REGISTRAR.registerSimpleBlockItem("example_block", EXAMPLE_BLOCK);
    public static final DeferredItem<Item> EXAMPLE_ITEM = REGISTRAR.registerSimpleItem("example_item", () ->new Item.Properties().food(new FoodProperties.Builder()
            .alwaysEdible().nutrition(1).saturationModifier(2f).build()));
    //#endregion

    //#region FOODS
    public static final DeferredItem<Item> MOLD = REGISTRAR.registerItem("mold", Item::new, () ->new Item.Properties().food(QuietusFoods.MOLD, QuietusConsumables.MOLD));
    public static final DeferredItem<Item> BLUE_BERRIES = REGISTRAR.registerItem("blue_berries", Item::new,
            () -> new QuietusItemProperties().canDecay(192, MOLD).food(QuietusFoods.BLUE_BERRIES));
    public static final DeferredItem<Item> MOLD_BUCKET = REGISTRAR.registerItem("mold_bucket", Item::new, () ->new Item.Properties().craftRemainder(Items.BUCKET).usingConvertsTo(Items.BUCKET).food(QuietusFoods.MOLD_BUCKET, QuietusConsumables.MOLD_BUCKET).stacksTo(1));
    public static final DeferredItem<Item> MOLD_BOWL = REGISTRAR.registerItem("mold_bowl", Item::new, () ->new Item.Properties().craftRemainder(Items.BOWL).usingConvertsTo(Items.BOWL).food(QuietusFoods.MOLD_BOWL, QuietusConsumables.MOLD_BOWL).stacksTo(16));
    public static final DeferredItem<Item> MOLD_BOTTLE = REGISTRAR.registerItem("mold_bottle", Item::new, () ->new Item.Properties().craftRemainder(Items.GLASS_BOTTLE).usingConvertsTo(Items.GLASS_BOTTLE).food(QuietusFoods.MOLD_BOTTLE, QuietusConsumables.MOLD_BOTTLE).stacksTo(16));
    public static final DeferredItem<Item> YOGHURT_BUCKET = REGISTRAR.registerItem("yoghurt_bucket", properties -> new Item(new QuietusItemProperties().canDecay(192, MOLD_BUCKET).craftRemainder(Items.BUCKET).usingConvertsTo(Items.BUCKET).food(QuietusFoods.YOGHURT_BUCKET, QuietusConsumables.YOGHURT_BUCKET).stacksTo(1).setId(ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(MODID, "yoghurt_bucket")))));
    public static final DeferredItem<Item> CHEESE_BUCKET = REGISTRAR.registerItem("cheese_bucket", properties -> new Item(new QuietusItemProperties().canDecay(192, MOLD_BUCKET).craftRemainder(Items.BUCKET).usingConvertsTo(Items.BUCKET).food(QuietusFoods.CHEESE_BUCKET, QuietusConsumables.CHEESE_BUCKET).stacksTo(1).setId(ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(MODID, "cheese_bucket")))));
    //#endregion

    //#region EQUIPMENTS
        /**
         * Note: (as of Neoforge 21.5.75)
         * handling ArmorMaterials as argument within properties of items in register seems to cause java.lang.ExceptionInInitializerError. 
         * Instead, modify the second argument (the item creation factory) for item (instead of Item::new) and put the property with desired ArmorMaterial as argument, and add otherwise properties in the third argument class Item.Properties.
         */
        // copper armor & variants<-((normal),exposed,weathered,oxidized)
        public static final DeferredItem<Item> EXPOSED_COPPER_BOOTS = registerCopperArmor("exposed_copper_boots", WeatheringCopperItems.WeatherState.EXPOSED, QuietusArmorMaterials.EXPOSED_COPPER, ArmorType.BOOTS);
        public static final DeferredItem<Item> EXPOSED_COPPER_LEGGINGS = registerCopperArmor("exposed_copper_leggings", WeatheringCopperItems.WeatherState.EXPOSED, QuietusArmorMaterials.EXPOSED_COPPER, ArmorType.LEGGINGS);
        public static final DeferredItem<Item> EXPOSED_COPPER_CHESTPLATE = registerCopperArmor("exposed_copper_chestplate", WeatheringCopperItems.WeatherState.EXPOSED, QuietusArmorMaterials.EXPOSED_COPPER, ArmorType.CHESTPLATE);
        public static final DeferredItem<Item> EXPOSED_COPPER_HELMET = registerCopperArmor("exposed_copper_helmet", WeatheringCopperItems.WeatherState.EXPOSED, QuietusArmorMaterials.EXPOSED_COPPER, ArmorType.HELMET);
        public static final DeferredItem<Item> WEATHERED_COPPER_BOOTS = registerCopperArmor("weathered_copper_boots", WeatheringCopperItems.WeatherState.WEATHERED, QuietusArmorMaterials.WEATHERED_COPPER, ArmorType.BOOTS);
        public static final DeferredItem<Item> WEATHERED_COPPER_LEGGINGS = registerCopperArmor("weathered_copper_leggings", WeatheringCopperItems.WeatherState.WEATHERED, QuietusArmorMaterials.WEATHERED_COPPER, ArmorType.LEGGINGS);
        public static final DeferredItem<Item> WEATHERED_COPPER_CHESTPLATE = registerCopperArmor("weathered_copper_chestplate", WeatheringCopperItems.WeatherState.WEATHERED, QuietusArmorMaterials.WEATHERED_COPPER, ArmorType.CHESTPLATE);
        public static final DeferredItem<Item> WEATHERED_COPPER_HELMET = registerCopperArmor("weathered_copper_helmet", WeatheringCopperItems.WeatherState.WEATHERED, QuietusArmorMaterials.WEATHERED_COPPER, ArmorType.HELMET);
        public static final DeferredItem<Item> OXIDIZED_COPPER_BOOTS = registerCopperArmor("oxidized_copper_boots", WeatheringCopperItems.WeatherState.OXIDIZED, QuietusArmorMaterials.OXIDIZED_COPPER, ArmorType.BOOTS);
        public static final DeferredItem<Item> OXIDIZED_COPPER_LEGGINGS = registerCopperArmor("oxidized_copper_leggings", WeatheringCopperItems.WeatherState.OXIDIZED, QuietusArmorMaterials.OXIDIZED_COPPER, ArmorType.LEGGINGS);
        public static final DeferredItem<Item> OXIDIZED_COPPER_CHESTPLATE = registerCopperArmor("oxidized_copper_chestplate", WeatheringCopperItems.WeatherState.OXIDIZED, QuietusArmorMaterials.OXIDIZED_COPPER, ArmorType.CHESTPLATE);
        public static final DeferredItem<Item> OXIDIZED_COPPER_HELMET = registerCopperArmor("oxidized_copper_helmet", WeatheringCopperItems.WeatherState.OXIDIZED, QuietusArmorMaterials.OXIDIZED_COPPER, ArmorType.HELMET);
        private static DeferredItem<Item> registerCopperArmor(String name, WeatheringCopperItems.WeatherState weatherState, ArmorMaterial armorMaterial, ArmorType armorType) {
            return REGISTRAR.registerItem(name, properties -> new WeatheringCopperItem(weatherState, new Item.Properties().humanoidArmor(armorMaterial, armorType).repairable(Items.COPPER_INGOT).setId(ResourceKey.create(Registries.ITEM, properties.effectiveModel()))));
        }
        // iron armor & variants<-(exposed,weathered,oxidized)
        public static final DeferredItem<Item> EXPOSED_IRON_BOOTS = registerIronArmor("exposed_iron_boots", WeatheringIronItems.WeatherState.EXPOSED, QuietusArmorMaterials.EXPOSED_IRON, ArmorType.BOOTS);
        public static final DeferredItem<Item> EXPOSED_IRON_LEGGINGS = registerIronArmor("exposed_iron_leggings", WeatheringIronItems.WeatherState.EXPOSED, QuietusArmorMaterials.EXPOSED_IRON, ArmorType.LEGGINGS);
        public static final DeferredItem<Item> EXPOSED_IRON_CHESTPLATE = registerIronArmor("exposed_iron_chestplate", WeatheringIronItems.WeatherState.EXPOSED, QuietusArmorMaterials.EXPOSED_IRON, ArmorType.CHESTPLATE);
        public static final DeferredItem<Item> EXPOSED_IRON_HELMET = registerIronArmor("exposed_iron_helmet", WeatheringIronItems.WeatherState.EXPOSED, QuietusArmorMaterials.EXPOSED_IRON, ArmorType.HELMET);
        public static final DeferredItem<Item> WEATHERED_IRON_BOOTS = registerIronArmor("weathered_iron_boots", WeatheringIronItems.WeatherState.WEATHERED, QuietusArmorMaterials.WEATHERED_IRON, ArmorType.BOOTS);
        public static final DeferredItem<Item> WEATHERED_IRON_LEGGINGS = registerIronArmor("weathered_iron_leggings", WeatheringIronItems.WeatherState.WEATHERED, QuietusArmorMaterials.WEATHERED_IRON, ArmorType.LEGGINGS);
        public static final DeferredItem<Item> WEATHERED_IRON_CHESTPLATE = registerIronArmor("weathered_iron_chestplate", WeatheringIronItems.WeatherState.WEATHERED, QuietusArmorMaterials.WEATHERED_IRON, ArmorType.CHESTPLATE);
        public static final DeferredItem<Item> WEATHERED_IRON_HELMET = registerIronArmor("weathered_iron_helmet", WeatheringIronItems.WeatherState.WEATHERED, QuietusArmorMaterials.WEATHERED_IRON, ArmorType.HELMET);
        public static final DeferredItem<Item> OXIDIZED_IRON_BOOTS = registerIronArmor("oxidized_iron_boots", WeatheringIronItems.WeatherState.OXIDIZED, QuietusArmorMaterials.OXIDIZED_IRON, ArmorType.BOOTS);
        public static final DeferredItem<Item> OXIDIZED_IRON_LEGGINGS = registerIronArmor("oxidized_iron_leggings", WeatheringIronItems.WeatherState.OXIDIZED, QuietusArmorMaterials.OXIDIZED_IRON, ArmorType.LEGGINGS);
        public static final DeferredItem<Item> OXIDIZED_IRON_CHESTPLATE = registerIronArmor("oxidized_iron_chestplate", WeatheringIronItems.WeatherState.OXIDIZED, QuietusArmorMaterials.OXIDIZED_IRON, ArmorType.CHESTPLATE);
        public static final DeferredItem<Item> OXIDIZED_IRON_HELMET = registerIronArmor("oxidized_iron_helmet", WeatheringIronItems.WeatherState.OXIDIZED, QuietusArmorMaterials.OXIDIZED_IRON, ArmorType.HELMET);
        private static DeferredItem<Item> registerIronArmor(String name, WeatheringIronItems.WeatherState weatherState, ArmorMaterial armorMaterial, ArmorType armorType) {
            return REGISTRAR.registerItem(name, properties -> new WeatheringIronItem(weatherState, new Item.Properties().humanoidArmor(armorMaterial, armorType).repairable(Items.IRON_INGOT).setId(ResourceKey.create(Registries.ITEM, properties.effectiveModel()))));
        }
        // amethyst armor
        public static final DeferredItem<Item> AMETHYST_BOOTS = REGISTRAR.registerItem("amethyst_boots", properties ->
                new AmethystArmorItem(new QuietusItemProperties().quietusHumanoidArmor(QuietusArmorMaterials.AMETHYST, ArmorType.BOOTS).repairable(Items.AMETHYST_SHARD).component(QuietusComponents.ITEM_LEGEND.get(), Unit.INSTANCE).setId(ResourceKey.create(Registries.ITEM, properties.effectiveModel()))),
                () -> new Item.Properties());
        public static final DeferredItem<Item> AMETHYST_LEGGINGS = REGISTRAR.registerItem("amethyst_leggings", properties ->
                new AmethystArmorItem(new QuietusItemProperties().quietusHumanoidArmor(QuietusArmorMaterials.AMETHYST, ArmorType.LEGGINGS).repairable(Items.AMETHYST_SHARD).component(QuietusComponents.ITEM_LEGEND.get(), Unit.INSTANCE).setId(ResourceKey.create(Registries.ITEM, properties.effectiveModel()))),
                () -> new Item.Properties());
        public static final DeferredItem<Item> AMETHYST_CHESTPLATE = REGISTRAR.registerItem("amethyst_chestplate", properties ->
                new AmethystArmorItem(new QuietusItemProperties().quietusHumanoidArmor(QuietusArmorMaterials.AMETHYST, ArmorType.CHESTPLATE).repairable(Items.AMETHYST_SHARD).component(QuietusComponents.ITEM_LEGEND.get(), Unit.INSTANCE).setId(ResourceKey.create(Registries.ITEM, properties.effectiveModel()))),
                () -> new Item.Properties());
        public static final DeferredItem<Item> AMETHYST_HELMET = REGISTRAR.registerItem("amethyst_helmet", properties ->
                new AmethystArmorItem(new QuietusItemProperties().quietusHumanoidArmor(QuietusArmorMaterials.AMETHYST, ArmorType.HELMET).repairable(Items.AMETHYST_SHARD).component(QuietusComponents.ITEM_LEGEND.get(), Unit.INSTANCE).setId(ResourceKey.create(Registries.ITEM, properties.effectiveModel()))),
                () -> new Item.Properties());
    
    //#endregion

    //#region WEAPONS & TOOLS
        public static final DeferredItem<Item> TRIBOW = REGISTRAR.registerItem("tribow", AmmoProjectileWeaponItem::new, () ->new QuietusItemProperties()
            .weaponProperty( 
                3,
                (xRot,index,random)-> xRot + (index-0.5f)*8.0f*(random.nextFloat()-0.5f), 
                (yRot,index,random)-> yRot + index*12.0f*(random.nextFloat()-0.5f),
                3.0f,
                1.5f,
                ProjectileWeaponItem.ARROW_ONLY,
                -1,
                20,
                16
            )
            .addProjectileCritChance(AmmoProjectileWeaponItem.MAPKEY_PROJECTILE_DEFAULT_CRITCHANCE,0.2)
            .durability(384)
            .enchantable(1)
        );
        public static final DeferredItem<Item> INFINIBOW = REGISTRAR.registerItem("infinibow", AmmoProjectileWeaponItem::new, () ->new QuietusItemProperties()
            .weaponProperty(
                50,
                (xRot,index,random)-> xRot + (index-1)*5.0f*(random.nextFloat()-0.5f), 
                (yRot,index,random)-> yRot + index*15.0f*(random.nextFloat()-0.5f),
                3.0f,
                1.5f,
                ProjectileWeaponItem.ARROW_ONLY,
                -1,
                30,
                16
            )
            .addProjectileCritChance(AmmoProjectileWeaponItem.MAPKEY_PROJECTILE_DEFAULT_CRITCHANCE,0.2)
            .durability(384)
            .enchantable(1)
        );
        public static final DeferredItem<Item> PULLBOW = REGISTRAR.registerItem("pullbow", AmmoProjectileWeaponItem::new, () ->new QuietusItemProperties()
            .weaponProperty( 
                3,
                (xRot,index,random)-> xRot + (index-1)*5.0f*(random.nextFloat()-0.5f), 
                (yRot,index,random)-> yRot + index*15.0f*(random.nextFloat()-0.5f),
                3.0f,
                1.5f,
                ProjectileWeaponItem.ARROW_ONLY,
                10,
                -1,
                16
            )
            .addProjectileCritChance(AmmoProjectileWeaponItem.MAPKEY_PROJECTILE_DEFAULT_CRITCHANCE,0.2)
            .durability(384)
            .enchantable(1)
        );
        public static final DeferredItem<Item> INSTABOW = REGISTRAR.registerItem("instabow", AmmoProjectileWeaponItem::new, () ->new QuietusItemProperties()
            .weaponProperty( 
                3,
                (xRot,index,random)-> xRot + (index-1)*5.0f*(random.nextFloat()-0.5f), 
                (yRot,index,random)-> yRot + index*15.0f*(random.nextFloat()-0.5f),
                3.0f,
                1.5f,
                ProjectileWeaponItem.ARROW_ONLY,
                0,
                -1,
                16
            )
            .addProjectileCritChance(AmmoProjectileWeaponItem.MAPKEY_PROJECTILE_DEFAULT_CRITCHANCE,0.2)
            .durability(384)
            .enchantable(1)
        );
        
        public static final DeferredItem<MagicChantingWeaponItem> AMETHYST_STAFF =
            REGISTRAR.register("amethyst_staff", () -> new MagicChantingWeaponItem(
                    new QuietusItemProperties()
                        .addProjectile(0, 6.0f, 0.1d, (damage)->(float)(damage*1.5d), 0.4f, 200, QuietusProjectiles.AMETHYST_PROJECTILE.get())
                        .addSound(QuietusProjectileWeaponItem.MAPKEY_SOUND_PLAYER_SHOOT, SoundEvents.AMETHYST_CLUSTER_HIT, SoundSource.PLAYERS)
                        .manaUse(5, UsesMana.Operation.ADD_VALUE, 0)
                        .weaponProperty(
                            1,
                            (xRot,index,random)-> xRot, 
                            (yRot,index,random)-> yRot,
                            2.0f,
                            0.5f,
                            (itemstack)-> true,
                            0,
                            -1,
                            20
                        )
                        .durability(384)
                            .enchantable(2).repairable(Items.AMETHYST_SHARD)
                        .component(QuietusComponents.ITEM_LEGEND.get(), Unit.INSTANCE)
                        .useItemDescriptionPrefix().setId(ResourceKey.create(Registries.ITEM, Identifier.parse("quietus:amethyst_staff"))).stacksTo(1).useCooldown(0.75F),
                        new MagicChantingPattern(
                                12,     // pointer duration in ticks
                                List.of(0.75F), // centers: 0 = left, 0.5 = top, 1 = right
                                0.25F,  // timing window radius
                                0.50F,  // chance that a checkpoint requires left-click
                                0.08F,  // maximum random position offset
                                0.02F   // minimum empty space between checkpoint edges
                        )));
        public static final DeferredItem<QuietusProjectileWeaponItem> WEIRD_AMETHYST_STAFF =
            REGISTRAR.register("weird_amethyst_staff", () -> new QuietusProjectileWeaponItem(
                    new QuietusItemProperties()
                        .addProjectile(0, 5.0f, 0.05d, (damage)->(float)(damage*1.5d), 0.4f, 200, QuietusProjectiles.AMETHYST_PROJECTILE.get())
                        .addSound(QuietusProjectileWeaponItem.MAPKEY_SOUND_PLAYER_SHOOT, SoundEvents.AMETHYST_CLUSTER_HIT, SoundSource.PLAYERS)
                        .manaUse(5, UsesMana.Operation.ADD_VALUE, 0)
                        .weaponProperty(
                            1,
                            (xRot,index,random)-> xRot, 
                            (yRot,index,random)-> yRot,
                            1.4f,
                            0.5f,
                            (itemstack)-> true,
                            10,
                            -1,
                            16
                        )
                        .durability(384)
                        .useItemDescriptionPrefix().setId(ResourceKey.create(Registries.ITEM, Identifier.parse("quietus:weird_amethyst_staff"))).stacksTo(1).useCooldown(0.75f))
                    );
        public static final DeferredItem<GrapplingHookItem> CHAIN_GRAPPLING_HOOK = REGISTRAR.register("chain_grappling_hook", () -> new GrapplingHookItem(
                new QuietusItemProperties()
                        .addProjectile(0, 0.0F, 0.0D, (damage) -> damage, 0.0F, Integer.MAX_VALUE, QuietusProjectiles.CHAIN_GRAPPLING_HOOK_PROJECTILE.get())
                        .grapplingHook(
                                1.0F,    // maxRange
                                0.5F,      // pullStrength
                                0.99F,     // frictionMultiplier
                                3.0F,
                                15.0F
                        )
                        .weaponProperty(
                                1,
                                (xRot,index,random)-> xRot,
                                (yRot,index,random)-> yRot,
                                2.0f,
                                0f,
                                (itemstack)-> true,
                                0,
                                -1,
                                10
                        )
                        .addSound(QuietusProjectileWeaponItem.MAPKEY_SOUND_PLAYER_SHOOT, SoundEvents.FISHING_BOBBER_THROW, SoundSource.NEUTRAL,1.0F,0.5F)
                        .addSound("retrieve", SoundEvents.FISHING_BOBBER_RETRIEVE, SoundSource.NEUTRAL)
                        .durability(250)
                        .enchantable(15)
                        .stacksTo(1)
                        .useItemDescriptionPrefix()
                        .setId(ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(MODID, "chain_grappling_hook")))
        ));

        /* public static final DeferredItem<Item> COPPER_SWORD = REGISTRAR.registerItem("copper_sword", properties -> new WeatheringCopperItem(WeatheringCopperItems.WeatherState.UNAFFECTED, new QuietusItemProperties().sword(QuietusToolMaterial.COPPER, 3.0f, -2.4f).setId(ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(MODID, "copper_sword")))));    
        public static final DeferredItem<Item> COPPER_SHOVEL = REGISTRAR.registerItem("copper_shovel", properties -> new CopperShovelItem(WeatheringCopperItems.WeatherState.UNAFFECTED, new QuietusItemProperties().shovel(QuietusToolMaterial.COPPER, 1.5f, -3.0f).setId(ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(MODID, "copper_shovel")))));
        public static final DeferredItem<Item> COPPER_PICKAXE = REGISTRAR.registerItem("copper_pickaxe", properties -> new WeatheringCopperItem(WeatheringCopperItems.WeatherState.UNAFFECTED, new QuietusItemProperties().pickaxe(QuietusToolMaterial.COPPER, 1.5f, -2.8f).setId(ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(MODID, "copper_pickaxe")))));    
        public static final DeferredItem<Item> COPPER_AXE = REGISTRAR.registerItem("copper_axe", properties -> new CopperAxeItem(WeatheringCopperItems.WeatherState.UNAFFECTED, new QuietusItemProperties().axe(QuietusToolMaterial.COPPER, 6.5f, -3.2f).setId(ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(MODID, "copper_axe")))));
        public static final DeferredItem<Item> COPPER_HOE = REGISTRAR.registerItem("copper_hoe", properties -> new CopperHoeItem(WeatheringCopperItems.WeatherState.UNAFFECTED, new QuietusItemProperties().hoe(QuietusToolMaterial.COPPER, -1.5f, -1.5f).setId(ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(MODID, "copper_hoe"))))); */
        public static final DeferredItem<Item> EXPOSED_COPPER_SWORD = REGISTRAR.registerItem("exposed_copper_sword", properties -> new WeatheringCopperItem(WeatheringCopperItems.WeatherState.EXPOSED, new QuietusItemProperties().sword(QuietusToolMaterial.EXPOSED_COPPER, 3.0f, -2.4f).setId(ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(MODID, "exposed_copper_sword")))));    
        public static final DeferredItem<Item> EXPOSED_COPPER_SHOVEL = REGISTRAR.registerItem("exposed_copper_shovel", properties -> new CopperShovelItem(WeatheringCopperItems.WeatherState.EXPOSED, new QuietusItemProperties().shovel(QuietusToolMaterial.EXPOSED_COPPER, 1.5f, -3.0f).setId(ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(MODID, "exposed_copper_shovel")))));
        public static final DeferredItem<Item> EXPOSED_COPPER_PICKAXE = REGISTRAR.registerItem("exposed_copper_pickaxe", properties -> new WeatheringCopperItem(WeatheringCopperItems.WeatherState.EXPOSED, new QuietusItemProperties().pickaxe(QuietusToolMaterial.EXPOSED_COPPER, 2.0f, -2.9f).setId(ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(MODID, "exposed_copper_pickaxe")))));    
        public static final DeferredItem<Item> EXPOSED_COPPER_AXE = REGISTRAR.registerItem("exposed_copper_axe", properties -> new CopperAxeItem(WeatheringCopperItems.WeatherState.EXPOSED, new QuietusItemProperties().axe(QuietusToolMaterial.EXPOSED_COPPER, 6.5f, -3.2f).setId(ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(MODID, "exposed_copper_axe")))));
        public static final DeferredItem<Item> EXPOSED_COPPER_HOE = REGISTRAR.registerItem("exposed_copper_hoe", properties -> new CopperHoeItem(WeatheringCopperItems.WeatherState.EXPOSED, new QuietusItemProperties().hoe(QuietusToolMaterial.EXPOSED_COPPER, -1.0f, -1.5f).setId(ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(MODID, "exposed_copper_hoe")))));
        public static final DeferredItem<Item> WEATHERED_COPPER_SWORD = REGISTRAR.registerItem("weathered_copper_sword", properties -> new WeatheringCopperItem(WeatheringCopperItems.WeatherState.WEATHERED, new QuietusItemProperties().sword(QuietusToolMaterial.WEATHERED_COPPER, 3.0f, -2.4f).setId(ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(MODID, "weathered_copper_sword")))));    
        public static final DeferredItem<Item> WEATHERED_COPPER_SHOVEL = REGISTRAR.registerItem("weathered_copper_shovel", properties -> new CopperShovelItem(WeatheringCopperItems.WeatherState.WEATHERED, new QuietusItemProperties().shovel(QuietusToolMaterial.WEATHERED_COPPER, 1.5f, -3.0f).setId(ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(MODID, "weathered_copper_shovel")))));
        public static final DeferredItem<Item> WEATHERED_COPPER_PICKAXE = REGISTRAR.registerItem("weathered_copper_pickaxe", properties -> new WeatheringCopperItem(WeatheringCopperItems.WeatherState.WEATHERED, new QuietusItemProperties().pickaxe(QuietusToolMaterial.WEATHERED_COPPER, 2.5f, -3.0f).setId(ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(MODID, "weathered_copper_pickaxe")))));    
        public static final DeferredItem<Item> WEATHERED_COPPER_AXE = REGISTRAR.registerItem("weathered_copper_axe", properties -> new CopperAxeItem(WeatheringCopperItems.WeatherState.WEATHERED, new QuietusItemProperties().axe(QuietusToolMaterial.WEATHERED_COPPER, 6.5f, -3.2f).setId(ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(MODID, "weathered_copper_axe")))));
        public static final DeferredItem<Item> WEATHERED_COPPER_HOE = REGISTRAR.registerItem("weathered_copper_hoe", properties -> new CopperHoeItem(WeatheringCopperItems.WeatherState.WEATHERED, new QuietusItemProperties().hoe(QuietusToolMaterial.WEATHERED_COPPER, -0.5f, -1.5f).setId(ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(MODID, "weathered_copper_hoe")))));
        public static final DeferredItem<Item> OXIDIZED_COPPER_SWORD = REGISTRAR.registerItem("oxidized_copper_sword", properties -> new WeatheringCopperItem(WeatheringCopperItems.WeatherState.OXIDIZED, new QuietusItemProperties().sword(QuietusToolMaterial.OXIDIZED_COPPER, 3.0f, -2.4f).setId(ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(MODID, "oxidized_copper_sword")))));    
        public static final DeferredItem<Item> OXIDIZED_COPPER_SHOVEL = REGISTRAR.registerItem("oxidized_copper_shovel", properties -> new CopperShovelItem(WeatheringCopperItems.WeatherState.OXIDIZED, new QuietusItemProperties().shovel(QuietusToolMaterial.OXIDIZED_COPPER, 1.5f, -3.0f).setId(ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(MODID, "oxidized_copper_shovel")))));
        public static final DeferredItem<Item> OXIDIZED_COPPER_PICKAXE = REGISTRAR.registerItem("oxidized_copper_pickaxe", properties -> new WeatheringCopperItem(WeatheringCopperItems.WeatherState.OXIDIZED, new QuietusItemProperties().pickaxe(QuietusToolMaterial.OXIDIZED_COPPER, 3.0f, -3.1f).setId(ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(MODID, "oxidized_copper_pickaxe")))));    
        public static final DeferredItem<Item> OXIDIZED_COPPER_AXE = REGISTRAR.registerItem("oxidized_copper_axe", properties -> new CopperAxeItem(WeatheringCopperItems.WeatherState.OXIDIZED, new QuietusItemProperties().axe(QuietusToolMaterial.OXIDIZED_COPPER, 6.5f, -3.2f).setId(ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(MODID, "oxidized_copper_axe")))));
        public static final DeferredItem<Item> OXIDIZED_COPPER_HOE = REGISTRAR.registerItem("oxidized_copper_hoe", properties -> new CopperHoeItem(WeatheringCopperItems.WeatherState.OXIDIZED, new QuietusItemProperties().hoe(QuietusToolMaterial.OXIDIZED_COPPER, 0.0f, -1.5f).setId(ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(MODID, "oxidized_copper_hoe")))));

        public static final DeferredItem<Item> EXPOSED_COPPER_SPEAR = registerCopperSpear(
                "exposed_copper_spear", WeatheringCopperItems.WeatherState.EXPOSED, QuietusToolMaterial.EXPOSED_COPPER);
        public static final DeferredItem<Item> WEATHERED_COPPER_SPEAR = registerCopperSpear(
                "weathered_copper_spear", WeatheringCopperItems.WeatherState.WEATHERED, QuietusToolMaterial.WEATHERED_COPPER);
        public static final DeferredItem<Item> OXIDIZED_COPPER_SPEAR = registerCopperSpear(
                "oxidized_copper_spear", WeatheringCopperItems.WeatherState.OXIDIZED, QuietusToolMaterial.OXIDIZED_COPPER);

        private static DeferredItem<Item> registerCopperSpear(
                String name, WeatheringCopperItems.WeatherState weatherState, QuietusToolMaterial material) {
            return REGISTRAR.registerItem(name, properties -> new WeatheringCopperItem(
                    weatherState,
                    new Item.Properties()
                            .spear(material.asVanillaMaterial(), 0.85F, 0.82F, 0.65F,
                                    4.0F, 12.0F, 8.25F, 5.1F, 12.5F, 4.6F)
                            .setId(ResourceKey.create(Registries.ITEM, properties.effectiveModel()))));
        }

        public static final DeferredItem<Item> STALAGMITE_ARROW = REGISTRAR.register("stalagmite_arrow", () -> new QuietusArrowAmmoItem(
                new QuietusItemProperties()
                    .ammoProjectile(4.0f, 0.2d, (damage) -> (float)(damage*1.5d), 0.4f, 0.625f, 200, QuietusProjectiles.STALAGMITE_ARROW.get())
                    .useItemDescriptionPrefix().setId(ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(MODID, "stalagmite_arrow")))
        ));

    //#endregion

    //#region MISCELLANEOUS

        public static final DeferredItem<Item> TRIDENT_HOLDER = REGISTRAR.registerItem("trident_holder", TridentHolderItem::new, () -> new Item.Properties().stacksTo(1));

    //#endregion

    /**
     * Adds every finished Quietus item to the mod tab. Registered prototypes
     * whose models still reference missing textures are deliberately omitted.
     */
    public static void addQuietusCreativeTabItems(CreativeModeTab.Output output) {
        // Ingredients and food
        output.accept(AMETHYST_RESONATOR.get());
        output.accept(AMETHYST_UPGRADE_SMITHING_TEMPLATE.get());
        output.accept(IRON_ROD.get());
        output.accept(BLUE_BERRIES.get());
        output.accept(MOLD.get());
        output.accept(MOLD_BOWL.get());
        output.accept(MOLD_BUCKET.get());
        output.accept(YOGHURT_BUCKET.get());
        output.accept(CHEESE_BUCKET.get());

        // Weapons and utilities
        output.accept(TRIBOW.get());
        output.accept(AMETHYST_STAFF.get());
        output.accept(CHAIN_GRAPPLING_HOOK.get());
        output.accept(VOID_ORRERY.get());

        // Amethyst armor
        output.accept(AMETHYST_HELMET.get());
        output.accept(AMETHYST_CHESTPLATE.get());
        output.accept(AMETHYST_LEGGINGS.get());
        output.accept(AMETHYST_BOOTS.get());

        // Weathered copper armor
        output.accept(EXPOSED_COPPER_HELMET.get());
        output.accept(EXPOSED_COPPER_CHESTPLATE.get());
        output.accept(EXPOSED_COPPER_LEGGINGS.get());
        output.accept(EXPOSED_COPPER_BOOTS.get());
        output.accept(WEATHERED_COPPER_HELMET.get());
        output.accept(WEATHERED_COPPER_CHESTPLATE.get());
        output.accept(WEATHERED_COPPER_LEGGINGS.get());
        output.accept(WEATHERED_COPPER_BOOTS.get());
        output.accept(OXIDIZED_COPPER_HELMET.get());
        output.accept(OXIDIZED_COPPER_CHESTPLATE.get());
        output.accept(OXIDIZED_COPPER_LEGGINGS.get());
        output.accept(OXIDIZED_COPPER_BOOTS.get());

        // Weathered iron armor
        output.accept(EXPOSED_IRON_HELMET.get());
        output.accept(EXPOSED_IRON_CHESTPLATE.get());
        output.accept(EXPOSED_IRON_LEGGINGS.get());
        output.accept(EXPOSED_IRON_BOOTS.get());
        output.accept(WEATHERED_IRON_HELMET.get());
        output.accept(WEATHERED_IRON_CHESTPLATE.get());
        output.accept(WEATHERED_IRON_LEGGINGS.get());
        output.accept(WEATHERED_IRON_BOOTS.get());
        output.accept(OXIDIZED_IRON_HELMET.get());
        output.accept(OXIDIZED_IRON_CHESTPLATE.get());
        output.accept(OXIDIZED_IRON_LEGGINGS.get());
        output.accept(OXIDIZED_IRON_BOOTS.get());

        // Weathered copper tools
        output.accept(EXPOSED_COPPER_SWORD.get());
        output.accept(EXPOSED_COPPER_SHOVEL.get());
        output.accept(EXPOSED_COPPER_PICKAXE.get());
        output.accept(EXPOSED_COPPER_AXE.get());
        output.accept(EXPOSED_COPPER_HOE.get());
        output.accept(WEATHERED_COPPER_SWORD.get());
        output.accept(WEATHERED_COPPER_SHOVEL.get());
        output.accept(WEATHERED_COPPER_PICKAXE.get());
        output.accept(WEATHERED_COPPER_AXE.get());
        output.accept(WEATHERED_COPPER_HOE.get());
        output.accept(OXIDIZED_COPPER_SWORD.get());
        output.accept(OXIDIZED_COPPER_SHOVEL.get());
        output.accept(OXIDIZED_COPPER_PICKAXE.get());
        output.accept(OXIDIZED_COPPER_AXE.get());
        output.accept(OXIDIZED_COPPER_HOE.get());
        output.accept(EXPOSED_COPPER_SPEAR.get());
        output.accept(WEATHERED_COPPER_SPEAR.get());
        output.accept(OXIDIZED_COPPER_SPEAR.get());
    }

    public static void addCreativeTabItems(BuildCreativeModeTabContentsEvent event, ResourceKey<CreativeModeTab> tabKey) {
        if (tabKey == CreativeModeTabs.FOOD_AND_DRINKS) {
            event.accept(BLUE_BERRIES);
            event.accept(MOLD);
            event.accept(MOLD_BOWL);
            event.accept(MOLD_BUCKET);
            event.accept(YOGHURT_BUCKET);
            event.accept(CHEESE_BUCKET);
        }
        if (tabKey == CreativeModeTabs.INGREDIENTS){
            event.accept(AMETHYST_RESONATOR);
            event.accept(AMETHYST_UPGRADE_SMITHING_TEMPLATE);
            event.accept(IRON_ROD);
        }
        if (tabKey == CreativeModeTabs.TOOLS_AND_UTILITIES) {
            event.accept(CHAIN_GRAPPLING_HOOK);
            event.accept(VOID_ORRERY);
            event.accept(EXPOSED_COPPER_SHOVEL);
            event.accept(EXPOSED_COPPER_PICKAXE);
            event.accept(EXPOSED_COPPER_AXE);
            event.accept(EXPOSED_COPPER_HOE);
            event.accept(WEATHERED_COPPER_SHOVEL);
            event.accept(WEATHERED_COPPER_PICKAXE);
            event.accept(WEATHERED_COPPER_AXE);
            event.accept(WEATHERED_COPPER_HOE);
            event.accept(OXIDIZED_COPPER_SHOVEL);
            event.accept(OXIDIZED_COPPER_PICKAXE);
            event.accept(OXIDIZED_COPPER_AXE);
            event.accept(OXIDIZED_COPPER_HOE);
        }
        if (tabKey == CreativeModeTabs.COMBAT) {
            event.accept(AMETHYST_STAFF);
            event.accept(AMETHYST_HELMET);
            event.accept(AMETHYST_CHESTPLATE);
            event.accept(AMETHYST_LEGGINGS);
            event.accept(AMETHYST_BOOTS);
            event.accept(EXPOSED_COPPER_SWORD);
            event.accept(EXPOSED_COPPER_AXE);
            event.accept(WEATHERED_COPPER_SWORD);
            event.accept(WEATHERED_COPPER_AXE);
            event.accept(OXIDIZED_COPPER_SWORD);
            event.accept(OXIDIZED_COPPER_AXE);
            event.accept(EXPOSED_COPPER_SPEAR);
            event.accept(WEATHERED_COPPER_SPEAR);
            event.accept(OXIDIZED_COPPER_SPEAR);
            event.accept(EXPOSED_COPPER_HELMET);
            event.accept(EXPOSED_COPPER_CHESTPLATE);
            event.accept(EXPOSED_COPPER_LEGGINGS);
            event.accept(EXPOSED_COPPER_BOOTS);
            event.accept(WEATHERED_COPPER_HELMET);
            event.accept(WEATHERED_COPPER_CHESTPLATE);
            event.accept(WEATHERED_COPPER_LEGGINGS);
            event.accept(WEATHERED_COPPER_BOOTS);
            event.accept(OXIDIZED_COPPER_HELMET);
            event.accept(OXIDIZED_COPPER_CHESTPLATE);
            event.accept(OXIDIZED_COPPER_LEGGINGS);
            event.accept(OXIDIZED_COPPER_BOOTS);
            event.accept(EXPOSED_IRON_HELMET);
            event.accept(EXPOSED_IRON_CHESTPLATE);
            event.accept(EXPOSED_IRON_LEGGINGS);
            event.accept(EXPOSED_IRON_BOOTS);
            event.accept(WEATHERED_IRON_HELMET);
            event.accept(WEATHERED_IRON_CHESTPLATE);
            event.accept(WEATHERED_IRON_LEGGINGS);
            event.accept(WEATHERED_IRON_BOOTS);
            event.accept(OXIDIZED_IRON_HELMET);
            event.accept(OXIDIZED_IRON_CHESTPLATE);
            event.accept(OXIDIZED_IRON_LEGGINGS);
            event.accept(OXIDIZED_IRON_BOOTS);
        }
    }

    public static void registerWeatheringMappings() {
        // Register copper items in the OXIDATION_MAP of WeatheringCopperItems
        // copper armor
        WeatheringCopperItems.registerWeathering(Items.COPPER_BOOTS, EXPOSED_COPPER_BOOTS.get());
        WeatheringCopperItems.registerWeathering(EXPOSED_COPPER_BOOTS.get(), WEATHERED_COPPER_BOOTS.get());
        WeatheringCopperItems.registerWeathering(WEATHERED_COPPER_BOOTS.get(), OXIDIZED_COPPER_BOOTS.get());
        WeatheringCopperItems.registerWeathering(Items.COPPER_LEGGINGS, EXPOSED_COPPER_LEGGINGS.get());
        WeatheringCopperItems.registerWeathering(EXPOSED_COPPER_LEGGINGS.get(), WEATHERED_COPPER_LEGGINGS.get());
        WeatheringCopperItems.registerWeathering(WEATHERED_COPPER_LEGGINGS.get(), OXIDIZED_COPPER_LEGGINGS.get());
        WeatheringCopperItems.registerWeathering(Items.COPPER_CHESTPLATE, EXPOSED_COPPER_CHESTPLATE.get());
        WeatheringCopperItems.registerWeathering(EXPOSED_COPPER_CHESTPLATE.get(), WEATHERED_COPPER_CHESTPLATE.get());
        WeatheringCopperItems.registerWeathering(WEATHERED_COPPER_CHESTPLATE.get(), OXIDIZED_COPPER_CHESTPLATE.get());
        WeatheringCopperItems.registerWeathering(Items.COPPER_HELMET, EXPOSED_COPPER_HELMET.get());
        WeatheringCopperItems.registerWeathering(EXPOSED_COPPER_HELMET.get(), WEATHERED_COPPER_HELMET.get());
        WeatheringCopperItems.registerWeathering(WEATHERED_COPPER_HELMET.get(), OXIDIZED_COPPER_HELMET.get());
        // copper tools & weapons
        WeatheringCopperItems.registerWeathering(Items.COPPER_SWORD, EXPOSED_COPPER_SWORD.get());
        WeatheringCopperItems.registerWeathering(Items.COPPER_SHOVEL, EXPOSED_COPPER_SHOVEL.get());
        WeatheringCopperItems.registerWeathering(Items.COPPER_PICKAXE, EXPOSED_COPPER_PICKAXE.get());
        WeatheringCopperItems.registerWeathering(Items.COPPER_AXE, EXPOSED_COPPER_AXE.get());
        WeatheringCopperItems.registerWeathering(Items.COPPER_HOE, EXPOSED_COPPER_HOE.get());
        WeatheringCopperItems.registerWeathering(EXPOSED_COPPER_SWORD.get(), WEATHERED_COPPER_SWORD.get());
        WeatheringCopperItems.registerWeathering(EXPOSED_COPPER_SHOVEL.get(), WEATHERED_COPPER_SHOVEL.get());
        WeatheringCopperItems.registerWeathering(EXPOSED_COPPER_PICKAXE.get(), WEATHERED_COPPER_PICKAXE.get());
        WeatheringCopperItems.registerWeathering(EXPOSED_COPPER_AXE.get(), WEATHERED_COPPER_AXE.get());
        WeatheringCopperItems.registerWeathering(EXPOSED_COPPER_HOE.get(), WEATHERED_COPPER_HOE.get());
        WeatheringCopperItems.registerWeathering(WEATHERED_COPPER_SWORD.get(), OXIDIZED_COPPER_SWORD.get());
        WeatheringCopperItems.registerWeathering(WEATHERED_COPPER_SHOVEL.get(), OXIDIZED_COPPER_SHOVEL.get());
        WeatheringCopperItems.registerWeathering(WEATHERED_COPPER_PICKAXE.get(), OXIDIZED_COPPER_PICKAXE.get());
        WeatheringCopperItems.registerWeathering(WEATHERED_COPPER_AXE.get(), OXIDIZED_COPPER_AXE.get());
        WeatheringCopperItems.registerWeathering(WEATHERED_COPPER_HOE.get(), OXIDIZED_COPPER_HOE.get());
        WeatheringCopperItems.registerWeathering(Items.COPPER_SPEAR, EXPOSED_COPPER_SPEAR.get());
        WeatheringCopperItems.registerWeathering(EXPOSED_COPPER_SPEAR.get(), WEATHERED_COPPER_SPEAR.get());
        WeatheringCopperItems.registerWeathering(WEATHERED_COPPER_SPEAR.get(), OXIDIZED_COPPER_SPEAR.get());
        // Register iron items in the OXIDATION_MAP of WeatheringIronItems
        // iron armor
        WeatheringIronItems.registerWeathering(Items.IRON_BOOTS, EXPOSED_IRON_BOOTS.get());
        WeatheringIronItems.registerWeathering(EXPOSED_IRON_BOOTS.get(), WEATHERED_IRON_BOOTS.get());
        WeatheringIronItems.registerWeathering(WEATHERED_IRON_BOOTS.get(), OXIDIZED_IRON_BOOTS.get());
        WeatheringIronItems.registerWeathering(Items.IRON_LEGGINGS, EXPOSED_IRON_LEGGINGS.get());
        WeatheringIronItems.registerWeathering(EXPOSED_IRON_LEGGINGS.get(), WEATHERED_IRON_LEGGINGS.get());
        WeatheringIronItems.registerWeathering(WEATHERED_IRON_LEGGINGS.get(), OXIDIZED_IRON_LEGGINGS.get());
        WeatheringIronItems.registerWeathering(Items.IRON_CHESTPLATE, EXPOSED_IRON_CHESTPLATE.get());
        WeatheringIronItems.registerWeathering(EXPOSED_IRON_CHESTPLATE.get(), WEATHERED_IRON_CHESTPLATE.get());
        WeatheringIronItems.registerWeathering(WEATHERED_IRON_CHESTPLATE.get(), OXIDIZED_IRON_CHESTPLATE.get());
        WeatheringIronItems.registerWeathering(Items.IRON_HELMET, EXPOSED_IRON_HELMET.get());
        WeatheringIronItems.registerWeathering(EXPOSED_IRON_HELMET.get(), WEATHERED_IRON_HELMET.get());
        WeatheringIronItems.registerWeathering(WEATHERED_IRON_HELMET.get(), OXIDIZED_IRON_HELMET.get());
        // Register vanilla iron items into ExtraWeatheringItem, so they will weather and is used in checking weathering process by other WeatheringItem: 
        /* Arguments: 
         *  the Item object, int array of possible WeatherStates(picked randomly from the array), float of oxidation chance, the Class<?> enumeration of WeatherState class this item should have (just take from existing classes as shown below)
        */
        Class<?> class_weathering_copper_armor_item = WeatheringCopperItems.WeatherState.class;
        WeatheringItem.registerExtraWeatheringItem(Items.COPPER_BOOTS, new int[]{0}, WeatheringCopperItem.OXIDATION_CHANCE * 0.625f, WeatheringCopperItem.OXIDATION_CHANCE_WARM * 0.625f, class_weathering_copper_armor_item);
        WeatheringItem.registerExtraWeatheringItem(Items.COPPER_LEGGINGS, new int[]{0}, WeatheringCopperItem.OXIDATION_CHANCE * 0.625f, WeatheringCopperItem.OXIDATION_CHANCE_WARM * 0.625f, class_weathering_copper_armor_item);
        WeatheringItem.registerExtraWeatheringItem(Items.COPPER_CHESTPLATE, new int[]{0}, WeatheringCopperItem.OXIDATION_CHANCE * 0.625f, WeatheringCopperItem.OXIDATION_CHANCE_WARM * 0.625f, class_weathering_copper_armor_item);
        WeatheringItem.registerExtraWeatheringItem(Items.COPPER_HELMET, new int[]{0}, WeatheringCopperItem.OXIDATION_CHANCE * 0.625f, WeatheringCopperItem.OXIDATION_CHANCE_WARM * 0.625f, class_weathering_copper_armor_item);
        WeatheringItem.registerExtraWeatheringItem(Items.COPPER_SWORD, new int[]{0}, WeatheringCopperItem.OXIDATION_CHANCE * 0.625f, WeatheringCopperItem.OXIDATION_CHANCE_WARM * 0.625f, class_weathering_copper_armor_item);
        WeatheringItem.registerExtraWeatheringItem(Items.COPPER_SHOVEL, new int[]{0}, WeatheringCopperItem.OXIDATION_CHANCE * 0.625f, WeatheringCopperItem.OXIDATION_CHANCE_WARM * 0.625f, class_weathering_copper_armor_item);
        WeatheringItem.registerExtraWeatheringItem(Items.COPPER_PICKAXE, new int[]{0}, WeatheringCopperItem.OXIDATION_CHANCE * 0.625f, WeatheringCopperItem.OXIDATION_CHANCE_WARM * 0.625f, class_weathering_copper_armor_item);
        WeatheringItem.registerExtraWeatheringItem(Items.COPPER_AXE, new int[]{0}, WeatheringCopperItem.OXIDATION_CHANCE * 0.625f, WeatheringCopperItem.OXIDATION_CHANCE_WARM * 0.625f, class_weathering_copper_armor_item);
        WeatheringItem.registerExtraWeatheringItem(Items.COPPER_HOE, new int[]{0}, WeatheringCopperItem.OXIDATION_CHANCE * 0.625f, WeatheringCopperItem.OXIDATION_CHANCE_WARM * 0.625f, class_weathering_copper_armor_item);
        WeatheringItem.registerExtraWeatheringItem(Items.COPPER_SPEAR, new int[]{0}, WeatheringCopperItem.OXIDATION_CHANCE * 0.625f, WeatheringCopperItem.OXIDATION_CHANCE_WARM * 0.625f, class_weathering_copper_armor_item);
        Class<?> class_weathering_iron_armor_item = WeatheringIronItems.WeatherState.class;
        WeatheringItem.registerExtraWeatheringItem(Items.IRON_BOOTS, new int[]{0}, WeatheringIronItem.OXIDATION_CHANCE * 0.625f, WeatheringIronItem.OXIDATION_CHANCE_WARM * 0.625f, class_weathering_iron_armor_item);
        WeatheringItem.registerExtraWeatheringItem(Items.IRON_LEGGINGS, new int[]{0}, WeatheringIronItem.OXIDATION_CHANCE * 0.625f, WeatheringIronItem.OXIDATION_CHANCE_WARM * 0.625f, class_weathering_iron_armor_item);
        WeatheringItem.registerExtraWeatheringItem(Items.IRON_CHESTPLATE, new int[]{0}, WeatheringIronItem.OXIDATION_CHANCE * 0.625f, WeatheringIronItem.OXIDATION_CHANCE_WARM * 0.625f, class_weathering_iron_armor_item);
        WeatheringItem.registerExtraWeatheringItem(Items.IRON_HELMET, new int[]{0}, WeatheringIronItem.OXIDATION_CHANCE * 0.625f, WeatheringIronItem.OXIDATION_CHANCE_WARM * 0.625f, class_weathering_iron_armor_item);
    }

    public static void register(IEventBus eventBus) {
        REGISTRAR.register(eventBus);
    }
}
