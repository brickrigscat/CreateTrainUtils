package dev.dylan.trainutils;
import net.minecraft.core.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
public class TenbaEntity extends BlockEntity {
    public long rotationStart = -100;
    public boolean occupiedLastTick;
    public TenbaEntity(BlockPos p,BlockState s) { super(TrainUtils.TENBA_ENTITY.get(),p,s); }
    public void startRotation(long tick) { rotationStart=tick; setChanged(); }
    @Override protected void saveAdditional(CompoundTag tag,HolderLookup.Provider lookup) { super.saveAdditional(tag,lookup); tag.putLong("RotationStart",rotationStart);tag.putBoolean("Occupied",occupiedLastTick); }
    @Override protected void loadAdditional(CompoundTag tag,HolderLookup.Provider lookup) { super.loadAdditional(tag,lookup); rotationStart=tag.getLong("RotationStart");occupiedLastTick=tag.getBoolean("Occupied"); }
    @Override public CompoundTag getUpdateTag(HolderLookup.Provider lookup) { return saveWithoutMetadata(lookup); }
    @Override public ClientboundBlockEntityDataPacket getUpdatePacket() { return ClientboundBlockEntityDataPacket.create(this); }
    @Override public void onLoad() { super.onLoad(); if(level!=null&&!level.isClientSide&&(getBlockState().getValue(TenbaBlock.OPEN)||getBlockState().getValue(TenbaBlock.POWERED))) level.scheduleTick(worldPosition,getBlockState().getBlock(),1); }
}
