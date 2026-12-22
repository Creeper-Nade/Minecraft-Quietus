package com.quietus.enchantment;

import java.util.Set;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.context.ContextKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.phys.AABB;

/**
 * Sky-visibility check for Channeling post-attack strikes that fixes vanilla's feet-based
 * {@code can_see_sky} check failing for mobs sunk into blocks (soul sand, honey, mud, 8-layer snow),
 * riding vehicles (boats/minecarts), or inside skylight-attenuating blocks (water, lava, powder snow, cobweb).
 */
public final class ChannelingCanSeeSkyCondition implements LootItemCondition {
    private static final double EPSILON = 1.0E-7;
    public static final ChannelingCanSeeSkyCondition INSTANCE = new ChannelingCanSeeSkyCondition();
    public static final MapCodec<ChannelingCanSeeSkyCondition> MAP_CODEC = MapCodec.unit(INSTANCE);

    private ChannelingCanSeeSkyCondition() {
    }

    @Override
    public MapCodec<ChannelingCanSeeSkyCondition> codec() {
        return MAP_CODEC;
    }

    @Override
    public Set<ContextKey<?>> getReferencedContextParams() {
        return Set.of(LootContextParams.THIS_ENTITY);
    }

    @Override
    public boolean test(LootContext context) {
        Entity entity = context.getOptionalParameter(LootContextParams.THIS_ENTITY);
        if (entity == null) {
            return false;
        }
        return canChannelingSeeSky(entity);
    }

    public static boolean canChannelingSeeSky(Entity entity) {
        Level level = entity.level();
        if (level.canSeeSky(entity.blockPosition())) {
            return true;
        }

        // Start from the top of the entity's bounding box so sunken feet (soul sand, honey, mud,
        // 8-layer snow) and vehicle riding offsets (boats/minecarts) do not block sky visibility.
        AABB box = entity.getBoundingBox();
        int feetY = entity.blockPosition().getY();
        double topY = Math.max(box.minY, box.maxY - EPSILON);
        BlockPos.MutableBlockPos pos = BlockPos.containing(entity.getX(), topY, entity.getZ()).mutable();
        int maxY = level.getMaxY();

        while (pos.getY() <= maxY) {
            if (level.canSeeSky(pos)) {
                return true;
            }
            if (!isPassThroughForChanneling(level, pos, pos.getY() == feetY)) {
                return false;
            }
            pos.move(Direction.UP);
        }
        return true;
    }

    private static boolean isPassThroughForChanneling(Level level, BlockPos pos, boolean atFeet) {
        FluidState fluidState = level.getFluidState(pos);
        if (fluidState.is(FluidTags.WATER) || fluidState.is(FluidTags.LAVA)) {
            return true;
        }
        BlockState state = level.getBlockState(pos);
        if (state.is(Blocks.POWDER_SNOW) || state.is(Blocks.COBWEB)) {
            return true;
        }
        return atFeet && (state.is(Blocks.SOUL_SAND)
                || state.is(Blocks.HONEY_BLOCK)
                || state.is(Blocks.MUD)
                || (state.is(Blocks.SNOW) && state.getValue(SnowLayerBlock.LAYERS) == 8));
    }
}
