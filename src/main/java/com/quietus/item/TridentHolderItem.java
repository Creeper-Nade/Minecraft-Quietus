package com.quietus.item;

import com.quietus.item.component.TridentHolderContents;
import com.quietus.tags.QuietusTags;
import java.util.Map;
import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.entity.projectile.arrow.ThrownTrident;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.item.TridentItem;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * Unstackable single-trident holder with vanilla bundle-style inventory interactions.
 */
public class TridentHolderItem extends Item {
    public TridentHolderItem(Item.Properties properties) {
        super(properties);
    }

    public static boolean isValidTrident(ItemStack stack) {
        return !stack.isEmpty() && stack.is(QuietusTags.Items.TRIDENTS);
    }

    /**
     * Checks held items, then hotbar, then the rest of the player's inventory for a bonded
     * trident holder with {@code present == false} matching {@code candidate} (ignoring durability).
     * If found, marks it present and updates the stored trident's durability component.
     */
    public static boolean tryInsertPickedUpTrident(Player player, ItemStack candidate) {
        if (!isValidTrident(candidate)) {
            return false;
        }
        if (tryInsertIntoHolder(player.getMainHandItem(), candidate)
                || tryInsertIntoHolder(player.getOffhandItem(), candidate)) {
            player.getInventory().setChanged();
            return true;
        }
        Inventory inventory = player.getInventory();
        int selectedSlot = inventory.getSelectedSlot();
        for (int i = 0; i < Inventory.SELECTION_SIZE; i++) {
            if (i == selectedSlot) {
                continue;
            }
            if (tryInsertIntoHolder(inventory.getItem(i), candidate)) {
                inventory.setChanged();
                return true;
            }
        }
        for (int i = Inventory.SELECTION_SIZE; i < Inventory.INVENTORY_SIZE; i++) {
            if (tryInsertIntoHolder(inventory.getItem(i), candidate)) {
                inventory.setChanged();
                return true;
            }
        }
        return false;
    }

    private static boolean tryInsertIntoHolder(ItemStack holder, ItemStack candidate) {
        if (holder.isEmpty() || !(holder.getItem() instanceof TridentHolderItem)) {
            return false;
        }
        TridentHolderContents contents = holder.get(QuietusComponents.TRIDENT_HOLDER_CONTENTS.get());
        if (contents == null || contents.present()) {
            return false;
        }
        ItemStack stored = contents.createTridentStack();
        if (!checkForSameTrident(stored, candidate)) {
            return false;
        }
        ItemStack updated = stored.copyWithCount(1);
        if (candidate.has(DataComponents.DAMAGE)) {
            updated.set(DataComponents.DAMAGE, candidate.get(DataComponents.DAMAGE));
        } else {
            updated.remove(DataComponents.DAMAGE);
        }
        installTrident(holder, updated);
        return true;
    }

    /**
     * Captures the holder's current {@code attribute_modifiers}, {@code enchantments},
     * {@code attack_range}, and {@code use_cooldown} components into {@code holder_components},
     * then overrides them with {@code trident}'s.
     */
    private static void installTrident(ItemStack holder, ItemStack trident) {
        ItemStack single = trident.copyWithCount(1);
        DataComponentPatch savedHolderComponents = captureHolderComponents(holder);
        holder.set(DataComponents.ATTRIBUTE_MODIFIERS, single.getAttributeModifiers());
        holder.set(DataComponents.ENCHANTMENTS, single.getOrDefault(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY));
        if (single.has(DataComponents.ATTACK_RANGE)) {
            holder.set(DataComponents.ATTACK_RANGE, single.get(DataComponents.ATTACK_RANGE));
        } else {
            holder.remove(DataComponents.ATTACK_RANGE);
        }
        if (single.has(DataComponents.USE_COOLDOWN)) {
            holder.set(DataComponents.USE_COOLDOWN, single.get(DataComponents.USE_COOLDOWN));
        } else {
            holder.remove(DataComponents.USE_COOLDOWN);
        }
        holder.set(
                QuietusComponents.TRIDENT_HOLDER_CONTENTS.get(),
                TridentHolderContents.ofPresent(single, savedHolderComponents)
        );
    }

    private static DataComponentPatch captureHolderComponents(ItemStack holder) {
        DataComponentPatch.Builder builder = DataComponentPatch.builder();
        for (Map.Entry<DataComponentType<?>, Optional<?>> entry : holder.getComponentsPatch().entrySet()) {
            DataComponentType<?> type = entry.getKey();
            if (type == DataComponents.ATTRIBUTE_MODIFIERS
                    || type == DataComponents.ENCHANTMENTS
                    || type == DataComponents.ATTACK_RANGE
                    || type == DataComponents.USE_COOLDOWN) {
                copyPatchEntry(builder, type, entry.getValue());
            }
        }
        return builder.build();
    }

    @SuppressWarnings("unchecked")
    private static <T> void copyPatchEntry(
            DataComponentPatch.Builder builder,
            DataComponentType<T> type,
            Optional<?> value
    ) {
        if (value.isPresent()) {
            builder.set(type, (T) value.get());
        } else {
            builder.remove(type);
        }
    }

    private static void restoreHolderComponents(ItemStack holder, DataComponentPatch savedPatch) {
        restoreComponent(holder, savedPatch, DataComponents.ATTRIBUTE_MODIFIERS);
        restoreComponent(holder, savedPatch, DataComponents.ENCHANTMENTS);
        restoreComponent(holder, savedPatch, DataComponents.ATTACK_RANGE);
        restoreComponent(holder, savedPatch, DataComponents.USE_COOLDOWN);
    }

    private static <T> void restoreComponent(
            ItemStack holder,
            DataComponentPatch savedPatch,
            DataComponentType<T> type
    ) {
        T restored = savedPatch.get(holder.getItem().components(), type);
        if (restored != null) {
            holder.set(type, restored);
        } else {
            holder.remove(type);
        }
    }

    /**
     * Checks for the same trident (same id and DataComponent, but omits durability Data Component)
     * @param stored the trident item last held in this holder, to compare with
     * @param candidate the input trident to be compared
     * @return whether the tridents match
     */
    public static boolean checkForSameTrident(ItemStack stored, ItemStack candidate) {
        if (!stored.is(candidate.getItem())) {
            return false;
        }
        ItemStack normalizedStored = stored.copyWithCount(1);
        ItemStack normalizedCandidate = candidate.copyWithCount(1);
        normalizedStored.remove(DataComponents.DAMAGE);
        normalizedCandidate.remove(DataComponents.DAMAGE);
        return ItemStack.isSameItemSameComponents(normalizedStored, normalizedCandidate);
    }

    public static @Nullable ItemStackTemplate getPresentTrident(ItemStack stack) {
        TridentHolderContents contents = stack.get(QuietusComponents.TRIDENT_HOLDER_CONTENTS.get());
        return contents != null && contents.hasPresentTrident() ? contents.trident() : null;
    }

    @Override
    public void hurtEnemy(ItemStack holder, LivingEntity mob, LivingEntity attacker) {
        TridentHolderContents contents = holder.get(QuietusComponents.TRIDENT_HOLDER_CONTENTS.get());
        if (contents == null || !contents.hasPresentTrident()) {
            return;
        }
        ItemStack trident = contents.createTridentStack();
        if (trident.hurtEnemy(mob, attacker)) {
            trident.postHurtEnemy(mob, attacker);
            if (trident.isEmpty()) {
                restoreHolderComponents(holder, contents.holderComponents());
                holder.remove(QuietusComponents.TRIDENT_HOLDER_CONTENTS.get());
            } else {
                holder.set(
                        QuietusComponents.TRIDENT_HOLDER_CONTENTS.get(),
                        TridentHolderContents.ofPresent(trident, contents.holderComponents())
                );
            }
        }
    }

    @Override
    public ItemAttributeModifiers getDefaultAttributeModifiers(ItemStack stack) {
        TridentHolderContents contents = stack.get(QuietusComponents.TRIDENT_HOLDER_CONTENTS.get());
        if (contents == null || !contents.hasPresentTrident()) {
            return super.getDefaultAttributeModifiers(stack);
        }
        return contents.createTridentStack().getAttributeModifiers();
    }

    @Override
    public ItemUseAnimation getUseAnimation(ItemStack stack) {
        TridentHolderContents contents = stack.get(QuietusComponents.TRIDENT_HOLDER_CONTENTS.get());
        if (contents != null && contents.hasPresentTrident()) {
            return contents.createTridentStack().getUseAnimation();
        }
        return super.getUseAnimation(stack);
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity user) {
        TridentHolderContents contents = stack.get(QuietusComponents.TRIDENT_HOLDER_CONTENTS.get());
        if (contents != null && contents.hasPresentTrident()) {
            return contents.createTridentStack().getUseDuration(user);
        }
        return super.getUseDuration(stack, user);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack holder = player.getItemInHand(hand);
        TridentHolderContents contents = holder.get(QuietusComponents.TRIDENT_HOLDER_CONTENTS.get());
        if (contents == null || !contents.hasPresentTrident()) {
            return InteractionResult.PASS;
        }
        ItemStack trident = contents.createTridentStack();
        if (trident.nextDamageWillBreak()) {
            return InteractionResult.FAIL;
        }
        player.startUsingItem(hand);
        return InteractionResult.CONSUME;
    }

    @Override
    public boolean releaseUsing(ItemStack holder, Level level, LivingEntity entity, int remainingTime) {
        if (!(entity instanceof Player player)) {
            return false;
        }
        TridentHolderContents contents = holder.get(QuietusComponents.TRIDENT_HOLDER_CONTENTS.get());
        if (contents == null || !contents.hasPresentTrident()) {
            return false;
        }
        int timeHeld = this.getUseDuration(holder, entity) - remainingTime;
        if (timeHeld < TridentItem.THROW_THRESHOLD_TIME) {
            return false;
        }
        ItemStack trident = contents.createTridentStack();
        boolean canRiptide = player.isInWaterOrRain() && !player.isPassenger();
        float rawSpinStrength = EnchantmentHelper.getTridentSpinAttackStrength(trident, player);
        float riptideStrength = canRiptide ? rawSpinStrength : 0.0F;
        if (trident.nextDamageWillBreak()) {
            return false;
        }

        Holder<SoundEvent> sound = !canRiptide && rawSpinStrength > 0.0F
                ? SoundEvents.TRIDENT_THROW
                : EnchantmentHelper.pickHighestLevel(trident, EnchantmentEffectComponents.TRIDENT_SOUND)
                        .orElse(SoundEvents.TRIDENT_THROW);
        player.awardStat(Stats.ITEM_USED.get(this));

        if (level instanceof ServerLevel serverLevel) {
            trident.hurtWithoutBreaking(1, player);
            if (riptideStrength == 0.0F) {
                ItemStack thrownStack = trident.copyWithCount(1);
                if (!player.hasInfiniteMaterials()) {
                    restoreHolderComponents(holder, contents.holderComponents());
                    holder.set(
                            QuietusComponents.TRIDENT_HOLDER_CONTENTS.get(),
                            new TridentHolderContents(false, ItemStackTemplate.fromNonEmptyStack(thrownStack), DataComponentPatch.EMPTY)
                    );
                }
                ThrownTrident thrownTrident = Projectile.spawnProjectileFromRotation(
                        ThrownTrident::new, serverLevel, thrownStack, player, 0.0F, TridentItem.PROJECTILE_SHOOT_POWER, 1.0F
                );
                if (player.hasInfiniteMaterials()) {
                    thrownTrident.pickup = AbstractArrow.Pickup.CREATIVE_ONLY;
                }
                level.playSound(null, thrownTrident, sound.value(), SoundSource.PLAYERS, 1.0F, 1.0F);
                return true;
            }
            holder.set(
                    QuietusComponents.TRIDENT_HOLDER_CONTENTS.get(),
                    TridentHolderContents.ofPresent(trident, contents.holderComponents())
            );
        }

        if (riptideStrength > 0.0F) {
            float yRot = player.getYRot();
            float xRot = player.getXRot();
            float xd = -Mth.sin(yRot * (float) (Math.PI / 180.0)) * Mth.cos(xRot * (float) (Math.PI / 180.0));
            float yd = -Mth.sin(xRot * (float) (Math.PI / 180.0));
            float zd = Mth.cos(yRot * (float) (Math.PI / 180.0)) * Mth.cos(xRot * (float) (Math.PI / 180.0));
            float dist = Mth.sqrt(xd * xd + yd * yd + zd * zd);
            xd *= riptideStrength / dist;
            yd *= riptideStrength / dist;
            zd *= riptideStrength / dist;
            player.push(xd, yd, zd);
            player.startAutoSpinAttack(20, 8.0F, trident);
            if (player.onGround()) {
                player.move(MoverType.SELF, new Vec3(0.0, 1.1999999F, 0.0));
            }
            level.playSound(null, player, sound.value(), SoundSource.PLAYERS, 1.0F, 1.0F);
            return true;
        }
        return false;
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        TridentHolderContents contents = stack.get(QuietusComponents.TRIDENT_HOLDER_CONTENTS.get());
        if (contents != null && contents.hasPresentTrident()) {
            return contents.createTridentStack().isBarVisible();
        }
        return super.isBarVisible(stack);
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        TridentHolderContents contents = stack.get(QuietusComponents.TRIDENT_HOLDER_CONTENTS.get());
        if (contents != null && contents.hasPresentTrident()) {
            return contents.createTridentStack().getBarWidth();
        }
        return super.getBarWidth(stack);
    }

    @Override
    public int getBarColor(ItemStack stack) {
        TridentHolderContents contents = stack.get(QuietusComponents.TRIDENT_HOLDER_CONTENTS.get());
        if (contents != null && contents.hasPresentTrident()) {
            return contents.createTridentStack().getBarColor();
        }
        return super.getBarColor(stack);
    }

    @Override
    public boolean overrideStackedOnOther(ItemStack self, Slot slot, ClickAction clickAction, Player player) {
        if (self.getCount() != 1) {
            return false;
        }
        ItemStack other = slot.getItem();
        TridentHolderContents contents = self.get(QuietusComponents.TRIDENT_HOLDER_CONTENTS.get());
        boolean holdingTrident = contents != null && contents.hasPresentTrident();
        if (clickAction == ClickAction.PRIMARY && !holdingTrident && isValidTrident(other)) {
            ItemStack taken = slot.safeTake(other.getCount(), 1, player);
            if (!taken.isEmpty()) {
                installTrident(self, taken);
                playInsertSound(player);
            } else {
                playInsertFailSound(player);
            }
            this.broadcastChangesOnContainerMenu(player);
            return true;
        } else if (clickAction == ClickAction.SECONDARY && holdingTrident && other.isEmpty()) {
            ItemStack trident = contents.createTridentStack();
            ItemStack remainder = slot.safeInsert(trident);
            if (remainder.isEmpty()) {
                restoreHolderComponents(self, contents.holderComponents());
                self.remove(QuietusComponents.TRIDENT_HOLDER_CONTENTS.get());
                playRemoveOneSound(player);
            }
            this.broadcastChangesOnContainerMenu(player);
            return true;
        }
        return false;
    }

    @Override
    public boolean overrideOtherStackedOnMe(
            ItemStack self,
            ItemStack other,
            Slot slot,
            ClickAction clickAction,
            Player player,
            SlotAccess carriedItem
    ) {
        if (self.getCount() != 1) {
            return false;
        }
        TridentHolderContents contents = self.get(QuietusComponents.TRIDENT_HOLDER_CONTENTS.get());
        boolean holdingTrident = contents != null && contents.hasPresentTrident();
        if (clickAction == ClickAction.PRIMARY && !holdingTrident && isValidTrident(other)) {
            if (slot.allowModification(player)) {
                ItemStack taken = other.split(1);
                installTrident(self, taken);
                playInsertSound(player);
            } else {
                playInsertFailSound(player);
            }
            this.broadcastChangesOnContainerMenu(player);
            return true;
        } else if (clickAction == ClickAction.SECONDARY && holdingTrident && other.isEmpty()) {
            if (slot.allowModification(player)) {
                ItemStack trident = contents.createTridentStack();
                restoreHolderComponents(self, contents.holderComponents());
                self.remove(QuietusComponents.TRIDENT_HOLDER_CONTENTS.get());
                carriedItem.set(trident);
                playRemoveOneSound(player);
            }
            this.broadcastChangesOnContainerMenu(player);
            return true;
        }
        return false;
    }

    private static void playRemoveOneSound(Entity entity) {
        entity.playSound(SoundEvents.BUNDLE_REMOVE_ONE, 0.8F, 0.8F + entity.level().getRandom().nextFloat() * 0.4F);
    }

    private static void playInsertSound(Entity entity) {
        entity.playSound(SoundEvents.BUNDLE_INSERT, 0.8F, 0.8F + entity.level().getRandom().nextFloat() * 0.4F);
    }

    private static void playInsertFailSound(Entity entity) {
        entity.playSound(SoundEvents.BUNDLE_INSERT_FAIL, 1.0F, 1.0F);
    }

    private void broadcastChangesOnContainerMenu(Player player) {
        AbstractContainerMenu containerMenu = player.containerMenu;
        if (containerMenu != null) {
            containerMenu.slotsChanged(player.getInventory());
        }
    }
}
