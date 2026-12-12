package net.caffeinemc.mods.lithium.mixin.entity.inactive_navigations;

import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(PathNavigation.class)
public interface PathNavigationAccess {

    @Accessor("mob")
    Mob getMob();
}
