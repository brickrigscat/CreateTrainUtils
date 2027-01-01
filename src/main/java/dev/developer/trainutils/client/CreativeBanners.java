package dev.dylan.trainutils.client;

import com.mojang.math.Axis;
import com.simibubi.create.AllBlocks;
import dev.dylan.trainutils.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.Blocks;

/** Textured miniature display cases using real game art, not rectangle-drawn vehicles. */
public final class CreativeBanners {
 public static boolean matches(CreativeModeTab tab){var id=BuiltInRegistries.CREATIVE_MODE_TAB.getKey(tab);return id!=null&&id.getNamespace().equals("trainutils")&&java.util.Set.of("main","extra","terra").contains(id.getPath());}
 private static void texture(GuiGraphics g,String name,int x,int y,int w,int h){g.blit(TrainUtils.id("textures/block/"+name+".png"),x,y,w,h,0,0,16,16,16,16);}
 private static void item(GuiGraphics g,ItemStack stack,float x,float y,float scale,float angle){g.pose().pushPose();g.pose().translate(x,y,0);g.pose().mulPose(Axis.ZP.rotationDegrees(angle));g.pose().scale(scale,scale,1);g.renderItem(stack,-8,-8);g.pose().popPose();}
 public static void draw(GuiGraphics g,CreativeModeTab tab,int x,int y){
  String kind=BuiltInRegistries.CREATIVE_MODE_TAB.getKey(tab).getPath();boolean terra=kind.equals("terra"),extra=kind.equals("extra");double time=net.minecraft.Util.getMillis()/1000d;
  // Textured brass rim, inset iron/wood backing, beveled seams and restrained lighting.
  texture(g,"brass",x,y,162,18);texture(g,terra?"wood":"iron",x+1,y+1,160,16);
  g.fillGradient(x+1,y+1,x+161,y+17,terra?0x88334d29:extra?0x88473429:0x88243649,0xdd101b20);
  g.hLine(x+2,x+159,y+1,0xffe1c485);g.hLine(x+2,x+159,y+16,0xff42372a);
  // A small illustrated/modelled scene at either end leaves the title easy to read.
  if(terra){
   item(g,TrainUtils.TERRA_ICON.get().getDefaultInstance(),x+14,y+9,1f,0);
   
   item(g,TerraExpansion.BLOCKS.get("ginkgo_sapling").get().asItem().getDefaultInstance(),x+148,y+10,.75f,0);
   item(g,AddedContent.LAVENDER_PATCH_ITEM.get().getDefaultInstance(),x+139,y+9,.65f,(float)Math.sin(time*1.2)*4);
  }else if(extra){
   item(g,MachineContent.CRACKER_ITEM.get().getDefaultInstance(),x+13,y+9,.9f,0);
   item(g,NextContent.JUICE.get().getDefaultInstance(),x+28,y+10,.65f,0);
   item(g,AllBlocks.COGWHEEL.asStack(),x+149,y+9,.88f,(float)(time*26%360));
  }else{
   // Dylan's approved locomotive illustration replaces the old square train drawing.
   item(g,TrainUtils.ICON.get().getDefaultInstance(),x+13,y+9,1f,0);
   item(g,TrainUtils.LIGHT_ITEM.get().getDefaultInstance(),x+29,y+10,.65f,0);
   item(g,AllBlocks.COGWHEEL.asStack(),x+149,y+9,.9f,(float)(time*22%360));
  }
  g.fillGradient(x+39,y+3,x+130,y+15,0xdd152025,0xdd0c1319);
  String title=terra?"TERRA":extra?"EXTRA":"TRAIN UTILS";var font=Minecraft.getInstance().font;
  g.drawString(font,title,x+84-font.width(title)/2,y+5,terra?0xffd1edb1:0xffffe2a8,true);
 }
}
