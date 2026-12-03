package net.caffeinemc.mods.lithium.common.block;

import net.caffeinemc.mods.lithium.common.ai.pathing.BlockStatePathingCache;
import net.caffeinemc.mods.lithium.common.ai.pathing.PathNodeCache;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.pathfinder.PathType;

import java.util.ArrayList;
import java.util.Set;

public class BlockStateFlags {
    public static final boolean ENABLED = BlockCountingSection.class.isAssignableFrom(LevelChunkSection.class);
    public static final int NUM_TRACKED_FLAGS;
    public static final TrackedBlockStatePredicate[] TRACKED_FLAGS;
    public static int tracked_flags_version = 1;

    //Counting flags
    public static final TrackedBlockStatePredicate OVERSIZED_SHAPE;
    public static final TrackedBlockStatePredicate PATH_NOT_OPEN;
    public static final TrackedBlockStatePredicate RANDOM_TICKING;

    public static final TrackedBlockStatePredicate[] FLAGS;
    public static final int FALLBACK_FLAGS;

    //Non counting flags
//    public static final TrackedBlockStatePredicate ENTITY_TOUCHABLE;

    static {
        ArrayList<TrackedBlockStatePredicate> countingFlags = new ArrayList<>();

        //TODO add each flag if and only if it is going to be used (corresponding mixins enabled)
        //noinspection ConstantValue
        OVERSIZED_SHAPE = new TrackedBlockStatePredicate(countingFlags.size(), true, Set.of()) {
            @Override
            public boolean test(BlockState operand) {
                return operand.hasLargeCollisionShape();
            }
        };
        countingFlags.add(OVERSIZED_SHAPE);

        if (BlockStatePathingCache.class.isAssignableFrom(BlockBehaviour.BlockStateBase.class)) {
            PATH_NOT_OPEN = new TrackedBlockStatePredicate(countingFlags.size(), true, Set.of(Registries.FLUID, Registries.BLOCK)) {
                @Override
                public boolean test(BlockState operand) {
                    return PathNodeCache.getNeighborPathNodeType(operand) != PathType.OPEN;  //type may be null -> is dangerous as fallback
                }
            };
            countingFlags.add(PATH_NOT_OPEN);
        } else {
            PATH_NOT_OPEN = null;
        }

        RANDOM_TICKING = new TrackedBlockStatePredicate(countingFlags.size(), true, Set.of()) {
            @Override
            public boolean test(BlockState operand) {
                return operand.isRandomlyTicking() || operand.getFluidState().isRandomlyTicking();
            }
        };
        countingFlags.add(RANDOM_TICKING);

        NUM_TRACKED_FLAGS = countingFlags.size();
        TRACKED_FLAGS = countingFlags.toArray(new TrackedBlockStatePredicate[NUM_TRACKED_FLAGS]);

        ArrayList<TrackedBlockStatePredicate> flags = new ArrayList<>(countingFlags);

        //TODO re-add block touching optimization removed for 1.21.5
//        ENTITY_TOUCHABLE = new TrackedBlockStatePredicate(flags.size(), true, Set.of(Registries.BLOCK, Registries.FLUID)) {
//            @Override
//            public boolean test(BlockState operand) {
//                return ReflectionUtil.isBlockStateEntityTouchable(operand) || operand.is(Blocks.LAVA) || operand.is(BlockTags.FIRE); //Fire and Lava explicit as they need to be added to the set of touched blocks too
//            }
//        };
//        flags.add(ENTITY_TOUCHABLE);


        FLAGS = flags.toArray(new TrackedBlockStatePredicate[0]);

        int fallbackFlags = 0;
        for (int i = 0; i < BlockStateFlags.FLAGS.length; i++) {
            //noinspection ConstantConditions
            fallbackFlags |= (BlockStateFlags.FLAGS[i].getFallbackResult() ? 1 : 0) << i;
        }
        FALLBACK_FLAGS = fallbackFlags;
    }
}
