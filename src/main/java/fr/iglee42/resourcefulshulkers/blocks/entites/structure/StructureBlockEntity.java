package fr.iglee42.resourcefulshulkers.blocks.entites.structure;

import fr.iglee42.resourcefulshulkers.registries.RSBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.BlockCapabilityCache;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.items.IItemHandler;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.lang.ref.WeakReference;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

public class StructureBlockEntity extends BlockEntity {

    @NotNull
    private WeakReference<StructuredBlockEntity> main = new WeakReference<>(null);
    private BlockPos mainPossiblePos;
    private final Map<Direction, BlockCapabilityCache<IItemHandler, Direction>> itemCapabilities = new HashMap<>();

    public StructureBlockEntity(BlockPos pos, BlockState state) {
        super(RSBlockEntities.STRUCTURE.get(), pos, state);
    }

    public Optional<StructuredBlockEntity> getMain() {
        if (mainPossiblePos != null && level != null) {
            if (!level.hasChunkAt(mainPossiblePos)) return Optional.empty();
            BlockEntity blockEntity = level.getBlockEntity(mainPossiblePos);
            if (blockEntity instanceof StructuredBlockEntity main){
                this.main = new WeakReference<>(main);
            } else {
                level.destroyBlock(getBlockPos(), false, null);
            }
        }
        return Optional.ofNullable(main.get());
    }

    public void setMain(@NotNull StructuredBlockEntity main) {
        if (this.mainPossiblePos != null || this.main.get() != null)
            throw new IllegalStateException("Main already set and can't be changed");
        this.main = new WeakReference<>(main);
        this.mainPossiblePos = main.getBlockPos().immutable();
        invalidateCapabilities();
        setChanged();
    }

    public @Nullable IItemHandler getItemCapability(@Nullable Direction side) {
        if (mainPossiblePos == null || level == null) return null;
        if (level instanceof ServerLevel serverLevel) {
            // Propagate main-block capability changes to caches attached to this structure part.
            return itemCapabilities.computeIfAbsent(side, direction ->
                    BlockCapabilityCache.create(Capabilities.ItemHandler.BLOCK, serverLevel, mainPossiblePos,
                            direction, () -> !isRemoved(), this::invalidateCapabilities)).getCapability();
        }
        return level.hasChunkAt(mainPossiblePos)
                ? level.getCapability(Capabilities.ItemHandler.BLOCK, mainPossiblePos, side) : null;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);

        if (mainPossiblePos != null) {
            tag.put("main_pos", NbtUtils.writeBlockPos(mainPossiblePos));
        } else {
            StructuredBlockEntity mainEntity = main.get();
            if (mainEntity != null) {
                tag.put("main_pos", NbtUtils.writeBlockPos(mainEntity.getBlockPos()));
            }
        }
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        BlockPos loadedPos = NbtUtils.readBlockPos(tag, "main_pos").orElse(null);
        if (!Objects.equals(mainPossiblePos, loadedPos)) {
            mainPossiblePos = loadedPos;
            main = new WeakReference<>(null);
            itemCapabilities.clear();
            invalidateCapabilities();
        }
        setChanged();
    }

    @Override
    public void setChanged() {
        super.setChanged();
        if (level == null || level.isClientSide) return;
        level.sendBlockUpdated(getBlockPos(), getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
    }

    @Override
    public @Nullable Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = super.getUpdateTag(registries);
        if (mainPossiblePos != null) {
            tag.put("main_pos", NbtUtils.writeBlockPos(mainPossiblePos));
        } else {
            StructuredBlockEntity mainEntity = main.get();
            if (mainEntity != null) {
                tag.put("main_pos", NbtUtils.writeBlockPos(mainEntity.getBlockPos()));
            }
        }
        return tag;
    }
}
