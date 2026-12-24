package com.quietus.event_listener;

import com.quietus.Quietus;
import com.quietus.client.QuietusKeyBindings;
import com.quietus.client.handler.ClientPayloadHandler;
import com.quietus.client.handler.ClientSkillTreePayloadHandler;
import com.quietus.client.screens.skill_tree.SkillTreeScreen;
import com.quietus.effects.QuietusMobEffects;
import com.quietus.effects.spelunker.Ore_Vision;
import com.quietus.item.QuietusComponents;
import com.quietus.item.QuietusItems;
import com.quietus.item.TridentHolderItem;
import com.quietus.item.component.CanDecay;
import com.quietus.item.component.TridentHolderContents;
import com.quietus.item.equipment.RetaliatesOnDamaged;
import com.quietus.item.tool.AmmoProjectileWeaponItem;
import com.quietus.item.tool.GrapplingHookItem;
import com.quietus.item.tooltip.WeaponStatTooltips;
import com.quietus.core.mana.ManaComponent;
import com.quietus.potion.QuietusPotions;
import com.quietus.skill.QuietusSkills;
import com.quietus.util.*;
import com.quietus.tags.QuietusTags;
import com.mojang.logging.LogUtils;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.util.TriState;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.alchemy.PotionBrewing;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.level.gamerules.GameRule;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.LogicalSide;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.common.damagesource.DamageContainer;
import net.neoforged.neoforge.event.brewing.RegisterBrewingRecipesEvent;

import static com.quietus.Quietus.MODID;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

import net.neoforged.neoforge.event.entity.item.ItemTossEvent;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.entity.player.ItemEntityPickupEvent;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEnchantItemEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.server.ServerStartingEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.level.block.BreakBlockEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import com.quietus.item.tool.MagicChantingWeaponItem;

import org.slf4j.Logger;


@EventBusSubscriber(modid = MODID)
public class QuietusCommonEvents {
    private static final Logger LOGGER = LogUtils.getLogger();
    
    @SubscribeEvent
    public static void onInteract(PlayerInteractEvent.RightClickItem event) {
        if (!event.getItemStack().has(QuietusComponents.USES_MANA.get())) { // Item does not use mana
            return;
        } else {
            Player player = event.getEntity();
            ItemStack itemstack = event.getItemStack();
            
            boolean flag = false;
            if (event.getSide() == LogicalSide.CLIENT) { // Client side
                int current_mana = ClientPayloadHandler.getInstance().GetManaFromPack();
                int current_max_mana = ClientPayloadHandler.getInstance().GetMaxManaFromPack();
                //LOGGER.info("Expected mana consumption on use: "+mana_consume + " | Player's mana: " + ClientPayloadHandler.getInstance().GetManaFromPack());
                int mana_consume = itemstack.get(QuietusComponents.USES_MANA.get()).calculateConsumption(current_mana, current_max_mana,itemstack,player.level());
                flag = current_mana >= mana_consume;
                if (!flag) {
                    event.setCancellationResult(InteractionResult.FAIL);
                    player.stopUsingItem();
                    event.setCanceled(true);
                } else {
                }
            } else {
                int mana_consume = itemstack.get(QuietusComponents.USES_MANA.get()).calculateConsumption(ManaUtil.getMana(player), ManaUtil.getMaxMana(player),itemstack,player.level());
                //LOGGER.info("Expected mana consumption on use: "+mana_consume + " | Player's mana: " + Mana.getMana(player));
                flag = ManaUtil.getMana(player) >= mana_consume;
                if (!flag) {
                    event.setCancellationResult(InteractionResult.FAIL);
                    player.stopUsingItem();
                    event.setCanceled(true);}
                else {
                    // A chanting weapon deducts mana atomically when its server
                    // session starts. This event only gates that use before
                    // vanilla can apply after-use effects such as cooldown.
                    if (!(itemstack.getItem() instanceof MagicChantingWeaponItem)
                            && itemstack.getItem().getUseDuration(itemstack, player) == 0) {
                        ManaUtil.consumeMana(player, mana_consume);
                    }
                }
            }
        }
    }

    @SubscribeEvent
    public static void onUseStop(LivingEntityUseItemEvent.Stop event) {
        ItemStack itemstack = event.getItem();
        LivingEntity entity = event.getEntity();
        if (!itemstack.has(QuietusComponents.USES_MANA.get())) { // Item does not use mana
            return;
        } else {
            if (!entity.level().isClientSide()) {
                int mana_consume = itemstack.get(QuietusComponents.USES_MANA.get()).calculateConsumption(ManaUtil.getMana(entity), ManaUtil.getMaxMana(entity),itemstack,entity.level());
                if (itemstack.getItem() instanceof BowItem || itemstack.getItem() instanceof AmmoProjectileWeaponItem) {
                    ManaUtil.consumeMana(entity, mana_consume);
                }
            }
        }
    }

    @SubscribeEvent
    public static void onUseTick(LivingEntityUseItemEvent.Tick event) {
        ItemStack itemstack = event.getItem();
        //LOGGER.info("Tick! "+event.getDuration() + " | " + itemstack.getUseDuration(event.getEntity()));
        LivingEntity entity = event.getEntity();
        if (!itemstack.has(QuietusComponents.USES_MANA.get())) { // Item does not use mana
            return;
        } else {
            if (!entity.level().isClientSide()) { // Server side
                int mana_consume = itemstack.get(QuietusComponents.USES_MANA.get()).calculateConsumption(ManaUtil.getMana(entity), ManaUtil.getMaxMana(entity),itemstack,entity.level());
                if (ManaUtil.getMana(entity) < mana_consume) {
                    entity.stopUsingItem();
                    event.setCanceled(true);
                }
                if (event.getDuration() == 1) { // about to finish item
                    ManaUtil.consumeMana(entity, mana_consume);
                }
            } else { // Client side
                if (entity instanceof Player) {
                    int current_mana = ClientPayloadHandler.getInstance().GetManaFromPack();
                    int current_max_mana = ClientPayloadHandler.getInstance().GetMaxManaFromPack();
                    int mana_consume = itemstack.get(QuietusComponents.USES_MANA.get()).calculateConsumption(current_mana, current_max_mana,itemstack,entity.level());
                    if (current_mana < mana_consume) {
                        entity.stopUsingItem();
                        event.setCanceled(true);
                    }
                }
            }
        }
    }

    @SubscribeEvent
    public static void onServerStarting(ServerStartingEvent event) {
        // Register your known conflicts
        GameruleConflictManager.registerConflict(
                GameRules.KEEP_INVENTORY,
                QuietusGameRules.PLAYER_FRAGMENT_ON_DEATH
        );
        GameruleConflictManager.registerConflict(
                GameRules.IMMEDIATE_RESPAWN,
                QuietusGameRules.GHOST_MODE_ON_DEATH
        );
    }

    @SubscribeEvent
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        Player player = event.getEntity();
        if (player instanceof ServerPlayer serverPlayer) {
            ManaComponent manaComponent = ManaUtil.get(serverPlayer);
            updateManaStats(serverPlayer, manaComponent);
            PlayerClientPacketDistributor.sendManaPackToPlayer(serverPlayer, manaComponent);
            manaComponent.clean();
            /* Player data */
            if (Objects.nonNull(Quietus.playerData)) {
                Quietus.playerData.loadPlayer(serverPlayer);
            }
            // Check for gamerule conflicts when a player logs in
            checkForConflictsAndNotify(serverPlayer);
            /* Send skills packet to client */
            PlayerClientPacketDistributor.sendSkillPacketToPlayer(serverPlayer, SkillUtil.getSkills(serverPlayer));
            /* Send skill tree packet to client */
            PlayerClientPacketDistributor.sendSkillTreePackToPlayer(serverPlayer);
        }
    }

    @SubscribeEvent
    public static void onRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer serverPlayer) {
            ManaComponent manaComponent = ManaUtil.get(serverPlayer);
            updateManaStats(serverPlayer, manaComponent);
            PlayerClientPacketDistributor.sendManaPackToPlayer(serverPlayer, manaComponent);
            manaComponent.clean();
            /* Send skills packet to client */
            PlayerClientPacketDistributor.sendSkillPacketToPlayer(serverPlayer, SkillUtil.getSkills(serverPlayer));
        }
    }
    @SubscribeEvent
    public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        Player player = event.getEntity();
        if (player instanceof ServerPlayer serverPlayer) {
            saveServerPlayerData(serverPlayer);
        }
    }

    public static void saveServerPlayerData(ServerPlayer serverPlayer) {
        /* Player data */
        if (Objects.nonNull(Quietus.playerData)) {
            Quietus.playerData.savePlayer(serverPlayer);
        }
    }

    private static void checkForConflictsAndNotify(ServerPlayer player) {
        // Conflict checking logic will go here
        ServerLevel level = (ServerLevel) player.level();
        List<GameruleConflictManager.ConflictPair> activeConflicts =
                GameruleConflictManager.getActiveConflicts(level);

        if (!activeConflicts.isEmpty()) {
            Component warning = Component.translatable("message.quietus.gamerules_conflict_warning").withStyle(ChatFormatting.RED);
            player.sendSystemMessage(warning);
            for (GameruleConflictManager.ConflictPair conflict : activeConflicts) {
                sendConflictMessage(player, conflict.firstRule(), conflict.secondRule());
            }
            Component reminder = Component.translatable("message.quietus.gamerules_conflict_reminder").withStyle(ChatFormatting.GRAY);
            player.sendSystemMessage(reminder);
        }
    }
    private static void sendConflictMessage(ServerPlayer player, GameRule<?> rule1, GameRule<?> rule2) {
        Component conflictedGamerules = Component.literal(rule1.id() + " & " + rule2.id()).withStyle(ChatFormatting.YELLOW);
        player.sendSystemMessage(conflictedGamerules);
        if (Objects.nonNull(Quietus.playerData)) {
            Quietus.playerData.loadPlayer(player);
        }
    }

    public static void inheritEntityMotion(ItemEntity itemEntity, Entity source) {
        Vec3 sourceMovement = source.getKnownMovement();
        itemEntity.setDeltaMovement(itemEntity.getDeltaMovement().add(
                sourceMovement.x,
                source.onGround() ? 0.0 : sourceMovement.y,
                sourceMovement.z
        ));
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onItemToss(ItemTossEvent event) {
        inheritEntityMotion(event.getEntity(), event.getPlayer());
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onLivingDrops(LivingDropsEvent event) {
        LivingEntity entity = event.getEntity();
        for (ItemEntity drop : event.getDrops()) {
            inheritEntityMotion(drop, entity);
        }
    }

    @SubscribeEvent
    public static void onItemEntityPickupPre(ItemEntityPickupEvent.Pre event) {
        if (event.canPickup().isFalse()) {
            return;
        }
        ItemEntity itemEntity = event.getItemEntity();
        Player player = event.getPlayer();
        if (event.canPickup().isDefault()) {
            if (itemEntity.hasPickUpDelay()) {
                return;
            }
            UUID target = itemEntity.getTarget();
            if (target != null && !target.equals(player.getUUID())) {
                return;
            }
        }
        ItemStack stack = itemEntity.getItem();
        if (!TridentHolderItem.isValidTrident(stack)) {
            return;
        }
        Item item = stack.getItem();
        if (TridentHolderItem.tryInsertPickedUpTrident(player, stack)) {
            stack.shrink(1);
            player.take(itemEntity, 1);
            if (stack.isEmpty()) {
                itemEntity.discard();
            }
            player.awardStat(Stats.ITEM_PICKED_UP.get(item), 1);
            player.onItemPickup(itemEntity);
            event.setCanPickup(TriState.FALSE);
        }
    }

    @SubscribeEvent
    public static void onItemToolTip(ItemTooltipEvent event) {
        ItemStack itemstack = event.getItemStack();

        if (itemstack.getItem() instanceof TridentHolderItem) {
            TridentHolderContents contents = itemstack.get(QuietusComponents.TRIDENT_HOLDER_CONTENTS.get());
            if (contents != null && contents.hasPresentTrident()) {
                ItemStack trident = contents.createTridentStack();
                List<Component> tridentLines = trident.getTooltipLines(
                        event.getContext(), event.getEntity(), TooltipFlag.NORMAL);
                List<Component> inserted = new ArrayList<>(tridentLines.size());
                inserted.add(Component.translatable("tooltip.quietus.trident_holder.holding", trident.getDisplayName()));
                for (int i = 1; i < tridentLines.size(); i++) {
                    inserted.add(Component.literal("  ").append(tridentLines.get(i)).withStyle(ChatFormatting.GRAY));
                }
                int insertIndex = Math.min(1, event.getToolTip().size());
                event.getToolTip().addAll(insertIndex, inserted);
            }
        }

        if (itemstack.has(QuietusComponents.WAXED.get())) {
            event.getToolTip().add(Component.translatable("tooltip.quietus.waxed")
                    .withStyle(ChatFormatting.GOLD));
        }

        if (!(itemstack.getItem() instanceof TridentHolderItem)) {
            WeaponStatTooltips.updateMeleeStats(itemstack, event.getEntity(), event.getToolTip());
        }
        if (WeaponStatTooltips.isProjectileWeapon(itemstack)) {
            WeaponStatTooltips.insertProjectileStatsBeforeDurability(
                    itemstack, event.getEntity(), event.getFlags(), event.getToolTip());
        }
        WeaponStatTooltips.appendDurabilityIfMissing(itemstack, event.getToolTip());

        if (itemstack.getItem() instanceof GrapplingHookItem) {
            WeaponStatTooltips.insertTranslatedLinesBeforeFooter(
                    itemstack,
                    event.getToolTip(),
                    "tooltip.quietus.grappling_hook.quick_cast.",
                    2,
                    Component.translatable("curios.identifier.grappling_hook")
                            .withStyle(ChatFormatting.GOLD),
                    QuietusKeyBindings.GRAPPLING_HOOK_KEY.get().getTranslatedKeyMessage()
                            .copy().withStyle(ChatFormatting.GOLD)
            );
        }

        if (itemstack.has(QuietusComponents.CAN_DECAY.get())) {
            CanDecay decayComponent = itemstack.get(QuietusComponents.CAN_DECAY.get());
            int decay = itemstack.getOrDefault(QuietusComponents.DECAY.get(), 0).intValue();
            @SuppressWarnings("null") int fraction = (int)Math.floor(decayComponent.getDecayFraction(decay) * 100);
            if (event.getFlags().isAdvanced()) {
                if (fraction >= 80) event.getToolTip().add(Component.translatable("tooltip.quietus.freshness.pristine_advanced", fraction).withColor(decayComponent.getDisplayColor(decay)));
                else if (fraction >= 50) event.getToolTip().add(Component.translatable("tooltip.quietus.freshness.fresh_advanced", fraction).withColor(decayComponent.getDisplayColor(decay)));
                else if (fraction >= 20) event.getToolTip().add(Component.translatable("tooltip.quietus.freshness.stale_advanced", fraction).withColor(decayComponent.getDisplayColor(decay)));
                else if (fraction < 20) event.getToolTip().add(Component.translatable("tooltip.quietus.freshness.spoiled_advanced", fraction).withColor(decayComponent.getDisplayColor(decay)));
            } else {
                if (fraction >= 80) event.getToolTip().add(Component.translatable("tooltip.quietus.freshness.pristine").withColor(decayComponent.getDisplayColor(decay)));
                else if (fraction >= 50) event.getToolTip().add(Component.translatable("tooltip.quietus.freshness.fresh").withColor(decayComponent.getDisplayColor(decay)));
                else if (fraction >= 20 ) event.getToolTip().add(Component.translatable("tooltip.quietus.freshness.stale").withColor(decayComponent.getDisplayColor(decay)));
                else if (fraction < 20) event.getToolTip().add(Component.translatable("tooltip.quietus.freshness.spoiled").withColor(decayComponent.getDisplayColor(decay)));
            }
        }
    }

    @SubscribeEvent
    public static void registerBrewingRecipe(RegisterBrewingRecipesEvent event)
    {
        PotionBrewing.Builder builder=event.getBuilder();

        builder.addMix(Potions.THICK, Items.GLOW_BERRIES, QuietusPotions.SPELUNKING);
        builder.addMix(QuietusPotions.SPELUNKING, Items.REDSTONE, QuietusPotions.LONG_SPELUNKING); // longer duration of potion of spelunking
        builder.addMix(QuietusPotions.SPELUNKING, Items.GLOW_INK_SAC, QuietusPotions.STRONG_SPELUNKING);
        builder.addMix(Potions.AWKWARD, QuietusItems.BLUE_BERRIES.get(), QuietusPotions.LESSER_INSTANT_MANA);
    }

    @SubscribeEvent
    public static void onEnchantment(PlayerEnchantItemEvent event)
    {
        if(event.getEnchantedItem().is(QuietusTags.Items.MAGIC_ENCHANTABLE))
        {
            event.getEnchantedItem().set(DataComponents.DAMAGE,0);
        }
    }

    @SubscribeEvent
    public static void onBlockBreak(BreakBlockEvent event) {
        if (event.getState().is(Tags.Blocks.ORES)) {
            Ore_Vision.RemoveSingleBlock(event);
        }
    }

    @SubscribeEvent
    public static void onBlockPlace(BlockEvent.EntityPlaceEvent event) {
        if (event.getState().is(Tags.Blocks.ORES)) {
            Ore_Vision.AddSingleBlock(event);
        }

    }

    @SubscribeEvent
    public static void onFarmlandTrample(BlockEvent.FarmlandTrampleEvent event) {
        event.setCanceled(true);
    }

    @SubscribeEvent
    public static void onEntityHurtPost(LivingDamageEvent.Post event) {
        LivingEntity entity = event.getEntity();
        float damage = event.getHealthDamage();
        if (event.getReduction(DamageContainer.Reduction.ARMOR) > 0.0f && event.getReduction(DamageContainer.Reduction.INVULNERABILITY) == 0.0f) { // only trigger if this damage is being blocked by the armor (hence being a damage type that does not bypass armor)
            Map<EquipmentSlot, ItemStack> armorMap = new HashMap<>(EquipmentSlot.values().length);
            for (EquipmentSlot slot : EquipmentSlot.values()) {
                if (slot == EquipmentSlot.FEET || slot == EquipmentSlot.LEGS || slot == EquipmentSlot.CHEST || slot == EquipmentSlot.HEAD)
                    armorMap.put(slot, entity.getItemBySlot(slot));
            }
            for (EquipmentSlot slot : EquipmentSlot.values()) {
                ItemStack itemstack = armorMap.getOrDefault(slot, ItemStack.EMPTY);
                if (itemstack.getItem() instanceof RetaliatesOnDamaged retaliatingItem) {
                    retaliatingItem.onArmorHurt(damage, armorMap, slot, entity);
                }
            }
        }
    }


    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;
        if(player==null) return;

        if (Minecraft.getInstance().level != null && player.hasEffect(QuietusMobEffects.SPELUNKING_EFFECT)) {
            Ore_Vision.IfPlayerMoved(player);
        }

        while (QuietusKeyBindings.SKILL_TREE_KEY.get().consumeClick()) {
            if (minecraft.screen == null) {
                minecraft.setScreen(new SkillTreeScreen(ClientSkillTreePayloadHandler.getSkillTree()));
                //minecraft.setScreen(new CustomScreen(player.connection.getAdvancements()));
            }
        }
    }

    public static void updateManaStats(LivingEntity entity, ManaComponent manaComponent) {
        if (!entity.getAttributes().hasAttribute(QuietusAttributes.MAX_MANA)
                || !entity.getAttributes().hasAttribute(QuietusAttributes.MANA_REGEN_BONUS)) {
            return;
        }

        int baseMaxMana = (int) entity.getAttributes().getValue(QuietusAttributes.MAX_MANA);
        int baseRegenBonus = (int) entity.getAttributes().getValue(QuietusAttributes.MANA_REGEN_BONUS);

        int calculatedMaxMana = baseMaxMana;
        int calculatedRegenBonus = baseRegenBonus;

        // Apply skill bonuses for Players only
        if (entity instanceof Player player) {
            double maxMultBonus = SkillUtil.getDoubleTotalSkillLevel(player, QuietusSkills.MANA_MAX_MULT_BONUS.get());
            double regenMultBonus = SkillUtil.getDoubleTotalSkillLevel(player, QuietusSkills.MANA_REGEN_MULT_BONUS.get());

            calculatedMaxMana = (int) Math.round(baseMaxMana * (1.0 + maxMultBonus));
            calculatedRegenBonus = (int) Math.round(baseRegenBonus * (1.0 + regenMultBonus));
        }

        manaComponent.setMaxMana(calculatedMaxMana);
        manaComponent.setRegenBonus(calculatedRegenBonus);
    }

    @SubscribeEvent
    public static void onEntityTick(EntityTickEvent.Post event) {
        Entity entity = event.getEntity();
        if (!entity.level().isClientSide() && entity instanceof LivingEntity livingEntity) {
            ManaComponent manaComponent = ManaUtil.get(livingEntity);

            updateManaStats(livingEntity, manaComponent);

            boolean sneaking = (livingEntity instanceof Player player) && player.isShiftKeyDown();
            Vec3 velocity = livingEntity.getDeltaMovement();
            boolean stationary = velocity.horizontalDistanceSqr() < 1e-4 && (livingEntity.onGround() || Math.abs(velocity.y) < 1e-4);
            manaComponent.updateMovementBonus(sneaking, stationary);

            if (!livingEntity.isDeadOrDying()) {
                manaComponent.tick();
            }

            if (manaComponent.isDirty()) {
                if (livingEntity instanceof ServerPlayer serverPlayer) {
                    PlayerClientPacketDistributor.sendManaPackToPlayer(serverPlayer, manaComponent);
                }
                manaComponent.clean();
            }
        }
    }
/* Have to separate player tick and entity tick or else mana will reset everytime player dies or joins the world
   This is because on the first entity tick, the max mana attribute is not modified, which equals to 20 (the default max mana); when mana exceeds max mana, mana value will be set the same as max mana
   wrting something like "if (entity instanceof LocalPlayer) return;" inside onEntityTick will not work, but onPlayerTick somehow doesn't have this problem, so let's use it for now.
 */
    @SubscribeEvent
    public static void onPlayerTickPost(PlayerTickEvent.Post event)
    {
        Player player = event.getEntity();
        if (player instanceof ServerPlayer serverPlayer) {
            GameRules gameRules = serverPlayer.level().getGameRules();

            //Placeholder method for enabling/disabling death screen in relation to the ghost mode, might be changed in the future
            LocalPlayer localPlayer= Minecraft.getInstance().player;
            if(gameRules.get(QuietusGameRules.GHOST_MODE_ON_DEATH) &&localPlayer!=null) {
                if (localPlayer.shouldShowDeathScreen()) localPlayer.setShowDeathScreen(false);
            }
            else if(!gameRules.get(GameRules.IMMEDIATE_RESPAWN) &&localPlayer!=null) {
                if (!localPlayer.shouldShowDeathScreen()) localPlayer.setShowDeathScreen(true);
            }


        }
    }


    /* @SubscribeEvent
    public static void onProjectileLand(ProjectileImpactEvent event) {
        Entity projectile = event.getProjectile();
        Vec3 pos = projectile.position();
        if (projectile instanceof AbstractArrow) {
            System.out.println("land: "+pos.x+ " | "+ pos.y + " | "+pos.z);
        }
    } */


}
