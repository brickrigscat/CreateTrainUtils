package dev.dylan.trainutils.client;
import dev.dylan.trainutils.TrainUtils;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.ItemStack;
public class Art162Preview extends Screen {
 private static final String[] ITEMS={"wild_grass","wild_fern","clover_patch","lavender_patch","maple_sapling","ginkgo_sapling","willow_sapling","terra_emblem","white_station_window","blue_station_window","white_hollow_bricks","red_hollow_bricks","maple_log","ginkgo_log","willow_log"};
 public Art162Preview(){super(Component.literal("Train Utils • Original artwork"));}
 public void render(GuiGraphics g,int mx,int my,float dt){g.fill(0,0,width,height,0xff19232a);g.drawCenteredString(font,title,width/2,9,0xffedd49e);for(int i=0;i<ITEMS.length;i++){int x=width/2-180+(i%5)*76,y=28+(i/5)*48;g.pose().pushPose();g.pose().translate(x+20,y,0);g.pose().scale(2,2,1);g.renderItem(new ItemStack(BuiltInRegistries.ITEM.get(TrainUtils.id(ITEMS[i]))),0,0);g.pose().popPose();String name=ITEMS[i].replace('_',' ');g.pose().pushPose();g.pose().translate(x+36,y+34,0);g.pose().scale(.7f,.7f,1);g.drawCenteredString(font,name,0,0,0xffd8e1dc);g.pose().popPose();}int yy=height-65;for(String tab:new String[]{"main","extra","terra"}){CreativeBanners.draw(g,BuiltInRegistries.CREATIVE_MODE_TAB.get(TrainUtils.id(tab)),width/2-81,yy);yy+=20;}}
}
