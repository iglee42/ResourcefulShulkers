package fr.iglee42.resourcefulshulkers.blocks.entites;

import fr.iglee42.resourcefulshulkers.RSIds;
import fr.iglee42.resourcefulshulkers.blocks.entites.structure.endcity.EndCityBlockEntity;
import fr.iglee42.resourcefulshulkers.blocks.entites.structure.trainer.TrainerBlockEntity;
import fr.iglee42.resourcefulshulkers.item.ShellItem;
import fr.iglee42.resourcefulshulkers.registries.RSTags;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.items.IItemHandler;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.function.Supplier;

@Mod.EventBusSubscriber(modid = RSIds.MODID)
public final class RSCapabilitiesManager {

    private RSCapabilitiesManager() {}

    @SubscribeEvent
    public static void attachCapabilities(AttachCapabilitiesEvent<BlockEntity> event) {
        BlockEntity blockEntity = event.getObject();
        Supplier<IItemHandler> inventory;
        if (blockEntity instanceof GeneratingBoxBlockEntity box)
            inventory = () -> new AutomationInventory(box.getShell(), box.getOutputInventory(), false);
        else if (blockEntity instanceof EndCityBlockEntity city)
            inventory = () -> new AutomationInventory(city.getShells(), city.getOutputInventory(), false);
        else if (blockEntity instanceof TrainerBlockEntity trainer)
            inventory = () -> new AutomationInventory(null, trainer.getOutputInventory(), true);
        else if (blockEntity instanceof ShulkerPedestalBlockEntity pedestal)
            inventory = () -> pedestal.inventory;
        else
            return;

        ItemProvider provider = new ItemProvider(inventory);
        event.addCapability(RSIds.id("automation_inventory"), provider);
        event.addListener(provider::invalidate);
    }

    private static final class ItemProvider implements ICapabilityProvider {
        private final Supplier<IItemHandler> inventory;
        private LazyOptional<IItemHandler> capability = LazyOptional.empty();

        private ItemProvider(Supplier<IItemHandler> inventory) {
            this.inventory = inventory;
        }

        @Override
        public @NotNull <T> LazyOptional<T> getCapability(@NotNull Capability<T> capability, @Nullable Direction side) {
            if (capability != ForgeCapabilities.ITEM_HANDLER) return LazyOptional.empty();
            if (!this.capability.isPresent()) this.capability = LazyOptional.of(inventory::get);
            return this.capability.cast();
        }

        private void invalidate() {
            capability.invalidate();
        }
    }

    private record AutomationInventory(@Nullable IItemHandler input, IItemHandler output, boolean shellsOnly) implements IItemHandler {
        private int inputSlots() {
            return input == null ? 0 : input.getSlots();
        }

        private IItemHandler handler(int slot) {
            return input != null && slot < input.getSlots() ? input : output;
        }

        private int handlerSlot(int slot) {
            return slot < inputSlots() ? slot : slot - inputSlots();
        }

        @Override
        public int getSlots() {
            return inputSlots() + output.getSlots();
        }

        @Override
        public @NotNull ItemStack getStackInSlot(int slot) {
            ItemStack stack = handler(slot).getStackInSlot(handlerSlot(slot));
            return shellsOnly && !(stack.getItem() instanceof ShellItem) && !stack.is(RSTags.Items.SHULKER_SHELLS)
                    ? ItemStack.EMPTY : stack;
        }

        @Override
        public @NotNull ItemStack insertItem(int slot, @NotNull ItemStack stack, boolean simulate) {
            return input != null && slot < input.getSlots() ? input.insertItem(slot, stack, simulate) : stack;
        }

        @Override
        public @NotNull ItemStack extractItem(int slot, int amount, boolean simulate) {
            return slot < inputSlots() || (shellsOnly && getStackInSlot(slot).isEmpty())
                    ? ItemStack.EMPTY : output.extractItem(handlerSlot(slot), amount, simulate);
        }

        @Override
        public int getSlotLimit(int slot) {
            return handler(slot).getSlotLimit(handlerSlot(slot));
        }

        @Override
        public boolean isItemValid(int slot, @NotNull ItemStack stack) {
            return input != null && slot < input.getSlots() && input.isItemValid(slot, stack);
        }
    }
}
