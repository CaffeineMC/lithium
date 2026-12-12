package net.caffeinemc.mods.lithium.mixin.ai.task.launch;

import com.google.common.collect.ImmutableList;
import com.mojang.datafixers.util.Pair;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.caffeinemc.mods.lithium.common.util.collections.MaskedList;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.util.VisibleForDebug;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.behavior.Behavior;
import net.minecraft.world.entity.ai.behavior.BehaviorControl;
import net.minecraft.world.entity.ai.memory.MemoryMap;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.schedule.Activity;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.LocalCapture;

import java.util.*;

@Mixin(Brain.class)
public class BrainMixin<E extends LivingEntity> {

    @Shadow
    @Final
    private Map<Integer, Map<Activity, Set<BehaviorControl<? super E>>>> availableBehaviorsByPriority;

    @Shadow
    @Final
    private Set<Activity> activeActivities;

    @Unique
    private MaskedList<BehaviorControl<? super E>> possibleBehaviors;
    @Unique
    private MaskedList<BehaviorControl<? super E>> runningBehaviors;

    @Unique
    private void onBehaviorsAddedOrRemoved() {
        this.runningBehaviors = null;
        this.possibleBehaviors = null;
    }

    @Unique
    private void onSetActiveActivity() {
        if (this.possibleBehaviors == null) {
            return;
        }
        for (Map<Activity, Set<BehaviorControl<? super E>>> map : this.availableBehaviorsByPriority.values()) {
            for (Map.Entry<Activity, Set<BehaviorControl<? super E>>> entry : map.entrySet()) {
                Activity activity = entry.getKey();
                boolean isPossible = this.activeActivities.contains(activity);
                Set<BehaviorControl<? super E>> set = entry.getValue();
                for (BehaviorControl<? super E> task : set) {
                    this.possibleBehaviors.setVisible(task, isPossible);
                }
            }
        }
    }

    @Unique
    private void initPossibleBehaviors() {
        this.possibleBehaviors = new MaskedList<>();
        for (Map<Activity, Set<BehaviorControl<? super E>>> map : this.availableBehaviorsByPriority.values()) {
            for (Map.Entry<Activity, Set<BehaviorControl<? super E>>> entry : map.entrySet()) {
                Activity activity = entry.getKey();
                boolean isPossible = this.activeActivities.contains(activity);
                Set<BehaviorControl<? super E>> set = entry.getValue();
                for (BehaviorControl<? super E> task : set) {
                    this.possibleBehaviors.add(task);
                    this.possibleBehaviors.setVisible(task, isPossible);
                }
            }
        }
    }

    @Unique
    private MaskedList<BehaviorControl<? super E>> getPossibleBehaviors() {
        if (this.possibleBehaviors == null) {
            this.initPossibleBehaviors();
        }
        return this.possibleBehaviors;
    }

    private MaskedList<BehaviorControl<? super E>> getCurrentlyRunningTasks() {
        if (this.runningBehaviors == null) {
            this.initCurrentlyRunningTasks();
        }
        return this.runningBehaviors;
    }

    private void initCurrentlyRunningTasks() {
        MaskedList<BehaviorControl<? super E>> list = new MaskedList<>(new ObjectArrayList<>(), false);

        for (Map<Activity, Set<BehaviorControl<? super E>>> map : this.availableBehaviorsByPriority.values()) {
            for (Set<BehaviorControl<? super E>> set : map.values()) {
                for (BehaviorControl<? super E> task : set) {
                    list.addOrSet(task, task.getStatus() == Behavior.Status.RUNNING);
                }
            }
        }
        this.runningBehaviors = list;
    }

    /**
     * @author 2No2Name
     * @reason use optimized cached collection
     */
    @Overwrite
    private void startEachNonRunningBehavior(ServerLevel world, E entity) {
        long startTime = world.getGameTime();
        MaskedList<BehaviorControl<? super E>> possibleTasks = this.getPossibleBehaviors();
        //The iterator will automatically handle changes in active activities to act like vanilla. See onSetActiveActivity()
        for (BehaviorControl<? super E> task : possibleTasks) {
            if (task.getStatus() == Behavior.Status.STOPPED) {
                task.tryStart(world, entity, startTime);
            }
        }
    }

    /**
     * @author 2No2Name
     * @reason use optimized cached collection
     */
    @Overwrite
    @Deprecated
    @VisibleForDebug
    public List<BehaviorControl<? super E>> getRunningBehaviors() {
        return this.getCurrentlyRunningTasks();
    }


    @Inject(
            method = "<init>(Ljava/util/Collection;Ljava/util/Collection;Ljava/util/List;Lnet/minecraft/world/entity/ai/memory/MemoryMap;Lnet/minecraft/util/RandomSource;)V",
            at = @At("RETURN")
    )
    private void reinitializeBrainCollections(Collection memoryTypes, Collection sensorTypes, List activities, MemoryMap memories, RandomSource randomSource, CallbackInfo ci) {
        this.onBehaviorsAddedOrRemoved();
    }

    @Inject(
            method = "addActivity(Lnet/minecraft/world/entity/schedule/Activity;Lcom/google/common/collect/ImmutableList;Ljava/util/Set;Ljava/util/Set;)V",
            at = @At("RETURN")
    )
    private void reinitializeTasksSorted(Activity activity, ImmutableList<? extends Pair<Integer, ? extends BehaviorControl<?>>> indexedTasks, Set<Pair<MemoryModuleType<?>, MemoryStatus>> requiredMemories, Set<MemoryModuleType<?>> forgettingMemories, CallbackInfo ci) {
        this.onBehaviorsAddedOrRemoved();
    }

    @Inject(
            method = "removeAllBehaviors()V",
            at = @At("RETURN")
    )
    private void reinitializeTasksSorted(CallbackInfo ci) {
        this.onBehaviorsAddedOrRemoved();
    }

    @Inject(
            method = "setActiveActivity(Lnet/minecraft/world/entity/schedule/Activity;)V",
            at = @At(
                    value = "INVOKE",
                    target = "Ljava/util/Set;add(Ljava/lang/Object;)Z",
                    shift = At.Shift.AFTER
            )
    )
    private void onSetActiveActivity(Activity except, CallbackInfo ci) {
        this.onSetActiveActivity();
    }


    @Inject(
            method = "stopAll",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/ai/behavior/BehaviorControl;doStop(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/LivingEntity;J)V"
            ),
            locals = LocalCapture.CAPTURE_FAILHARD
    )
    private void removeStoppedTask(ServerLevel world, E entity, CallbackInfo ci, long l, Iterator<?> it, BehaviorControl<? super E> task) {
        if (this.runningBehaviors != null) {
            this.runningBehaviors.setVisible(task, false);
        }
    }

    @Inject(
            method = "tickEachRunningBehavior(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/LivingEntity;)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/ai/behavior/BehaviorControl;tickOrStop(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/LivingEntity;J)V",
                    shift = At.Shift.AFTER
            ),
            locals = LocalCapture.CAPTURE_FAILHARD
    )
    private void removeTaskIfStopped(ServerLevel world, E entity, CallbackInfo ci, long l, Iterator<?> it, BehaviorControl<? super E> task) {
        if (this.runningBehaviors != null && task.getStatus() != Behavior.Status.RUNNING) {
            this.runningBehaviors.setVisible(task, false);
        }
    }

    @ModifyVariable(
            method = "startEachNonRunningBehavior(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/LivingEntity;)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/ai/behavior/BehaviorControl;tryStart(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/LivingEntity;J)Z",
                    shift = At.Shift.AFTER
            )
    )
    private BehaviorControl<? super E> addStartedTasks(BehaviorControl<? super E> task) {
        if (this.runningBehaviors != null && task.getStatus() == Behavior.Status.RUNNING) {
            this.runningBehaviors.setVisible(task, true);
        }
        return task;
    }
}