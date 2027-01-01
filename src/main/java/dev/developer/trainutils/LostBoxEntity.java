package dev.dylan.trainutils;
import net.minecraft.core.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
public class LostBoxEntity extends RandomizableContainerBlockEntity {
 private NonNullList<ItemStack> items=NonNullList.withSize(27,ItemStack.EMPTY);
 public LostBoxEntity(BlockPos p,BlockState s){this(NextContent.LOST_ENTITY.get(),p,s);}
 protected LostBoxEntity(net.minecraft.world.level.block.entity.BlockEntityType<?> type,BlockPos p,BlockState s){super(type,p,s);}
 @Override public int getContainerSize(){return 27;}
 @Override protected NonNullList<ItemStack> getItems(){return items;}
 @Override protected void setItems(NonNullList<ItemStack> i){items=i;}
 @Override protected Component getDefaultName(){return Component.literal("Lost & Found");}
 @Override protected AbstractContainerMenu createMenu(int id,Inventory inv){return ChestMenu.threeRows(id,inv,this);}
 @Override protected void saveAdditional(CompoundTag t,HolderLookup.Provider r){super.saveAdditional(t,r);if(!trySaveLootTable(t))ContainerHelper.saveAllItems(t,items,r);}
 @Override protected void loadAdditional(CompoundTag t,HolderLookup.Provider r){super.loadAdditional(t,r);items=NonNullList.withSize(27,ItemStack.EMPTY);if(!tryLoadLootTable(t))ContainerHelper.loadAllItems(t,items,r);}
}
