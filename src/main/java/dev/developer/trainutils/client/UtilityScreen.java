package dev.dylan.trainutils.client;
import dev.dylan.trainutils.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.*;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.network.PacketDistributor;
public class UtilityScreen extends Screen {
 public final UtilityNetwork.Open data;public EditBox product,currency,price,quantity,banned;
 public UtilityScreen(UtilityNetwork.Open p){super(Component.literal(p.security()?"Security Detector":"Vending Machine"));data=p;}
 private EditBox field(String value,int x,int y,int w,int max){var f=new EditBox(font,x,y,w,18,Component.literal(value));f.setMaxLength(max);f.setValue(value);f.setEditable(data.edit());addRenderableWidget(f);return f;}
 private void button(String text,int x,int y,int w,boolean enabled,Runnable action){var b=Button.builder(Component.literal(text),v->action.run()).bounds(x,y,w,18).build();b.active=enabled;addRenderableWidget(b);}
 @Override protected void init(){int x=width/2-155,y=height/2-112;if(data.security()){banned=field(data.banned(),x+10,y+50,290,1024);button("Save banned list",x+80,y+140,150,data.edit(),()->PacketDistributor.sendToServer(new UtilityNetwork.Configure(data.pos(),"","",0,1,banned.getValue())));}else{product=field(data.product(),x+10,y+40,290,128);currency=field(data.currency(),x+10,y+78,290,128);price=field(""+data.price(),x+10,y+116,65,2);quantity=field(""+data.quantity(),x+100,y+116,65,2);button("Save",x+210,y+116,90,data.edit(),this::save);button("Buy",x+10,y+153,65,true,()->action(0));button("Deposit held",x+80,y+153,100,data.edit(),()->action(1));button("Collect pay",x+185,y+153,115,data.edit(),()->action(2));button("Take stock",x+10,y+180,110,data.edit(),()->action(3));}button("Done",x+200,y+200,100,true,this::onClose);}
 private void save(){try{PacketDistributor.sendToServer(new UtilityNetwork.Configure(data.pos(),product.getValue(),currency.getValue(),Integer.parseInt(price.getValue()),Integer.parseInt(quantity.getValue()),""));}catch(NumberFormatException ignored){}}
 private void action(int id){PacketDistributor.sendToServer(new UtilityNetwork.Action(data.pos(),id));}
 @Override public void renderBackground(GuiGraphics g,int mx,int my,float pt){super.renderBackground(g,mx,my,pt);int x=width/2-155,y=height/2-112;g.fill(x,y,x+310,y+224,0xff263b40);g.fill(x,y,x+310,y+3,0xffbda15d);}
 @Override public void render(GuiGraphics g,int mx,int my,float pt){super.render(g,mx,my,pt);int x=width/2-155,y=height/2-112;g.drawCenteredString(font,title,width/2,y+12,0xfff2d18a);if(data.security()){g.drawString(font,"Banned item IDs / #tags, separated by commas",x+10,y+35,0xffffff,false);g.drawString(font,"Example: #minecraft:swords,minecraft:tnt",x+10,y+80,0xffffff,false);g.drawString(font,"Checks inventory, armor and both hands.",x+10,y+100,0xffffff,false);g.drawString(font,"Empty list disables detection. No items taken.",x+10,y+119,0xffffff,false);}else{g.drawString(font,"Product item ID",x+10,y+28,0xffffff,false);g.drawString(font,"Payment item ID",x+10,y+65,0xffffff,false);g.drawString(font,"Price (0–64)   Amount (1–64)",x+10,y+103,0xffffff,false);g.drawString(font,"Stock: "+data.stock()+"   Payments: "+data.bank(),x+10,y+140,0xfff2d18a,false);}g.drawString(font,data.edit()?"Owner controls enabled":"Read only: owner/operator edits",x+10,y+204,0xffb9d6cd,false);}
 @Override public boolean isPauseScreen(){return false;}
}
