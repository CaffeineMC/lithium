package net.caffeinemc.mods.lithium.mixin.util.data_storage;

import com.llamalad7.mixinextras.sugar.Local;
import net.caffeinemc.mods.lithium.common.world.LithiumData;
import net.minecraft.core.RegistryAccess;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Level.class)
public class LevelMixin implements LithiumData {

    @Unique
    private Data storage;

    @Inject(method = "<init>", at = @At("RETURN"))
    private void initLithiumData(CallbackInfo ci, @Local(argsOnly = true, name = "registryAccess") RegistryAccess registryAccess) {
        this.storage = new Data(registryAccess);
    }

    @Override
    public Data lithium$getData() {
        return this.storage;
    }
}
