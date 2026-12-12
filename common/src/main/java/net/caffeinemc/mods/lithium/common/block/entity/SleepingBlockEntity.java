package net.caffeinemc.mods.lithium.common.block.entity;

public interface SleepingBlockEntity {

    TickingBlockEntityWrapper lithium$getTickWrapper();

    void lithium$setTickWrapper(TickingBlockEntityWrapper tickWrapper);

    default boolean lithium$startSleeping() {
        TickingBlockEntityWrapper tickWrapper = this.lithium$getTickWrapper();
        if (tickWrapper == null) {
            return false;
        }
        tickWrapper.lithium$startSleeping();
        return true;
    }

    default void lithium$stopSleeping() {
        TickingBlockEntityWrapper tickWrapper = this.lithium$getTickWrapper();
        if (tickWrapper == null) {
            return;
        }
        tickWrapper.lithium$stopSleeping();
    }


    default boolean lithium$isSleeping() {
        TickingBlockEntityWrapper tickWrapper = this.lithium$getTickWrapper();
        if (tickWrapper == null) {
            return false;
        }
        return tickWrapper.lithium$isSleeping();
    }
}
