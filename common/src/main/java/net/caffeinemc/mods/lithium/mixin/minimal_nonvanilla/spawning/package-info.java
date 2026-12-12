@MixinConfigOption(
        description = "Optimizations to spawning conditions. Reorders the iteration over entities to match the chunks " +
                "and chunk sections, reducing the number of cache misses.",
        nonVanillaBehavior = "Might differ slightly from vanilla due to " +
                "floating point associativity differences when summing the spawning potential of density controlled " +
                "spawns, e.g. skeleton, ghast, enderman and strider spawns in certain nether biomes.",
        depends = @MixinConfigDependency(dependencyPath = "mixin.minimal_nonvanilla"))
package net.caffeinemc.mods.lithium.mixin.minimal_nonvanilla.spawning;

import net.caffeinemc.gradle.MixinConfigDependency;
import net.caffeinemc.gradle.MixinConfigOption;