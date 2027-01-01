package dev.dylan.trainutils;
import java.util.*;
import net.minecraft.core.*;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.*;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.Level;
public class TrolleyItem extends Item {
 public TrolleyItem(Properties p){super(p);}
 public static boolean allowed(ItemStack s){return !s.is(NextContent.TROLLEY.get())&&s.getItem().canFitInsideContainerItems()&&!s.has(DataComponents.CONTAINER);}
 public static NonNullList<ItemStack> contents(ItemStack stack){var list=NonNullList.withSize(54,ItemStack.EMPTY);stack.getOrDefault(DataComponents.CONTAINER,ItemContainerContents.EMPTY).copyInto(list);return list;}
 public static int insert(ItemStack trolley,ItemStack source){if(source.isEmpty()||!allowed(source))return 0;var list=contents(trolley);int before=source.getCount();for(var s:list)if(ItemStack.isSameItemSameComponents(s,source)&&s.getCount()<s.getMaxStackSize()){int n=Math.min(source.getCount(),s.getMaxStackSize()-s.getCount());s.grow(n);source.shrink(n);if(source.isEmpty())break;}for(int i=0;i<54&&!source.isEmpty();i++)if(list.get(i).isEmpty())list.set(i,source.split(Math.min(source.getCount(),source.getMaxStackSize())));trolley.set(DataComponents.CONTAINER,ItemContainerContents.fromItems(list));return before-source.getCount();}
 public static void open(Player player,ItemStack stack){if(player.level().isClientSide)return;boolean carried=player.containerMenu.getCarried()==stack;if(carried)return;boolean owned=false;for(int i=0;i<player.getInventory().getContainerSize();i++)if(player.getInventory().getItem(i)==stack)owned=true;if(!owned)return;
 var bag=new SimpleContainer(54){@Override public boolean stillValid(Player p){for(int i=0;i<p.getInventory().getContainerSize();i++)if(p.getInventory().getItem(i)==stack)return true;return false;}@Override public void setChanged(){super.setChanged();var list=NonNullList.withSize(54,ItemStack.EMPTY);for(int i=0;i<54;i++)list.set(i,getItem(i).copy());stack.set(DataComponents.CONTAINER,ItemContainerContents.fromItems(list));player.getInventory().setChanged();}};
 var initial=contents(stack);for(int i=0;i<54;i++)bag.setItem(i,initial.get(i));
 player.openMenu(new SimpleMenuProvider((id,inv,p)->new TrolleyMenu(id,inv,bag,stack),Component.literal("Luggage Trolley")));
 }
 @Override public InteractionResultHolder<ItemStack> use(Level l,Player p,InteractionHand h){open(p,p.getItemInHand(h));return InteractionResultHolder.sidedSuccess(p.getItemInHand(h),l.isClientSide);}
 @Override public boolean overrideOtherStackedOnMe(ItemStack stack,ItemStack other,Slot slot,ClickAction action,Player p,SlotAccess access){if(!slot.allowModification(p))return false;if(!other.isEmpty()){if(PaperItem.applyLabel(other,stack,p)){slot.setChanged();access.set(other);return true;}insert(stack,other);slot.setChanged();access.set(other);return true;}if(action==ClickAction.SECONDARY){open(p,stack);return true;}return false;}
 @Override public boolean overrideStackedOnOther(ItemStack stack,Slot slot,ClickAction action,Player p){if(action==ClickAction.SECONDARY&&slot.hasItem()&&slot.allowModification(p)){var target=slot.getItem();insert(stack,target);slot.setChanged();return true;}return false;}
 @Override public boolean canFitInsideContainerItems(){return false;}
 @Override public void appendHoverText(ItemStack s,TooltipContext c,List<Component> lines,TooltipFlag f){long used=contents(s).stream().filter(i->!i.isEmpty()).count();lines.add(Component.literal(used+" / 54 slots · Contents travel with this trolley"));lines.add(Component.literal("Drop items onto its icon to store. Right-click to open."));}
 public static class TrolleyMenu extends ChestMenu {
  private final ItemStack bound;
  public TrolleyMenu(int id,Inventory inv,Container bag,ItemStack bound){super(MenuType.GENERIC_9x6,id,inv,bag,6);this.bound=bound;for(int i=0;i<54;i++){var old=slots.get(i);var replacement=new Slot(bag,i,old.x,old.y){@Override public boolean mayPlace(ItemStack s){return allowed(s);}};replacement.index=i;slots.set(i,replacement);}}
  @Override public void clicked(int id,int button,ClickType type,Player p){if(id>=0&&id<slots.size()&&slots.get(id).getItem()==bound)return;if(type==ClickType.SWAP&&(button==40?p.getOffhandItem():p.getInventory().getItem(button))==bound)return;super.clicked(id,button,type,p);}
  @Override public ItemStack quickMoveStack(Player p,int id){if(slots.get(id).getItem()==bound||id>=54&&!allowed(slots.get(id).getItem()))return ItemStack.EMPTY;return super.quickMoveStack(p,id);}
 }
}
