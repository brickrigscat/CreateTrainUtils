package dev.dylan.trainutils.mixin;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.world.item.CreativeModeTab;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;
import org.spongepowered.asm.mixin.gen.Accessor;
@Mixin(CreativeModeInventoryScreen.class)
public interface CreativeScreenAccess {@Invoker("selectTab") void trainutils$select(CreativeModeTab tab); @Accessor("scrollOffs") void trainutils$scroll(float value); @Invoker("refreshCurrentTabContents") void trainutils$refresh(java.util.Collection<net.minecraft.world.item.ItemStack> items);}
