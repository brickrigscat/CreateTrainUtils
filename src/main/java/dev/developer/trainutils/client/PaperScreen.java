package dev.dylan.trainutils.client;
import dev.dylan.trainutils.*;import net.minecraft.client.gui.*;import net.minecraft.client.gui.components.*;import net.minecraft.client.gui.screens.Screen;import net.minecraft.network.chat.Component;import net.neoforged.neoforge.network.PacketDistributor;
public class PaperScreen extends Screen{
 private final PaperNetwork.Open data;private EditBox[] rows;
 public PaperScreen(PaperNetwork.Open d){super(Component.literal(d.label()?"Lost Luggage Label":d.sealed()?"Sealed Letter":"Write a Letter"));data=d;}
 @Override protected void init(){int x=width/2-150,y=height/2-70;rows=new EditBox[data.label()?1:4];String[] text=data.text().split("\n",-1);for(int i=0;i<rows.length;i++){rows[i]=new EditBox(font,x,y+i*25,300,20,Component.literal("Line "+(i+1)));rows[i].setMaxLength(data.label()?64:120);rows[i].setValue(i<text.length?text[i]:"");rows[i].setEditable(!data.sealed());addRenderableWidget(rows[i]);}if(!data.sealed()){addRenderableWidget(Button.builder(Component.literal("Save"),b->save(false)).bounds(x,height/2+45,95,20).build());if(!data.label())addRenderableWidget(Button.builder(Component.literal("Seal letter"),b->save(true)).bounds(x+102,height/2+45,95,20).build());}addRenderableWidget(Button.builder(Component.literal("Close"),b->onClose()).bounds(x+205,height/2+45,95,20).build());}
 private void save(boolean seal){String text=String.join("\n",java.util.Arrays.stream(rows).map(EditBox::getValue).toList());PacketDistributor.sendToServer(new PaperNetwork.Save(data.offhand(),text,seal,data.id()));onClose();}
 @Override public void render(GuiGraphics g,int x,int y,float partial){super.render(g,x,y,partial);g.drawCenteredString(font,title,width/2,height/2-98,0xffd68b);g.drawCenteredString(font,data.label()?"Drag the saved label onto a luggage trolley.":"Sealing keeps the letter readable and prevents edits.",width/2,height/2+80,0xcccccc);}
 @Override public void renderBackground(GuiGraphics g,int x,int y,float partial){g.fill(0,0,width,height,0xff20262c);}
 @Override public boolean isPauseScreen(){return false;}
}
