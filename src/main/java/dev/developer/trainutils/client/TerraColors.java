package dev.dylan.trainutils.client;
import dev.dylan.trainutils.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
public final class TerraColors {
 private static int tint(Block b){String id=BuiltInRegistries.BLOCK.getKey(b).getPath();
  for(String suffix:new String[]{"_station_window","_hollow_bricks"})if(id.endsWith(suffix)){String name=id.substring(0,id.length()-suffix.length());for(DyeColor c:DyeColor.values())if(c.getName().equals(name))return c.getTextureDiffuseColor();}
  if(id.startsWith("maple"))return 0xdf7546;if(id.startsWith("ginkgo"))return 0xe4c74f;if(id.startsWith("willow"))return 0x74ab65;return 0xffffff;
 }
 private static Block[] blocks(){return BuiltInRegistries.BLOCK.stream().filter(b->{var key=BuiltInRegistries.BLOCK.getKey(b);String n=key.getPath();return key.getNamespace().equals("trainutils")&&(n.endsWith("_leaves")||n.endsWith("_station_window")||n.endsWith("_hollow_bricks"));}).toArray(Block[]::new);}
 public static void blocks(RegisterColorHandlersEvent.Block e){e.register((s,l,p,i)->tint(s.getBlock()),blocks());}
 public static void items(RegisterColorHandlersEvent.Item e){e.register((s,i)->0xff000000|tint(((net.minecraft.world.item.BlockItem)s.getItem()).getBlock()),blocks());}
}
