@MixinConfigOption(
        description = "Use more restrictive entity search for ones that depend on coordinate position not AABB intersection",
        depends = @MixinConfigDependency(dependencyPath = "mixin.alloc.entity_iteration")
)

package net.caffeinemc.mods.lithium.mixin.entity.position_based_entity_searches;
import net.caffeinemc.gradle.MixinConfigDependency;
import net.caffeinemc.gradle.MixinConfigOption;