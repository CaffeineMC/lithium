package net.caffeinemc.mods.lithium.common.block.entity;

public interface TickingBlockEntityWrapper {
    void lithium$setLastTickTime(long tickingOrder);

    long lithium$getLastTickTime();

    void lithium$startSleeping();

    boolean lithium$isSleeping();

    void lithium$stopSleeping();
}
