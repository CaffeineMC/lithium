package net.caffeinemc.mods.lithium.common.hopper;

import net.caffeinemc.mods.lithium.api.inventory.LithiumTransferConditionInventory;
import net.caffeinemc.mods.lithium.common.util.DirectionConstants;
import net.caffeinemc.mods.lithium.common.world.WorldHelper;
import net.caffeinemc.mods.lithium.common.world.blockentity.BlockEntityGetter;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.CompoundContainer;
import net.minecraft.world.Container;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import net.minecraft.world.level.chunk.LevelChunk;
import org.jetbrains.annotations.Nullable;

import java.util.Map;

public class HopperHelper {

    public static boolean tryMoveSingleItem(Container to, ItemStack stack, @Nullable Direction fromDirection) {
        ItemStack transferChecker;
        if (((LithiumTransferConditionInventory) to).lithium$itemInsertionTestRequiresStackSize1() && stack.getCount() > 1) {
            transferChecker = stack.copy();
            transferChecker.setCount(1);
        } else {
            transferChecker = stack;
        }

        WorldlyContainer toSided = to instanceof WorldlyContainer ? ((WorldlyContainer) to) : null;
        if (toSided != null && fromDirection != null) {
            int[] slots = toSided.getSlotsForFace(fromDirection);

            for(int slotIndex = 0; slotIndex < slots.length; ++slotIndex) {
                if (tryMoveSingleItem(to, toSided, stack, transferChecker, slots[slotIndex], fromDirection)) {
                    return true; //caller needs to take the item from the original inventory and call to.markDirty()
                }
            }
        } else {
            int j = to.getContainerSize();
            for(int slot = 0; slot < j; ++slot) {
                if (tryMoveSingleItem(to, toSided, stack, transferChecker, slot, fromDirection)) {
                    return true; //caller needs to take the item from the original inventory and call to.markDirty()
                }
            }
        }
        return false;
    }

    public static boolean tryMoveSingleItem(Container to, @Nullable WorldlyContainer toSided, ItemStack transferStack, ItemStack transferChecker, int targetSlot, @Nullable Direction fromDirection) {
        ItemStack toStack = to.getItem(targetSlot);
        if (to.canPlaceItem(targetSlot, transferChecker) && (toSided == null || toSided.canPlaceItemThroughFace(targetSlot, transferChecker, fromDirection))) {
            int toCount;
            if (toStack.isEmpty()) {
                ItemStack singleItem = transferStack.split(1);
                to.setItem(targetSlot, singleItem);
                return true; //caller needs to call to.markDirty()
            } else if (toStack.getMaxStackSize() > (toCount = toStack.getCount()) && to.getMaxStackSize() > toCount && ItemStack.isSameItemSameComponents(toStack, transferStack)) {
                transferStack.shrink(1);
                toStack.grow(1);
                return true; //caller needs to call to.markDirty()
            }
        }
        return false;
    }

    public static ComparatorUpdatePattern determineComparatorUpdatePattern(Container from, LithiumStackList fromStackList, @Nullable CompoundContainer parentInventory, @Nullable LithiumDoubleStackList parentStackList, int slotOffset) {
        if (((parentInventory == null) != (parentStackList == null)) || ((slotOffset != 0) && (parentInventory == null))) {
            throw new IllegalArgumentException();
        }
        if ((from instanceof HopperBlockEntity) || !(from instanceof BaseContainerBlockEntity)) {
            return ComparatorUpdatePattern.NO_UPDATE;
        }

        Container measuredContainer = parentInventory != null ? parentInventory : from;
        int containerSize = measuredContainer.getContainerSize();

        LithiumStackList measuredStackList = parentInventory != null ? parentStackList : fromStackList;

        float weightSum = 0.0F;

        WorldlyContainer sidedInventory = measuredContainer instanceof WorldlyContainer s ? s : null;
        int[] availableSlots = measuredContainer instanceof WorldlyContainer ? ((WorldlyContainer) measuredContainer).getSlotsForFace(Direction.DOWN) : null;

        //Add other half of double inventory here.
        if (parentInventory != null) {
            //There should be no sided double inventories, but this code supports it anyway.
            int inventoryEnd = slotOffset;
            int limit = availableSlots != null ? availableSlots.length : inventoryEnd;
            for (int i = 0; i < limit; i++) {
                int fromSlot = availableSlots != null ? availableSlots[i] : i;
                if (fromSlot >= inventoryEnd) {
                    continue;
                }
                ItemStack itemStack = parentInventory.getItem(fromSlot);
                if (!itemStack.isEmpty()) {
                    weightSum += itemStack.getCount() / (float) parentInventory.getMaxStackSize(itemStack);
                }
            }
        }


        float minReducedWeightSum = Float.MAX_VALUE;
        float firstSlotReducedWeightSum = weightSum;
        boolean hasSeenExtractableStack = false;

        {
            int inventoryStart = slotOffset;
            int inventoryEnd = slotOffset + from.getContainerSize();
            int start = availableSlots != null ? 0 : inventoryStart;
            int limit = availableSlots != null ? availableSlots.length : inventoryEnd;
            for (int i = start; i < limit; i++) {
                int fromSlot = availableSlots != null ? availableSlots[i] : i;
                if (fromSlot < inventoryStart || fromSlot >= inventoryEnd) {
                    continue;
                }
                ItemStack itemStack = measuredContainer.getItem(fromSlot);
                if (!itemStack.isEmpty()) {
                    int stackLimit = measuredContainer.getMaxStackSize(itemStack);
                    float stackWeight = itemStack.getCount() / (float) stackLimit;
                    if (canTakeItem(itemStack, measuredContainer, fromSlot, sidedInventory)) {
                        float reducedStackWeight = (itemStack.getCount() - 1) / (float) stackLimit;
                        float slotReducedWeightSum = weightSum + reducedStackWeight;
                        minReducedWeightSum = Math.min(minReducedWeightSum + stackWeight, slotReducedWeightSum);
                        firstSlotReducedWeightSum += hasSeenExtractableStack ? stackWeight : reducedStackWeight;
                        hasSeenExtractableStack = true;

                    } else {
                        firstSlotReducedWeightSum += stackWeight;
                        minReducedWeightSum += stackWeight;
                    }
                    weightSum = weightSum + stackWeight;
                }
            }
        }

        if (!hasSeenExtractableStack) {
            // All stacks empty
            return ComparatorUpdatePattern.NO_UPDATE;
        }

        //Add other half of double inventory here.
        if (parentInventory != null) {
            //There should be no sided double inventories, but this code supports it anyway.
            int inventoryStart = slotOffset + from.getContainerSize();
            int start = availableSlots != null ? 0 : inventoryStart;
            int limit = availableSlots != null ? availableSlots.length : parentInventory.getContainerSize();
            for (int i = start; i < limit; i++) {
                int fromSlot = availableSlots != null ? availableSlots[i] : i;
                if (fromSlot < inventoryStart) {
                    continue;
                }
                ItemStack itemStack = parentInventory.getItem(fromSlot);
                if (!itemStack.isEmpty()) {
                    float stackWeight = itemStack.getCount() / (float) parentInventory.getMaxStackSize(itemStack);
                    weightSum += stackWeight;
                    minReducedWeightSum += stackWeight;
                    firstSlotReducedWeightSum += stackWeight;
                }
            }
        }

        int signalStrength = Mth.lerpDiscrete(weightSum / containerSize, 0, 15);
        int reducedSignalStrength = Mth.lerpDiscrete(minReducedWeightSum / containerSize, 0, 15);
        int firstSlotReducedSignalStrength = Mth.lerpDiscrete(firstSlotReducedWeightSum / containerSize, 0, 15);

        if (reducedSignalStrength == signalStrength) {
            // No changes in signal strength when removing any item
            return ComparatorUpdatePattern.UPDATE;
        } else if (firstSlotReducedSignalStrength == reducedSignalStrength) {
            // Reduction in first nonempty slot
            return ComparatorUpdatePattern.DECREMENT_UPDATE_INCREMENT_UPDATE;
        } else {
            // Reduction in not the first nonempty slot but in another slot
            return ComparatorUpdatePattern.UPDATE_DECREMENT_UPDATE_INCREMENT_UPDATE;
        }
    }

    private static boolean canTakeItem(ItemStack itemStack, Container measuredContainer, int fromSlot, WorldlyContainer sidedInventory) {
        return !itemStack.isEmpty() &&
//                measuredContainer.canTakeItem(hopper, fromSlot, itemStack) && //All Containers implementing LithiumInventory will always return true on this call.
                (sidedInventory == null || sidedInventory.canTakeItemThroughFace(fromSlot, itemStack, Direction.DOWN));
    }

    public static Container replaceDoubleInventory(Container blockInventory) {
        if (blockInventory instanceof CompoundContainer doubleInventory) {
            doubleInventory = LithiumDoubleInventory.getLithiumInventory(doubleInventory);
            if (doubleInventory != null) {
                return doubleInventory;
            }
        }
        return blockInventory;
    }

    public static void updateHopperOnUpdateSuppression(Level level, BlockPos pos, int flags, LevelChunk worldChunk, boolean stateChange) {
        if ((flags & Block.UPDATE_NEIGHBORS) == 0 && stateChange) {
            //No block updates were sent. We need to update nearby hoppers to avoid outdated inventory caches being used

            //Small performance improvement when getting block entities within the same chunk.
            Map<BlockPos, BlockEntity> blockEntities = WorldHelper.areNeighborsWithinSameChunk(pos) ? worldChunk.getBlockEntities() : null;
            if (blockEntities == null || !blockEntities.isEmpty()) {
                for (Direction direction : DirectionConstants.ALL) {
                    BlockPos offsetPos = pos.relative(direction);
                    //Directly get the block entity instead of getting the block state first. Maybe that is faster, maybe not.
                    BlockEntity hopper = blockEntities != null ? blockEntities.get(offsetPos) : ((BlockEntityGetter) level).lithium$getLoadedExistingBlockEntity(offsetPos);
                    if (hopper instanceof UpdateReceiver updateReceiver) {
                        updateReceiver.lithium$invalidateCacheOnNeighborUpdate(direction == Direction.DOWN);
                    }
                }
            }
        }
    }
}
