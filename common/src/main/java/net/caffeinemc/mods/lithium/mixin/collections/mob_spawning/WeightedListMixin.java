package net.caffeinemc.mods.lithium.mixin.collections.mob_spawning;

import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.caffeinemc.mods.lithium.common.util.collections.HashedList;
import net.minecraft.util.random.Weighted;
import net.minecraft.util.random.WeightedList;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Collection;
import java.util.List;

@Mixin(WeightedList.class)
public class WeightedListMixin<E> {

    @Shadow
    @Final
    private List<Weighted<E>> items;

    @Redirect(method = "<init>(Ljava/util/List;)V", at = @At(value = "INVOKE", target = "Ljava/util/List;copyOf(Ljava/util/Collection;)Ljava/util/List;"))
    private List<Weighted<E>> init(Collection<Weighted<E>> coll) {
        return coll.size() > 4 ? new HashedList<>(coll, Weighted::value) : new ObjectArrayList<>(coll);
    }


    @Inject(
            method = "contains(Ljava/lang/Object;)Z", at = @At("HEAD"), cancellable = true
    )
    public void contains(E value, CallbackInfoReturnable<Boolean> cir) {
        if (this.items instanceof HashedList<?, ?> hashedList) {
            cir.setReturnValue(hashedList.containsMappedKey(value));
        }
    }

}
