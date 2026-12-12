package net.caffeinemc.mods.lithium.common.initialization;

import net.caffeinemc.mods.lithium.common.ai.pathing.BlockStatePathingCache;
import net.caffeinemc.mods.lithium.common.block.BlockStateFlagHolder;
import net.caffeinemc.mods.lithium.common.block.TrackedBlockStatePredicate;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.HashSet;

public class BlockInfoInitializer {
    public static final HashSet<ResourceKey<? extends Registry<?>>> ALL_DEPENDENCIES = new HashSet<>();

    private static final Object BLOCK_INFO_INITIALIZATION_LOCK = new Object();
    private static boolean blockInfoInitialized = false;

    private static final Logger LOGGER = LogManager.getLogger("LithiumBlockInfoInitializer");


    // Initialize the block info.
    public static void initializeBlockInfo() {
        synchronized (BLOCK_INFO_INITIALIZATION_LOCK) {
            try {
                resetBlockInfo(false); //First clear all values, since maybe recalculation uses other otherwise cached values
                initializePathNodeTypeCache();
                initializeBlockStateFlags();
            } catch (Exception e) {
                resetBlockInfo(true);
                throw e;
            }
            blockInfoInitialized = true;
        }
    }

    private static void initializePathNodeTypeCache() {
        if (BlockStatePathingCache.class.isAssignableFrom(BlockState.class)) {
            BlockInfoInitializer.ALL_DEPENDENCIES.addAll(BlockStatePathingCache.PATH_TYPE_DEPENDENCIES);
            for (BlockState blockState : Block.BLOCK_STATE_REGISTRY) {
                try {
                    ((BlockStatePathingCache) blockState).lithium$initializePathNodeTypeCache();
                } catch (Exception e) {
                    LOGGER.error("Failed to initialize path node type cache for block state: {}. Using unoptimized fallback.", blockState, e);
                }
            }
        }
    }

    private static void initializeBlockStateFlags() {
        if (BlockStateFlagHolder.class.isAssignableFrom(BlockState.class)) {
            for (BlockState blockState : Block.BLOCK_STATE_REGISTRY) {
                try {
                    ((BlockStateFlagHolder) blockState).lithium$initializeFlags();
                } catch (Exception e) {
                    LOGGER.error("Failed to initialize block state flags for block state {}. Using fallback flags.", blockState, e);
                }
            }
        }
    }

    public static void resetBlockInfo(boolean force) {
        synchronized (BLOCK_INFO_INITIALIZATION_LOCK) {
            if (!blockInfoInitialized && !force) {
                return;
            }
            if (BlockStatePathingCache.class.isAssignableFrom(BlockState.class)) {
                for (BlockState blockState : Block.BLOCK_STATE_REGISTRY) {
                    ((BlockStatePathingCache) blockState).lithium$clearPathTypeCache();
                }
            }

            if (BlockStateFlagHolder.class.isAssignableFrom(BlockState.class) && TrackedBlockStatePredicate.FULLY_INITIALIZED.get()) {
                for (BlockState blockState : Block.BLOCK_STATE_REGISTRY) {
                    ((BlockStateFlagHolder) blockState).lithium$resetFlags();
                }
            }

            blockInfoInitialized = false;
        }
    }

    public static int initializeBlockInfoAndGetFlags(BlockStateFlagHolder blockStateFlagHolder) {
        synchronized (BLOCK_INFO_INITIALIZATION_LOCK) {
            Integer flags = blockStateFlagHolder.lithium$getAllFlagsOrNull();
            while (flags == null) {
                initializeBlockInfo();
                flags = blockStateFlagHolder.lithium$getAllFlagsOrNull();
                //Never loops, but in case something goes wrong the game freezes instead of crashing, lowering likelihood of world corruption
            }
            return flags;
        }
    }
}