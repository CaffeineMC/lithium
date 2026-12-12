package net.caffeinemc.mods.lithium.common.world;

import it.unimi.dsi.fastutil.Hash;
import it.unimi.dsi.fastutil.bytes.Byte2BooleanOpenHashMap;
import it.unimi.dsi.fastutil.bytes.Byte2ByteOpenHashMap;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Arrays;

/** All indices in a spread search fit in an unsigned byte. */
public final class FluidSpreadScratch implements AutoCloseable {
    private static final ThreadLocal<FluidSpreadScratch> SPARE = new ThreadLocal<>();

    public BlockState[] blocks;
    private BlockState[] otherBlocks;
    public final Byte2ByteOpenHashMap first = new Byte2ByteOpenHashMap();
    public final Byte2ByteOpenHashMap second = new Byte2ByteOpenHashMap();
    public final Byte2BooleanOpenHashMap holes = new Byte2BooleanOpenHashMap();
    public boolean usedFrontiers;

    private FluidSpreadScratch(int size) {
        this.blocks = new BlockState[size];
    }

    public static FluidSpreadScratch acquire(int size) {
        FluidSpreadScratch scratch = SPARE.get();
        if (scratch == null) {
            return new FluidSpreadScratch(size);
        }
        SPARE.set(null);
        if (scratch.blocks.length != size) {
            // Water and lava can alternate between two search radii.
            BlockState[] other = scratch.otherBlocks;
            scratch.otherBlocks = scratch.blocks;
            scratch.blocks = other != null && other.length == size ? other : new BlockState[size];
        }
        return scratch;
    }

    @Override
    public void close() {
        Arrays.fill(this.blocks, null);
        if (this.usedFrontiers) {
            this.usedFrontiers = false;
            this.holes.clear();
            this.first.clear();
            this.second.clear();
            // A larger table left by a previous search changes the frontier iteration order.
            if (!this.first.trim(Hash.DEFAULT_INITIAL_SIZE) || !this.second.trim(Hash.DEFAULT_INITIAL_SIZE)) {
                return;
            }
        }
        SPARE.set(this);
    }
}
