package net.caffeinemc.mods.lithium.mixin.world.chunk_access;

import net.caffeinemc.mods.lithium.common.world.chunk.ChunkHolderExtended;
import net.minecraft.server.level.ChunkHolder;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(ChunkHolder.class)
public class ChunkHolderMixin implements ChunkHolderExtended {

    @Unique
    private long lastRequestTime;
    @Unique
    private int lastRequestLevel = Integer.MAX_VALUE;

    @Override
    public boolean lithium$updateLastAccessTime(long time, int level) {
        if (this.lastRequestTime == time && this.lastRequestLevel <= level) {
            return false;
        }

        this.lastRequestTime = time;
        this.lastRequestLevel = level;
        return true;
    }
}
