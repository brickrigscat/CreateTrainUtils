package dev.dylan.trainutils.client;

import com.mojang.authlib.GameProfile;
import com.simibubi.create.AllItems;
import dev.dylan.trainutils.*;
import net.createmod.catnip.math.Pointing;
import net.createmod.ponder.api.PonderPalette;
import net.createmod.ponder.api.registration.*;
import net.createmod.ponder.api.scene.*;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.*;
import net.minecraft.world.phys.*;
import java.util.UUID;

public class TrainUtilsPonder implements PonderPlugin {
    @Override public String getModId() { return TrainUtils.ID; }
    @Override public void registerScenes(PonderSceneRegistrationHelper<ResourceLocation> h) {
        RestoredPonder.register(h);MachinePonder.register(h);ExpansionPonder.register(h);NextPonder.register(h);
        h.addStoryBoard(TrainUtils.id("stj_reader"),"stj_reader",TrainUtilsPonder::reader);
        h.addStoryBoard(TrainUtils.id("turn_tenba"),"turn_tenba",TrainUtilsPonder::tenba);
        h.addStoryBoard(TrainUtils.id("ticket_machine"),"ticket_machine",TrainUtilsPonder::ticket);
        h.addStoryBoard(TrainUtils.id("announcement_speaker"),"announcement_speaker",TrainUtilsPonder::speaker);
        h.addStoryBoard(TrainUtils.id("ticket_checker"),"ticket_checker",TrainUtilsPonder::checker);
    }
    private static void text(SceneBuilder s,String text,Vec3 pos,int ticks) { s.overlay().showText(ticks).text(text).pointAt(pos).placeNearTarget(); }
    public static void reader(SceneBuilder s,SceneBuildingUtil u) {
        s.title("stj_reader","STJ Reader: tap, insert, and pulse"); s.configureBasePlate(0,0,5); s.showBasePlate(); s.idle(10);
        var p=new BlockPos(2,1,2); var front=new Vec3(2.5,1.5,2);
        s.world().showSection(u.select().position(p),Direction.DOWN);
        text(s,"Place the reader with its copper STJ port facing you.",front,65);s.idle(70);
        s.world().showSection(u.select().fromTo(3,1,2,4,1,2),Direction.DOWN);
        s.overlay().showControls(front,Pointing.DOWN,45).rightClick().withItem(TrainUtils.STJ.get().getDefaultInstance());
        text(s,"TAP: touch the front port with an STJ. You keep the token.",front,70);s.idle(45);
        pulse(s,u,p);s.idle(35);
        s.overlay().showControls(front,Pointing.DOWN,45).rightClick().withItem(AllItems.WRENCH.asStack());
        s.world().modifyBlock(p,b->b.setValue(ReaderBlock.INSERT,true),false);
        text(s,"Use a Create wrench to switch to INSERT. Each activation consumes one STJ.",front,70);s.idle(75);
        s.overlay().showControls(front,Pointing.DOWN,40).rightClick().withItem(TrainUtils.STJ.get().getDefaultInstance());
        text(s,"INSERT consumes one STJ. Both modes pulse at strength 15 for 40 ticks.",front,90);
        pulse(s,u,p);s.idle(60);s.markAsFinished();
    }
    private static void pulse(SceneBuilder s,SceneBuildingUtil u,BlockPos p) {
        s.world().modifyBlock(p,b->b.setValue(ReaderBlock.POWERED,true),false);
        s.world().modifyBlock(new BlockPos(3,1,2),b->b.setValue(RedStoneWireBlock.POWER,15),false);
        s.world().modifyBlock(new BlockPos(4,1,2),b->b.setValue(RedstoneLampBlock.LIT,true),false);
        s.effects().indicateRedstone(p); s.idle(40);
        s.world().modifyBlock(p,b->b.setValue(ReaderBlock.POWERED,false),false);
        s.world().modifyBlock(new BlockPos(3,1,2),b->b.setValue(RedStoneWireBlock.POWER,0),false);
        s.world().modifyBlock(new BlockPos(4,1,2),b->b.setValue(RedstoneLampBlock.LIT,false),false);
    }
    public static void tenba(SceneBuilder s,SceneBuildingUtil u) {
        s.title("turn_tenba","Turn Tenba: wall-mounted turnstile");s.configureBasePlate(0,0,5);s.showBasePlate();s.idle(10);
        var p=new BlockPos(2,1,2);var center=Vec3.atCenterOf(p);
        s.world().showSection(u.select().fromTo(2,1,3,2,2,3),Direction.DOWN);
        s.world().showSection(u.select().position(p),Direction.SOUTH);
        text(s,"Attach to a sturdy WALL face. The bracket stays fixed; floor and ceiling placement are disabled.",center,85);s.idle(90);
        var person=s.world().createEntity(level->{
            var player=new RemotePlayer(net.createmod.catnip.levelWrappers.WrappedClientLevel.of(level),new GameProfile(UUID.fromString("00400000-0000-4000-8000-000000000004"),"Railway Visitor"));
            player.setPos(.5,1,2.5);player.setYRot(-90);return player;
        });
        for(int i=0;i<12;i++) {final double x=.5+i*.09;s.world().modifyEntity(person,e->e.setPos(x,1,2.5));s.idle(2);}
        s.overlay().chaseBoundingBoxOutline(PonderPalette.RED,"collision",new AABB(p),55);
        text(s,"No power: locked and solid. The visitor cannot pass.",center,55);s.idle(60);
        s.world().setBlock(new BlockPos(2,0,2),Blocks.REDSTONE_BLOCK.defaultBlockState(),false);
        s.world().showSection(u.select().position(2,0,2),Direction.DOWN);
        s.world().modifyBlock(p,b->b.setValue(TenbaBlock.POWERED,true).setValue(TenbaBlock.OPEN,true),false);
        text(s,"Power from below and leave it ON. Entry into the turnstile turns the arms 90 degrees and allows passage.",center,85);
        for(int i=0;i<24;i++) {
            final double x=1.5+i*.1;s.world().modifyEntity(person,e->e.setPos(x,1,2.5));
            if(i==4) turn(s,p,1);s.idle(2);
        }s.idle(45);
        text(s,"The visitor leaves, then enters again: another quarter-turn, with the SAME continuous power.",center,90);
        for(int i=0;i<16;i++) {
            final double x=3.8-i*.1;s.world().modifyEntity(person,e->e.setPos(x,1,2.5));
            if(i==6) turn(s,p,2);s.idle(2);
        }s.idle(65);
        text(s,"Standing inside does not spin endlessly. Leave the activation area to rearm it.",center,65);s.idle(70);
        s.world().setBlock(new BlockPos(2,0,2),Blocks.POLISHED_ANDESITE.defaultBlockState(),false);
        s.world().modifyBlock(p,b->b.setValue(TenbaBlock.POWERED,false),false);
        text(s,"Power off while occupied: collision stays off until the visitor is safely clear.",center,65);s.idle(70);
        for(int i=0;i<22;i++) {final double x=2.3+i*.1;s.world().modifyEntity(person,e->e.setPos(x,1,2.5));s.idle(2);}
        s.world().modifyBlock(p,b->b.setValue(TenbaBlock.OPEN,false),false);
        text(s,"Space clear: solid collision returns. Removing the supporting wall drops the turnstile.",center,65);s.idle(70);s.markAsFinished();
    }
    private static void turn(SceneBuilder s,BlockPos p,int rotation) {
        s.world().modifyBlockEntity(p,TenbaEntity.class,be->be.startRotation(net.createmod.catnip.animation.AnimationTickHolder.getTicks(be.getLevel())));
        s.world().modifyBlock(p,b->b.setValue(TenbaBlock.ROTATION,rotation),false);
    }
    public static void ticket(SceneBuilder s,SceneBuildingUtil u) {
        s.title("ticket_machine","Ticket machine: 5 emeralds for one STJ");s.configureBasePlate(0,0,5);s.showBasePlate();s.idle(10);
        var p=new BlockPos(2,1,2);var front=new Vec3(2.5,1.6,2);
        s.world().showSection(u.select().position(p),Direction.DOWN);
        text(s,"Place a ticket machine at the station entrance. Its placer owns the settings.",front,65);s.idle(70);
        s.overlay().showControls(front,Pointing.DOWN,65).rightClick().withItem(new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.EMERALD,5));
        text(s,"Default price: FIVE EMERALDS for ONE STJ. Keep the emeralds in your inventory.",front,85);s.idle(90);
        text(s,"Right-click to open the screen, then choose Buy 1 STJ. Payment is consumed only if you can afford it.",front,85);s.idle(90);
        s.world().createEntity(level->new net.minecraft.world.entity.item.ItemEntity(level,2.5,1.3,1.5,TrainUtils.STJ.get().getDefaultInstance()));
        s.overlay().showControls(front,Pointing.DOWN,50).withItem(TrainUtils.STJ.get().getDefaultInstance());
        text(s,"Collect your STJ. Use TAP to keep it or INSERT to spend it at an STJ Reader.",front,80);s.idle(85);
        text(s,"The owner or a server operator can change the payment item and cost. Zero cost makes tickets free.",front,85);s.idle(90);s.markAsFinished();
    }
    public static void speaker(SceneBuilder s,SceneBuildingUtil u) {
        s.title("announcement_speaker","Speaker: a message for nearby passengers");s.configureBasePlate(0,0,5);s.showBasePlate();s.idle(10);
        var p=new BlockPos(2,1,2);var center=Vec3.atCenterOf(p);
        s.world().showSection(u.select().position(p),Direction.DOWN);
        s.overlay().showControls(center,Pointing.DOWN,50).rightClick();
        text(s,"Right-click your speaker. Type your own announcement and choose a range from 1 to 128 blocks.",center,90);s.idle(95);
        s.overlay().chaseBoundingBoxOutline(PonderPalette.GREEN,"range",new AABB(0,1,0,5,3,5),85);
        text(s,"Range is a distance radius, not volume. Only players within that radius in this dimension receive it.",center,85);s.idle(90);
        text(s,"Save settings. Test saved message reads it only to you. The Voice button mutes narration on your own client.",center,90);s.idle(95);
        s.world().setBlock(new BlockPos(3,1,2),Blocks.REDSTONE_BLOCK.defaultBlockState(),false);s.world().showSection(u.select().position(3,1,2),Direction.DOWN);
        s.world().modifyBlock(p,b->b.setValue(StationBlock.POWERED,true),false);s.effects().indicateRedstone(p);
        text(s,"A new redstone pulse announces the saved text through nearby players' local narrator engines, with a text copy.",center,100);s.idle(105);
        text(s,"Continuous power does not repeat. Allow 2 seconds between announcements, then switch power off and on again.",center,95);s.idle(100);
        s.world().setBlock(new BlockPos(3,1,2),Blocks.AIR.defaultBlockState(),false);s.world().modifyBlock(p,b->b.setValue(StationBlock.POWERED,false),false);
        text(s,"Connect a station signal or your STJ Reader to trigger passenger announcements.",center,70);s.idle(75);s.markAsFinished();
    }
    public static void checker(SceneBuilder s,SceneBuildingUtil u) {
        s.title("ticket_checker","Ticket Checker: inspect a passenger's held STJ");s.configureBasePlate(0,0,5);s.showBasePlate();s.idle(10);
        var at=new Vec3(2.5,2,2.5);
        var person=s.world().createEntity(level->{
            var player=new RemotePlayer(net.createmod.catnip.levelWrappers.WrappedClientLevel.of(level),new GameProfile(UUID.fromString("00400000-0000-4000-8000-000000000005"),"Passenger"));
            player.setPos(2.5,1,2.5);player.setYRot(180);player.setItemSlot(net.minecraft.world.entity.EquipmentSlot.MAINHAND,TrainUtils.STJ.get().getDefaultInstance());return player;
        });
        text(s,"Ask the passenger to HOLD an STJ. The checker examines both hands, not hidden inventory slots.",at,85);s.idle(90);
        s.overlay().showControls(at,Pointing.DOWN,65).rightClick().withItem(TrainUtils.CHECKER.get().getDefaultInstance());
        text(s,"Hold a Ticket Checker and right-click the passenger. Green STJ FOUND confirms a held ticket.",at,90);s.idle(95);
        text(s,"Only the inspector sees the result. The passenger keeps every STJ; checking does not use up the tool.",at,85);s.idle(90);
        s.world().modifyEntity(person,e->{var player=(RemotePlayer)e;player.setItemSlot(net.minecraft.world.entity.EquipmentSlot.MAINHAND,net.minecraft.world.item.ItemStack.EMPTY);player.setItemSlot(net.minecraft.world.entity.EquipmentSlot.OFFHAND,TrainUtils.STJ.get().getDefaultInstance());});
        text(s,"An STJ in the OFF HAND counts too. A stack is reported as the number of STJs held.",at,85);s.idle(90);
        s.world().modifyEntity(person,e->((RemotePlayer)e).setItemSlot(net.minecraft.world.entity.EquipmentSlot.OFFHAND,net.minecraft.world.item.ItemStack.EMPTY));
        s.overlay().showControls(at,Pointing.DOWN,55).rightClick().withItem(TrainUtils.CHECKER.get().getDefaultInstance());
        text(s,"Empty hands or another item: red NO STJ HELD. This checks possession, not routes, payments or expiry.",at,95);s.idle(100);s.markAsFinished();
    }
}
