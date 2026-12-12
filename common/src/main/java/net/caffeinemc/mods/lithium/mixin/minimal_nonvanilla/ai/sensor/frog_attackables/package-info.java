@MixinConfigOption(
        description = "Speed up frog attackable sensor by checking entity type before visibility test.",
        nonVanillaBehavior = "As vanilla caches the visibility relation between entities for up to a second," +
                " this optimization is detectably different from vanilla:" +
                " If this sensor does not compute the visibility test, a later access might compute the visibility instead." +
                " That can cause a different result, since the later computation leads to a more updated result.",
        depends = @MixinConfigDependency(dependencyPath = "mixin.minimal_nonvanilla")
)
package net.caffeinemc.mods.lithium.mixin.minimal_nonvanilla.ai.sensor.frog_attackables;

import net.caffeinemc.gradle.MixinConfigDependency;
import net.caffeinemc.gradle.MixinConfigOption;