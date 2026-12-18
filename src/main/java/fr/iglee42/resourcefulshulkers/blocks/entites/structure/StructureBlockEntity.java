package fr.iglee42.resourcefulshulkers.blocks.entites.structure;

import fr.iglee42.resourcefulshulkers.registries.RSBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.common.util.NonNullConsumer;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.lang.ref.WeakReference;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

public class StructureBlockEntity extends BlockEntity {

    @NotNull
    private WeakReference<StructuredBlockEntity> main = new WeakReference<>(null);
    private BlockPos mainPossiblePos;
    private final Map<CapabilityKey, LazyOptional<?>> proxyCapabilities = new HashMap<>();
    private boolean proxyCapsValid = true;

    private record CapabilityKey(Capability<?> capability, @Nullable Direction side) {}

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
                return Optional.empty();
            }
        }
        return Optional.ofNullable(main.get());
    }

    public void setMain(@NotNull StructuredBlockEntity main) {
        if (this.mainPossiblePos != null || this.main.get() != null)
            throw new IllegalStateException("Main already set and can't be changed");
        this.main = new WeakReference<>(main);
        this.mainPossiblePos = main.getBlockPos().immutable();
        setChanged();
        if (level != null && !level.isClientSide)
            level.updateNeighborsAt(worldPosition, getBlockState().getBlock());
    }

    @Override
    public @NotNull <T> LazyOptional<T> getCapability(@NotNull Capability<T> capability, @Nullable Direction side) {
        LazyOptional<T> own = super.getCapability(capability, side);
        if (own.isPresent() || !proxyCapsValid) return own;
        if (level == null || mainPossiblePos == null || !level.hasChunkAt(mainPossiblePos)) return LazyOptional.empty();

        CapabilityKey key = new CapabilityKey(capability, side);
        LazyOptional<?> cached = proxyCapabilities.get(key);
        if (cached != null) return cached.cast();
        if (!(level.getBlockEntity(mainPossiblePos) instanceof StructuredBlockEntity mainEntity)) return LazyOptional.empty();

        LazyOptional<T> parent = mainEntity.getCapability(capability, side);
        if (!parent.isPresent()) return LazyOptional.empty();
        LazyOptional<T> proxy = LazyOptional.of(() -> parent.orElseThrow(
                () -> new IllegalStateException("Main block capability is no longer available")));
        NonNullConsumer<LazyOptional<T>> parentListener = ignored -> proxy.invalidate();
        parent.addListener(parentListener);
        proxy.addListener(ignored -> {
            proxyCapabilities.remove(key, proxy);
            // Do not modify the parent's listeners while it is invalidating them.
            if (parent.isPresent()) parent.removeListener(parentListener);
        });
        proxyCapabilities.put(key, proxy);
        return proxy;
    }

    private void invalidateProxyCapabilities() {
        List.copyOf(proxyCapabilities.values()).forEach(LazyOptional::invalidate);
    }

    @Override
    public void invalidateCaps() {
        proxyCapsValid = false;
        invalidateProxyCapabilities();
        super.invalidateCaps();
    }

    @Override
    public void reviveCaps() {
        super.reviveCaps();
        proxyCapsValid = true;
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);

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
    public void load(CompoundTag tag) {
        super.load(tag);
        BlockPos loadedPos = tag.contains("main_pos") ? NbtUtils.readBlockPos(tag.getCompound("main_pos")) : null;
        if (!Objects.equals(mainPossiblePos, loadedPos)) {
            invalidateProxyCapabilities();
            mainPossiblePos = loadedPos;
            main = new WeakReference<>(null);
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
    public CompoundTag getUpdateTag() {
        CompoundTag tag = super.getUpdateTag();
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
