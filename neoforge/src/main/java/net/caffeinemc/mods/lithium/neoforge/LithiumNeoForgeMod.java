package net.caffeinemc.mods.lithium.neoforge;

import net.caffeinemc.mods.lithium.common.block.TrackedBlockStatePredicate;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.registries.datamaps.DataMapsUpdatedEvent;

@Mod(value = "lithium")
public class LithiumNeoForgeMod {
    public LithiumNeoForgeMod(IEventBus bus, ModContainer modContainer) {
        NeoForge.EVENT_BUS.addListener(DataMapsUpdatedEvent.class, event -> {
            TrackedBlockStatePredicate.onTagRebind(event.getRegistryKey());
        });
    }
}