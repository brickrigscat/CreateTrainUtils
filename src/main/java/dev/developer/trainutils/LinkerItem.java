package dev.dylan.trainutils;
import net.minecraft.core.*;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.*;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.context.UseOnContext;
public class LinkerItem extends Item {
 public LinkerItem(Properties p){super(p);}
 @Override public InteractionResult useOn(UseOnContext c){var l=c.getLevel();var player=c.getPlayer();if(player==null)return InteractionResult.PASS;if(l.isClientSide)return InteractionResult.SUCCESS;var be=l.getBlockEntity(c.getClickedPos());var stack=c.getItemInHand();String message;
 if(be instanceof InfoEntity board&&!board.counter()){var data=stack.getOrDefault(DataComponents.CUSTOM_DATA,CustomData.EMPTY).copyTag();if(!data.contains("LinkPos")||!data.getString("LinkDimension").equals(l.dimension().location().toString()))message="Select a station or counter in this dimension first.";else message=board.link(player,BlockPos.of(data.getLong("LinkPos")))?"Linked! Select another source to add more. Shift-wrench the board to clear.":"Cannot link: owner/operator only, loaded source, maximum 64 shared links.";}
 else if(be instanceof com.simibubi.create.content.trains.station.StationBlockEntity||be instanceof InfoEntity info&&info.counter()){CustomData.update(DataComponents.CUSTOM_DATA,stack,t->{t.putLong("LinkPos",c.getClickedPos().asLong());t.putString("LinkDimension",l.dimension().location().toString());});message="Source selected. Now right-click your Departure Board.";}else message="Select a Create station or Passenger Counter, then your board.";
 player.displayClientMessage(net.minecraft.network.chat.Component.literal(message),true);return InteractionResult.SUCCESS;}
}
