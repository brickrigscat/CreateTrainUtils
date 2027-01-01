package dev.dylan.trainutils;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;
public class MegaphoneItem extends Item {
 public MegaphoneItem(Properties p){super(p);}
 public static int radius(ItemStack stack){int value=stack.getOrDefault(DataComponents.CUSTOM_DATA,CustomData.EMPTY).copyTag().getInt("Radius");return value==0?32:Math.clamp(value,1,128);}
 @Override public InteractionResultHolder<ItemStack> use(Level l,Player p,InteractionHand h){var stack=p.getItemInHand(h);if(!l.isClientSide){int r=radius(stack);r=r==16?32:r==32?64:r==64?128:16;final int range=r;CustomData.update(DataComponents.CUSTOM_DATA,stack,t->t.putInt("Radius",range));p.displayClientMessage(Component.literal("Megaphone: "+r+" blocks. Voice volume uses each listener's narrator settings."),false);}return InteractionResultHolder.sidedSuccess(stack,l.isClientSide);}
 @Override public void appendHoverText(ItemStack s,TooltipContext c,java.util.List<Component> lines,TooltipFlag f){lines.add(Component.literal("Hold in main hand: chat is narrated within "+radius(s)+" blocks."));lines.add(Component.literal("Right-click cycles 16 / 32 / 64 / 128 blocks."));lines.add(Component.literal("Voice volume: listener's system narrator settings."));}
}
