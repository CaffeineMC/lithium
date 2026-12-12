package net.caffeinemc.mods.lithium.mixin.alloc.nbt;

import com.llamalad7.mixinextras.expression.Definition;
import com.llamalad7.mixinextras.expression.Expression;
import com.llamalad7.mixinextras.sugar.Local;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.HashMap;
import java.util.Map;

/**
 * Use {@link Object2ObjectOpenHashMap} instead of {@link HashMap} to reduce NBT memory consumption and improve
 * iteration speed.
 *
 * @author Maity
 */
@Mixin(CompoundTag.class)
public class CompoundTagMixin {

    @Unique
    private static final HashMap<String, Tag> DUMMY = new HashMap<>();

    @Shadow
    @Final
    private Map<String, Tag> tags;

    @ModifyArg(
            method = "<init>()V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/nbt/CompoundTag;<init>(Ljava/util/Map;)V")
    )
    private static Map<String, Tag> createEmptyObject2ObjectOpenHashMap(Map<String, Tag> oldMap) {
        return new Object2ObjectOpenHashMap<>();
    }

    @Redirect(
            method = "<init>()V",
            at = @At(
                    value = "NEW",
                    target = "()Ljava/util/HashMap;",
                    remap = false
            )
    )
    private static HashMap<?, ?> getDummyMap() {
        return DUMMY;
    }

    @ModifyArg(
            method = "shallowCopy",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/nbt/CompoundTag;<init>(Ljava/util/Map;)V")
    )
    private Map<String, Tag> shallowCopyToObject2ObjectOpenHashMap(Map<String, Tag> oldMap) {
        return new Object2ObjectOpenHashMap<>(this.tags);
    }

    @Redirect(
            method = "shallowCopy",
            at = @At(
                    value = "NEW",
                    target = "(Ljava/util/Map;)Ljava/util/HashMap;",
                    remap = false
            )
    )
    private static HashMap<?, ?> getDummyMap(Map<?, ?> m) {
        return DUMMY;
    }

    /**
     * @reason Use faster collection
     * @author Maity, 2No2Name
     */
    @Overwrite
    public CompoundTag copy() {
        // [VanillaCopy] HashMap is replaced with Object2ObjectOpenHashMap
        Object2ObjectOpenHashMap<String, Tag> newTags = new Object2ObjectOpenHashMap<>();
        this.tags.forEach((key, tag) -> newTags.put(key, tag.copy()));
        return new CompoundTag(newTags);
    }

    @Mixin(targets = "net/minecraft/nbt/CompoundTag$1")
    static class Type {

        @Unique
        private static final HashMap<String, Tag> DUMMY_MAP = new HashMap<>();

        @Definition(id = "values", local = @Local(type = Map.class, name = "values"))
        @Definition(id = "HashMap", type = HashMap.class)
        @Expression("values = new HashMap()")
        @ModifyVariable(
                method = "loadCompound",
                at = @At(value = "MIXINEXTRAS:EXPRESSION", shift = At.Shift.AFTER),
                name = "values")
        private static Map<String, Tag> createEmptyObject2ObjectOpenHashMap(Map<String, Tag> values) {
            return new Object2ObjectOpenHashMap<>();
        }

        @Redirect(
                method = "loadCompound",
                at = @At(
                        value = "NEW",
                        target = "()Ljava/util/HashMap;",
                        remap = false
                )
        )
        private static HashMap<?, ?> getDummyMap() {
            return DUMMY_MAP;
        }
    }
}
