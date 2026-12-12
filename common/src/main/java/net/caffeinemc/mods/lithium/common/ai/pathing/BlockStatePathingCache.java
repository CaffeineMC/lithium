package net.caffeinemc.mods.lithium.common.ai.pathing;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.pathfinder.PathType;

import java.util.Set;

public interface BlockStatePathingCache {
    Set<ResourceKey<? extends Registry<? extends Object>>> PATH_TYPE_DEPENDENCIES = Set.of(Registries.FLUID, Registries.BLOCK);

    PathType lithium$getPathNodeType();

    PathType lithium$getNeighborPathNodeType();

    void lithium$clearPathTypeCache();

    void lithium$initializePathNodeTypeCache();
}
