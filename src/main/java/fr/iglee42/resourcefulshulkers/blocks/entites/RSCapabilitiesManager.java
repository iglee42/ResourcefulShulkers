package fr.iglee42.resourcefulshulkers.blocks.entites;

import fr.iglee42.resourcefulshulkers.RSIds;
import fr.iglee42.resourcefulshulkers.registries.RSBlockEntities;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.items.IItemHandler;
import org.jetbrains.annotations.Nullable;

@EventBusSubscriber(modid = RSIds.MODID)
public final class RSCapabilitiesManager {

    @SubscribeEvent
    public static void registerCapabilities(RegisterCapabilitiesEvent event){
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, RSBlockEntities.GENERATING_BOX.get(),
                (box, side) -> new AutomationInventory(box.getShell(), box.getOutputInventory()));
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, RSBlockEntities.END_CITY.get(),
                (city, side) -> new AutomationInventory(city.getShells(), city.getOutputInventory()));
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, RSBlockEntities.TRAINER.get(),
                (trainer, side) -> new AutomationInventory(null, trainer.getOutputInventory()));
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, RSBlockEntities.STRUCTURE.get(),
                (structure, side) -> structure.getItemCapability(side));
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, RSBlockEntities.SHULKER_PEDESTAL.get(),
                (pedestal, side) -> pedestal.inventory);
    }

    private record AutomationInventory(@Nullable IItemHandler input, IItemHandler output) implements IItemHandler {

        private int inputSlots() {
            return input == null ? 0 : input.getSlots();
        }

        private IItemHandler handler(int slot) {
            return slot < inputSlots() ? input : output;
        }

        private int handlerSlot(int slot) {
            return slot < inputSlots() ? slot : slot - inputSlots();
        }

        @Override
        public int getSlots() {
            return inputSlots() + output.getSlots();
        }

        @Override
        public ItemStack getStackInSlot(int slot) {
            return handler(slot).getStackInSlot(handlerSlot(slot));
        }

        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            return slot < inputSlots() ? input.insertItem(slot, stack, simulate) : stack;
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            return slot < inputSlots() ? ItemStack.EMPTY : output.extractItem(handlerSlot(slot), amount, simulate);
        }

        @Override
        public int getSlotLimit(int slot) {
            return handler(slot).getSlotLimit(handlerSlot(slot));
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return slot < inputSlots() && input.isItemValid(slot, stack);
        }
    }

}
