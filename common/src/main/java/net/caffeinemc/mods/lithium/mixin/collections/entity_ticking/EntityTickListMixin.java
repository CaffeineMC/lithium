package net.caffeinemc.mods.lithium.mixin.collections.entity_ticking;

import it.unimi.dsi.fastutil.ints.Int2ObjectLinkedOpenHashMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.entity.EntityTickList;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityTickList.class)
public class EntityTickListMixin {
    @Shadow
    private @Nullable Int2ObjectMap<Entity> iterated;

    @Shadow
    private Int2ObjectMap<Entity> active;

    @Shadow
    private Int2ObjectMap<Entity> passive;

    /**
     * @author 2No2Name
     * @reason avoid slow iteration, allocate instead
     */
    @Inject(method = "ensureActiveIsNotIterated", at = @At(value = "INVOKE", target = "Lit/unimi/dsi/fastutil/ints/Int2ObjectMap;clear()V"), cancellable = true)
    private void useCloneInstead(CallbackInfo ci) {
        if (this.iterated == this.active && this.active instanceof Int2ObjectLinkedOpenHashMap<Entity> map) {
            this.passive = this.active;
            this.active = map.clone();
            ci.cancel();
        }
    }
}
