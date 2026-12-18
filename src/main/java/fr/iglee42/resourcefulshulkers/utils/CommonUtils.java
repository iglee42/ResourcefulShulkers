package fr.iglee42.resourcefulshulkers.utils;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.List;

public class CommonUtils {

    public static Entity getEntityOnBlock(ServerLevel level, BlockPos pos){
        List<Entity> entities = new ArrayList<>();

        for (Entity entity : level.getEntities().getAll()) {
            entities.add(entity);
        }

        return entities.stream().filter(e->e.blockPosition().equals(pos.above())).findAny().orElse(null);
    }

    public static boolean moveItemStackTo(AbstractContainerMenu menu, ItemStack sourceStack, int startIndex, int endIndex, boolean reverseDirection) {
        boolean moved = false;
        int slotIndex = startIndex;

        if (reverseDirection) {
            slotIndex = endIndex - 1;
        }

        if (sourceStack.isStackable()) {
            while (!sourceStack.isEmpty() && (reverseDirection ? slotIndex >= startIndex : slotIndex < endIndex)) {
                Slot slot = menu.slots.get(slotIndex);
                ItemStack targetStack = slot.getItem();

                if (!targetStack.isEmpty() && ItemStack.isSameItemSameTags(sourceStack, targetStack)) {
                    int combinedCount = targetStack.getCount() + sourceStack.getCount();
                    int maxStackSize = slot.getMaxStackSize(targetStack);

                    if (combinedCount <= maxStackSize) {
                        sourceStack.setCount(0);
                        targetStack.setCount(combinedCount);
                        slot.setChanged();
                        moved = true;
                    } else if (targetStack.getCount() < maxStackSize) {
                        int transferableCount = maxStackSize - targetStack.getCount();

                        sourceStack.shrink(transferableCount);
                        targetStack.setCount(maxStackSize);
                        slot.setChanged();
                        moved = true;
                    }
                }

                slotIndex += reverseDirection ? -1 : 1;
            }
        }

        if (!sourceStack.isEmpty()) {
            slotIndex = reverseDirection ? endIndex - 1 : startIndex;

            while (reverseDirection ? slotIndex >= startIndex : slotIndex < endIndex) {
                Slot slot = menu.slots.get(slotIndex);
                ItemStack targetStack = slot.getItem();

                if (targetStack.isEmpty() && slot.mayPlace(sourceStack)) {
                    int maxStackSize = slot.getMaxStackSize(sourceStack);

                    slot.setByPlayer(sourceStack.split(Math.min(sourceStack.getCount(), maxStackSize)));
                    slot.setChanged();

                    moved = true;
                    break;
                }

                slotIndex += reverseDirection ? -1 : 1;
            }
        }

        return moved;
    }
}
