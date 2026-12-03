package net.caffeinemc.mods.lithium.mixin.util.initialization;

import net.caffeinemc.mods.lithium.common.block.TrackedBlockStatePredicate;
import net.minecraft.core.MappedRegistry;
import net.minecraft.core.WritableRegistry;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * We must invalidate our cached information which is based on block tags when the block tags change.
 * This hooks into the tag reload code, which is used when block tags change.
 */
@Mixin(MappedRegistry.class)
public abstract class MappedRegistryMixin<T> implements WritableRegistry<T> {

    @Inject(
            method = "refreshTagsInHolders",
            at = @At("RETURN")
    )
    private void onTagRebind(CallbackInfo ci) {
        TrackedBlockStatePredicate.onTagRebind(this.key());
    }
}
