package net.caffeinemc.mods.lithium.common.world.chunk;

public interface ChunkHolderExtended {
    /**
     * Updates the last accessed timestamp for this chunk. This is used to determine if a ticket with sufficient level
     * was recently created for it.
     *
     * @param time The current time
     * @param level The ticket level that is requested
     * @return True if the chunk needs a new ticket to be created in order to retain it, otherwise false
     */
    boolean lithium$updateLastAccessTime(long time, int level);
}
