package com.quietus.enchantment;

import java.util.Set;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.util.StringRepresentable;
import net.minecraft.util.context.ContextKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.phys.AABB;

/**
 * Checks whether the victim entity is in water (water blocks, waterlogged blocks, or water cauldrons)
 * or strictly in rain (in rain and not in water).
 */
public record ImpalingWetStateCondition(State state) implements LootItemCondition {
    private static final double EPSILON = 1.0E-7;
    private static final double CAULDRON_INSET = 2.0 / 16.0;
    private static final double CAULDRON_BASE_Y = 4.0 / 16.0;

    public static final MapCodec<ImpalingWetStateCondition> MAP_CODEC = RecordCodecBuilder.mapCodec(
            instance -> instance.group(
                    State.CODEC.fieldOf("state").forGetter(ImpalingWetStateCondition::state)
            ).apply(instance, ImpalingWetStateCondition::new)
    );

    @Override
    public MapCodec<ImpalingWetStateCondition> codec() {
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
        return switch (this.state) {
            case WATER -> isInWaterOrWaterCauldron(entity);
            case RAIN_ONLY -> !isInWaterOrWaterCauldron(entity) && isInRain(entity);
        };
    }

    public static boolean isInWaterOrWaterCauldron(Entity entity) {
        Level level = entity.level();
        AABB box = entity.getBoundingBox();
        int minX = Mth.floor(box.minX + EPSILON);
        int minY = Mth.floor(box.minY + EPSILON);
        int minZ = Mth.floor(box.minZ + EPSILON);
        int maxX = Mth.floor(box.maxX - EPSILON);
        int maxY = Mth.floor(box.maxY - EPSILON);
        int maxZ = Mth.floor(box.maxZ - EPSILON);

        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int x = minX; x <= maxX; x++) {
            for (int y = minY; y <= maxY; y++) {
                for (int z = minZ; z <= maxZ; z++) {
                    pos.set(x, y, z);
                    FluidState fluidState = level.getFluidState(pos);
                    if (fluidState.is(FluidTags.WATER)) {
                        double fluidTop = y + fluidState.getHeight(level, pos);
                        if (box.maxY > y && box.minY < fluidTop) {
                            return true;
                        }
                    }

                    BlockState blockState = level.getBlockState(pos);
                    if (blockState.is(Blocks.WATER_CAULDRON)) {
                        int cauldronLevel = blockState.getValue(LayeredCauldronBlock.LEVEL);
                        double waterTop = y + (6.0 + cauldronLevel * 3.0) / 16.0;
                        if (box.intersects(
                                x + CAULDRON_INSET, y + CAULDRON_BASE_Y, z + CAULDRON_INSET,
                                x + 1.0 - CAULDRON_INSET, waterTop, z + 1.0 - CAULDRON_INSET
                        )) {
                            return true;
                        }
                    }
                }
            }
        }
        return false;
    }

    public static boolean isInRain(Entity entity) {
        Level level = entity.level();
        BlockPos pos = entity.blockPosition();
        return level.isRainingAt(pos)
                || level.isRainingAt(BlockPos.containing(pos.getX(), entity.getBoundingBox().maxY, pos.getZ()));
    }

    public enum State implements StringRepresentable {
        WATER("water"),
        RAIN_ONLY("rain_only");

        public static final Codec<State> CODEC = StringRepresentable.fromEnum(State::values);
        private final String name;

        State(String name) {
            this.name = name;
        }

        @Override
        public String getSerializedName() {
            return this.name;
        }
    }
}
