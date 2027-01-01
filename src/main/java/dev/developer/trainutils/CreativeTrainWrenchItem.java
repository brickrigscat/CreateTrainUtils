package dev.dylan.trainutils;
import net.minecraft.world.item.*;
import net.minecraft.network.chat.Component;
public class CreativeTrainWrenchItem extends Item {
 public CreativeTrainWrenchItem(Properties p){super(p);}
 @Override public void appendHoverText(ItemStack s,TooltipContext c,java.util.List<Component> lines,TooltipFlag f){lines.add(Component.literal("Creative only: relocate trains • Held chat narrates server-wide"));lines.add(Component.literal("Use on a cat for a secret dance."));}
}
