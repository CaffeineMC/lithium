package net.caffeinemc.mods.lithium.common.block;

import net.caffeinemc.mods.lithium.common.initialization.BlockInfoInitializer;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.state.BlockState;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Predicate;

public abstract class TrackedBlockStatePredicate implements Predicate<BlockState> {
    private static final Logger LOGGER = LogManager.getLogger("Lithium");

    public static final AtomicBoolean FULLY_INITIALIZED;

    static {
        FULLY_INITIALIZED = new AtomicBoolean(false);
        if (!BlockStateFlags.ENABLED) { //classload the BlockStateFlags class which initializes the content of ALL_FLAGS
            LOGGER.warn("Lithium Cached BlockState Flags are disabled!");
        }
    }

    private final int index;
    private final boolean fallbackResult;

    public TrackedBlockStatePredicate(int index, boolean fallbackResult, Set<ResourceKey<? extends Registry<?>>> dependencies) {
        if (FULLY_INITIALIZED.get()) {
            throw new IllegalStateException("Lithium Cached BlockState Flags: Cannot register more flags after assuming to be fully initialized.");
        }
        this.index = index;
        this.fallbackResult = fallbackResult;
        BlockInfoInitializer.ALL_DEPENDENCIES.addAll(dependencies);
    }

    public static void onTagRebind(ResourceKey<? extends Registry<?>> registry) {
        //Assuming vanilla already ensures thread safety here, since tag rebinding is logically critical.
        if (BlockInfoInitializer.ALL_DEPENDENCIES.contains(registry)) {
            BlockInfoInitializer.resetBlockInfo(false); //Invalidation for block state flag fields and path node type cache fields
            BlockStateFlags.tracked_flags_version++; //Invalidation for chunk section data
        }
    }

    public int getIndex() {
        return this.index;
    }

    public boolean getFallbackResult() {
        return this.fallbackResult;
    }
}
