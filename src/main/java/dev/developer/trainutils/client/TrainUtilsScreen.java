package dev.dylan.trainutils.client;
import dev.dylan.trainutils.TrainUtils;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.Block;
import java.util.*;

public class TrainUtilsScreen extends Screen {
    private final Screen parent;
    private int versionClicks,catClicks,score,round;
    private boolean revealed,game,answered;
    private final Random random=new Random();
    private final List<Block> pool=new ArrayList<>();
    private Block answer;
    private final List<Block> choices=new ArrayList<>();
    private String result="";
    private boolean tips=true;
    public TrainUtilsScreen(Screen parent) { super(Component.literal("Create: Train Utils")); this.parent=parent; tips=ClientInit.SHOW_TIPS.get(); }
    @Override protected void init() {
        if(pool.isEmpty()) for(Block b:BuiltInRegistries.BLOCK) {
            var key=BuiltInRegistries.BLOCK.getKey(b);
            if(key.getNamespace().equals("minecraft")&&b.asItem()!=Items.AIR) pool.add(b);
        }
        rebuild();
    }
    private void rebuild() {
        clearWidgets();
        int cx=width/2;
        addRenderableWidget(Button.builder(Component.literal("Train Utils v1"),b->{ if(++versionClicks>=10) { revealed=true; rebuild(); } }).bounds(cx-85,18,170,20).build());
        addRenderableWidget(Button.builder(Component.literal("Done"),b->onClose()).bounds(cx-45,height-27,90,20).build());
        if(game) {
            if(answer==null) nextRound();
            List<Block> options=choices;
            for(int i=0;i<4;i++) {
                Block option=options.get(i);
                var button=Button.builder(option.getName(),b->{ if(answered)return; answered=true; if(option==answer) { score++; result="Purr-fect! Correct."; } else result="It was "+answer.getName().getString()+"!"; rebuild(); }).bounds(cx-150+(i%2)*155,132+(i/2)*24,145,20).build();
                button.active=!answered; addRenderableWidget(button);
            }
            var next=Button.builder(Component.literal("Next round"),b->{nextRound();rebuild();}).bounds(cx-110,182,105,20).build(); next.active=answered; addRenderableWidget(next);
            addRenderableWidget(Button.builder(Component.literal("Restart"),b->{score=0;round=0;nextRound();rebuild();}).bounds(cx+5,182,105,20).build());
        } else if(!revealed) {
            addRenderableWidget(Button.builder(Component.literal("Instructions: "+(tips?"Shown":"Hidden")),b->{tips=!tips;ClientInit.SHOW_TIPS.set(tips);ClientInit.SHOW_TIPS.save();rebuild();}).bounds(cx-90,70,180,20).build());
        }
    }
    private void nextRound() {
        answer=pool.get(random.nextInt(pool.size()));round++;answered=false;result="Which block am I carrying?";
        choices.clear();choices.add(answer);
        while(choices.size()<4) { Block b=pool.get(random.nextInt(pool.size()));if(!choices.contains(b))choices.add(b); }
        Collections.shuffle(choices,random);
    }
    @Override public boolean mouseClicked(double x,double y,int button) {
        if(revealed&&!game&&button==0&&x>=width/2+25&&x<=width/2+65&&y>=85&&y<=125) {
            if(++catClicks>=5) { game=true; rebuild(); } return true;
        }
        return super.mouseClicked(x,y,button);
    }
    private void catTrain(GuiGraphics g,int x,int y,float ticks) {
        int bounce=(int)(Math.sin(ticks*.12)*2);
        y+=bounce;
        // Original pixel locomotive: brass boiler, cab, copper trim, animated drive rods.
        g.fill(x-72,y+40,x+80,y+46,0xff302f32);
        g.fill(x-65,y+5,x+20,y+39,0xff415b55);
        g.fill(x-65,y+5,x+20,y+10,0xffb58e48);
        g.fill(x-67,y+13,x-61,y+35,0xffe5bd6c);
        g.fill(x-48,y-9,x-35,y+8,0xff34383c);
        g.fill(x-52,y-12,x-31,y-6,0xffbf8451);
        g.fill(x+15,y-14,x+75,y+40,0xff8b6039);
        g.fill(x+21,y-9,x+67,y+22,0xff202f37);
        g.fill(x+10,y-19,x+80,y-12,0xffd5b66f);
        // Cat conductor.
        g.fill(x+31,y-3,x+57,y+17,0xffd7a875);
        g.fill(x+29,y-10,x+36,y+3,0xffd7a875); g.fill(x+52,y-10,x+59,y+3,0xffd7a875);
        g.fill(x+33,y+4,x+37,y+7,0xff182724); g.fill(x+49,y+4,x+53,y+7,0xff182724);
        g.fill(x+42,y+10,x+46,y+13,0xffad6057);
        g.fill(x+29,y-7,x+59,y-3,0xff476b8e);
        g.fill(x-55,y+15,x+8,y+30,0xffe9d8a1);
        g.pose().pushPose(); g.pose().translate(x-53,y+19,0);g.pose().scale(.65f,.65f,1);g.drawString(font,"Train Utils v1",0,0,0xff302f32,false);g.pose().popPose();
        for(int wx:new int[]{-50,-13,48}) {
            g.fill(x+wx-10,y+36,x+wx+10,y+54,0xff21282d);g.fill(x+wx-6,y+39,x+wx+6,y+51,0xff9b9e91);
            int dx=(int)(Math.cos(ticks*.2)*5),dy=(int)(Math.sin(ticks*.2)*5);
            g.fill(x+wx+dx-2,y+44+dy-2,x+wx+dx+2,y+44+dy+2,0xffd2b36e);
        }
        for(int i=0;i<3;i++) { int rise=(int)((ticks*0.7+i*12)%38); g.fill(x-46+rise/3,y-18-rise,x-38+rise/3,y-10-rise,0xff6f8186); }
    }
    @Override public void render(GuiGraphics g,int mx,int my,float partial) {
        g.fill(0,0,width,height,0xff162126);
        g.fill(width/2-170,10,width/2+170,height-8,0xff26353a);
        g.fill(width/2-170,10,width/2+170,13,0xffcda75b);
        super.render(g,mx,my,partial);
        float time=(System.currentTimeMillis()%100000)/50f;
        if(game) {
            g.drawCenteredString(font,"Conductor Cat • Guess the Block",width/2,47,0xffe4c780);
            g.drawCenteredString(font,"Score "+score+" / "+(answered?round:round-1)+"    Round "+round,width/2,61,0xffcbd8d4);
            if(answer!=null) { g.pose().pushPose();g.pose().translate(width/2-20,72,0);g.pose().scale(2.5f,2.5f,2.5f);g.renderItem(answer.asItem().getDefaultInstance(),0,0);g.pose().popPose(); }
            g.drawCenteredString(font,result,width/2,118,0xffe7ddd0);
            g.pose().pushPose();g.pose().scale(.4f,.4f,.4f);catTrain(g,100,180,time);g.pose().popPose();
        } else if(revealed) {
            catTrain(g,width/2,105,time);
            g.drawCenteredString(font,"A railway cat has arrived...",width/2,180,0xffe4c780);
        } else if(tips) {
            g.drawCenteredString(font,"STJ Reader: use the front port. Wrench swaps modes.",width/2,112,0xffd6e0db);
            g.drawCenteredString(font,"Both modes send a 2-second redstone pulse.",width/2,128,0xffd6e0db);
            g.drawCenteredString(font,"Turn Tenba: powered = passable. Clear space = safe close.",width/2,152,0xffd6e0db);
            g.drawCenteredString(font,"Hover any Train Utils block and hold W to Ponder.",width/2,176,0xffe4c780);
        }
    }
    boolean gameOpen() { return game; }
    boolean answered() { return answered; }
    int round() { return round; }
    int score() { return score; }
    @Override public void onClose() { minecraft.setScreen(parent); }
}
