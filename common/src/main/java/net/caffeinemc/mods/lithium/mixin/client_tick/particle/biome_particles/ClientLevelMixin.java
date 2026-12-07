package net.caffeinemc.mods.lithium.mixin.client_tick.particle.biome_particles;

import net.caffeinemc.mods.lithium.common.client.SharedFields;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.storage.WritableLevelData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(ClientLevel.class)
public abstract class ClientLevelMixin extends Level {


    protected ClientLevelMixin(WritableLevelData levelData, ResourceKey<Level> dimension, RegistryAccess registryAccess, Holder<DimensionType> dimensionTypeRegistration, boolean isClientSide, int maxChainedNeighborUpdates) {
        super(levelData, dimension, registryAccess, dimensionTypeRegistration, isClientSide, maxChainedNeighborUpdates);
    }

    //Future work if still showing up in profiler: Can also check the nearby biome palettes for the particle-emitting nether biomes
    @Redirect(
            method = "doAnimateTick",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;isCollisionShapeFullBlock(Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/core/BlockPos;)Z")
    )
    private boolean evaluateChanceEarly(BlockState instance, BlockGetter blockGetter, BlockPos blockPos) {
        //TODO: future or non-vanilla biomes that have multiple ambient biome particle types (currently vanilla has 1
        // per biome at most) will have the effect that the probability is evaluated together, creating a correlation
        // that leads to a weird visual effect. E.g. if all particles have the same maximum chance,
        // they will always spawn together.
        float maximumParticleChance = Float.intBitsToFloat(SharedFields.MAXIMUM_BIOME_PARTICLE_CHANCE.get());
        return this.random.nextFloat() > maximumParticleChance || instance.isCollisionShapeFullBlock(blockGetter, blockPos);
    }
}
