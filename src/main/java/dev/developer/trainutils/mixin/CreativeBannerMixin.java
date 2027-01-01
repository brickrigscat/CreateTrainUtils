package dev.dylan.trainutils.mixin;
import dev.dylan.trainutils.client.CreativeBanners;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.world.item.*;
import net.minecraft.world.inventory.*;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(CreativeModeInventoryScreen.class)
public abstract class CreativeBannerMixin {
 @Shadow private static CreativeModeTab selectedTab;
 @Shadow private float scrollOffs;
 @Unique private CreativeModeInventoryScreen trainutils$screen(){return (CreativeModeInventoryScreen)(Object)this;}
 @Unique private void trainutils$pad(){if(CreativeBanners.matches(selectedTab))for(int i=0;i<9;i++)trainutils$screen().getMenu().items.add(0,ItemStack.EMPTY);}
 @Unique private boolean trainutils$visible(){int rows=Math.max(0,(trainutils$screen().getMenu().items.size()+8)/9-5);return CreativeBanners.matches(selectedTab)&&Math.round(scrollOffs*rows)==0;}
 @Inject(method="selectTab",at=@At(value="INVOKE",target="Lnet/minecraft/client/gui/screens/inventory/CreativeModeInventoryScreen$ItemPickerMenu;scrollTo(F)V"))
 private void trainutils$select(CreativeModeTab tab,CallbackInfo ci){trainutils$pad();}
 @Inject(method="refreshCurrentTabContents",at=@At(value="INVOKE",target="Lnet/minecraft/client/gui/screens/inventory/CreativeModeInventoryScreen$ItemPickerMenu;getScrollForRowIndex(I)F"))
 private void trainutils$refresh(java.util.Collection<ItemStack> items,CallbackInfo ci){trainutils$pad();}
 @Inject(method="renderLabels",at=@At("TAIL"))
 private void trainutils$banner(GuiGraphics g,int x,int y,CallbackInfo ci){if(trainutils$visible())CreativeBanners.draw(g,selectedTab,8,17);}
 @Inject(method="slotClicked",at=@At("HEAD"),cancellable=true)
 private void trainutils$protect(Slot slot,int id,int button,ClickType type,CallbackInfo ci){if(trainutils$visible()&&id>=0&&id<9)ci.cancel();}
}
