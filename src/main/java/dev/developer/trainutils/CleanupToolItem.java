package dev.dylan.trainutils;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.*;
public class CleanupToolItem extends Item {
 private final boolean vacuum;
 public CleanupToolItem(Properties properties,boolean vacuum){super(properties);this.vacuum=vacuum;}
 @Override public void appendHoverText(ItemStack stack,TooltipContext context,List<Component> lines,TooltipFlag flag){lines.add(Component.literal("Hold in either hand · 5-block radius").withStyle(ChatFormatting.GRAY));lines.add(Component.literal(vacuum?"Permanently deletes dropped items!":"Clears short and tall grass without drops.").withStyle(vacuum?ChatFormatting.RED:ChatFormatting.GREEN));lines.add(Component.literal("Put away to stop. Hold W to Ponder.").withStyle(ChatFormatting.DARK_GRAY));}
}
