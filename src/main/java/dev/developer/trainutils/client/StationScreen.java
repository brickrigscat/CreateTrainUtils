package dev.dylan.trainutils.client;
import dev.dylan.trainutils.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.*;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.network.PacketDistributor;
public class StationScreen extends Screen {
    public final StationNetwork.Open data;
    public EditBox text,value;
    private String error="";
    public StationScreen(StationNetwork.Open p){super(Component.literal(p.ticket()?"STJ Ticket Machine":"Station Announcement Speaker"));data=p;}
    @Override protected void init(){
        int x=width/2-150,y=height/2-95;
        text=new EditBox(font,x+12,y+43,276,20,Component.literal(data.ticket()?"Payment item ID":"Announcement text"));text.setMaxLength(data.ticket()?128:240);text.setValue(data.ticket()?data.currency():data.text());text.setEditable(data.editable());addRenderableWidget(text);
        value=new EditBox(font,x+12,y+85,70,20,Component.literal(data.ticket()?"Cost":"Range in blocks"));value.setMaxLength(3);value.setFilter(s->s.matches("[0-9]*"));value.setValue(""+data.value());value.setEditable(data.editable());addRenderableWidget(value);
        var save=Button.builder(Component.literal("Save settings"),b->save()).bounds(x+158,y+85,130,20).build();save.active=data.editable();addRenderableWidget(save);
        if(data.ticket())addRenderableWidget(Button.builder(Component.literal("Buy 1 STJ"),b->{PacketDistributor.sendToServer(new StationNetwork.Request(data.pos(),0));onClose();}).bounds(x+12,y+120,130,20).build());
        else {var test=Button.builder(Component.literal("Test saved message"),b->PacketDistributor.sendToServer(new StationNetwork.Request(data.pos(),1))).bounds(x+12,y+120,140,20).build();test.active=data.editable();addRenderableWidget(test);}
        addRenderableWidget(Button.builder(Component.literal("Voice: "+(ClientInit.SPEAKER_VOICE.get()?"ON":"OFF")),b->{ClientInit.SPEAKER_VOICE.set(!ClientInit.SPEAKER_VOICE.get());ClientInit.SPEAKER_VOICE.save();b.setMessage(Component.literal("Voice: "+(ClientInit.SPEAKER_VOICE.get()?"ON":"OFF")));}).bounds(x+158,y+120,130,20).build());
        addRenderableWidget(Button.builder(Component.literal("Done"),b->onClose()).bounds(x+100,y+165,100,20).build());
    }
    public void save(){
        try {int n=Integer.parseInt(value.getValue());if(n<(data.ticket()?0:1)||n>(data.ticket()?64:128)||text.getValue().isBlank())throw new IllegalArgumentException();
            PacketDistributor.sendToServer(new StationNetwork.Configure(data.pos(),data.ticket()?data.text():text.getValue(),n,data.ticket()?text.getValue():data.currency()));error="Saving...";
        }catch(IllegalArgumentException e){error=data.ticket()?"Enter an item ID and cost from 0 to 64.":"Enter a message and range from 1 to 128.";}
    }
    @Override public void render(GuiGraphics g,int mx,int my,float pt){
        int x=width/2-150,y=height/2-95;
        g.fill(x-3,y-3,x+303,y+193,0xff17272a);g.fill(x,y,x+300,y+190,0xff304747);g.fill(x,y,x+300,y+3,0xffc49e56);
        super.render(g,mx,my,pt);
        g.drawCenteredString(font,title,width/2,y+12,0xfff0d48d);
        g.drawString(font,data.ticket()?"Payment item (default: minecraft:emerald)":"Message to read aloud (max 240 characters)",x+12,y+31,0xffe0e8de,false);
        g.drawString(font,data.ticket()?"Items per STJ (default: 5)":"Hearing radius in blocks (1–128)",x+12,y+73,0xffe0e8de,false);
        g.drawString(font,error.isEmpty()?(data.editable()?"You own this block. Settings are editable.":"Only the owner or an operator can edit."):error,x+12,y+149,0xffffd18a,false);

    }
    @Override public boolean isPauseScreen(){return false;}
}
