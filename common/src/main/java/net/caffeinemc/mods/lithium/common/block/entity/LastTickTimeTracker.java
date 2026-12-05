package net.caffeinemc.mods.lithium.common.block.entity;

public interface LastTickTimeTracker {
    void lithium$setLastTickTime(long tickingOrder);

    long lithium$getLastTickTime();
}
