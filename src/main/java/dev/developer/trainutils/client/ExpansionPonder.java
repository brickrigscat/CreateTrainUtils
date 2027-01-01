package dev.dylan.trainutils.client;

import com.mojang.authlib.GameProfile;
import dev.dylan.trainutils.*;
import net.createmod.catnip.math.Pointing;
import net.createmod.ponder.api.PonderPalette;
import net.createmod.ponder.api.registration.PonderSceneRegistrationHelper;
import net.createmod.ponder.api.scene.*;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.core.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.phys.*;
import java.util.UUID;

public class ExpansionPonder {
    public static void register(PonderSceneRegistrationHelper<ResourceLocation> h) {
        h.addStoryBoard(TrainUtils.id("vending_machine"),"vending_machine",ExpansionPonder::vending);
        h.addStoryBoard(TrainUtils.id("security_detector"),"security_detector",ExpansionPonder::security);
        h.addStoryBoard(TrainUtils.id("departure_detector"),"departure_detector",ExpansionPonder::departure);
        h.addStoryBoard(TrainUtils.id("pole"),"pole",ExpansionPonder::pole);
        h.addStoryBoard(TrainUtils.id("train_light"),"train_light",ExpansionPonder::light);
        h.addStoryBoard(TrainUtils.id("creative_train_wrench"),"creative_train_wrench",ExpansionPonder::wrench);
        h.addStoryBoard(TrainUtils.id("grass_cutter"),"grass_cutter",ExpansionPonder::grass);
        h.addStoryBoard(TrainUtils.id("vacuum"),"vacuum",ExpansionPonder::vacuum);
    }
    private static void base(SceneBuilder s) {s.configureBasePlate(0,0,5);s.showBasePlate();s.idle(10);}
    private static void text(SceneBuilder s,String text,Vec3 pos,int ticks) {s.overlay().showText(ticks).text(text).pointAt(pos).placeNearTarget();}
    public static void vending(SceneBuilder s,SceneBuildingUtil u) {
        s.title("vending_machine","Vending machine: stock, sell, collect");base(s);var p=new BlockPos(2,1,2);var at=Vec3.atCenterOf(p);
        s.world().showSection(u.select().position(p),Direction.DOWN);
        text(s,"The placer owns this shop. Right-click to choose a product, payment item, price and items per sale.",at,85);s.idle(90);
        s.overlay().showControls(at,Pointing.DOWN,55).rightClick().withItem(new ItemStack(Items.BREAD));
        text(s,"Default: one bread costs one emerald. Hold bread and press Deposit held to load real stock.",at,85);s.idle(90);
        s.overlay().showControls(at,Pointing.DOWN,55).rightClick().withItem(new ItemStack(Items.EMERALD));
        text(s,"Customers press Buy. A sale requires enough stock and payment; the product goes into their inventory.",at,85);s.idle(90);
        s.world().createEntity(l->new ItemEntity(l,2.5,1.3,1.4,new ItemStack(Items.BREAD)));
        text(s,"The owner collects payments or takes stock back. Empty the relevant storage before changing product or currency.",at,95);s.idle(100);
        text(s,"Breaking the machine drops its remaining stock and payments. Products are never generated for free.",at,85);s.idle(90);s.markAsFinished();
    }
    public static void security(SceneBuilder s,SceneBuildingUtil u) {
        s.title("security_detector","Security detector: a pass-through alarm");base(s);var p=new BlockPos(2,1,2);var at=new Vec3(2.5,2,2.5);
        s.world().showSection(u.select().fromTo(2,1,2,2,2,2),Direction.DOWN);
        text(s,"This detector is TWO blocks tall and always pass-through. It checks items without taking them away.",at,85);s.idle(90);
        s.overlay().showControls(at,Pointing.DOWN,50).rightClick();
        text(s,"The owner can ban item IDs or tags, separated by commas. The default #minecraft:swords detects all swords.",at,100);s.idle(105);
        var person=s.world().createEntity(l->{var player=new RemotePlayer(net.createmod.catnip.levelWrappers.WrappedClientLevel.of(l),new GameProfile(UUID.fromString("00400000-0000-4000-8000-000000000006"),"Visitor"));player.setPos(2.5,1,.5);player.setYRot(0);player.setItemSlot(EquipmentSlot.MAINHAND,new ItemStack(Items.IRON_SWORD));return player;});
        text(s,"A banned item anywhere in the inventory, armor or either hand triggers strength 15 for one second on entry.",at,100);
        for(int i=0;i<25;i++){final double z=.5+i*.12;s.world().modifyEntity(person,e->e.setPos(2.5,1,z));if(i==9){s.world().modifyBlocks(u.select().fromTo(2,1,2,2,2,2),b->b.setValue(UtilityBlock.POWERED,true),false);s.effects().indicateRedstone(p);}if(i==19)s.world().modifyBlocks(u.select().fromTo(2,1,2,2,2,2),b->b.setValue(UtilityBlock.POWERED,false),false);s.idle(2);}s.idle(60);
        s.world().modifyEntity(person,e->((RemotePlayer)e).setItemSlot(EquipmentSlot.MAINHAND,ItemStack.EMPTY));
        text(s,"With no forbidden items, the visitor passes silently. Remaining inside does not continuously retrigger the alarm.",at,90);
        for(int i=0;i<25;i++){final double z=3.5-i*.12;s.world().modifyEntity(person,e->e.setPos(2.5,1,z));s.idle(2);}s.idle(50);s.markAsFinished();
    }
    public static void departure(SceneBuilder s,SceneBuildingUtil u) {
        s.title("departure_detector","Departure detector: pulse AFTER a train leaves");base(s);var p=new BlockPos(2,1,0);var at=Vec3.atCenterOf(p);
        s.world().showSection(u.select().fromTo(0,1,2,4,1,2),Direction.DOWN);
        s.overlay().showControls(new Vec3(2.5,1.1,2.5),Pointing.DOWN,60).rightClick().withItem(new ItemStack(TrainUtils.DEPARTURE_ITEM.get()));
        text(s,"First right-click a track with the detector item to select it. Then place the detector nearby, just like a Create observer.",at,100);s.idle(105);
        s.world().showSection(u.select().fromTo(2,1,0,3,1,0),Direction.DOWN);
        var train=s.world().showIndependentSection(u.select().fromTo(0,2,2,1,3,2),Direction.DOWN);
        s.world().moveSection(train,new Vec3(1.5,0,0),40);
        text(s,"Arrival: no output. While the train occupies the selected observation point, output stays OFF.",at,90);s.idle(95);
        text(s,"Only a change from occupied to clear creates a departure pulse. Create briefly confirms that the track is clear.",at,95);s.world().moveSection(train,new Vec3(4,0,0),60);s.idle(68);
        s.world().modifyBlock(p,b->b.setValue(DepartureBlock.POWERED,true),false);s.world().modifyBlock(new BlockPos(3,1,0),b->b.setValue(RedstoneLampBlock.LIT,true),false);s.effects().indicateRedstone(p);s.idle(20);
        s.world().modifyBlock(p,b->b.setValue(DepartureBlock.POWERED,false),false);s.world().modifyBlock(new BlockPos(3,1,0),b->b.setValue(RedstoneLampBlock.LIT,false),false);s.idle(15);
        text(s,"Strength 15 lasts exactly 20 game ticks: one second. An empty track does not keep retriggering it.",at,95);s.idle(100);s.markAsFinished();
    }
    public static void pole(SceneBuilder s,SceneBuildingUtil u) {
        s.title("pole","Pole: carry redstone upward");base(s);var at=new Vec3(2.5,2,2.5);
        s.world().showSection(u.select().fromTo(2,1,2,2,3,2),Direction.DOWN);
        text(s,"Stack these thin poles beneath a Train Light. Each pole reads the block directly BELOW it.",at,85);s.idle(90);
        power(s,true);text(s,"Power travels UP the stack with one game tick of delay per pole. It is not sent sideways or downward.",at,95);s.idle(100);
        power(s,false);text(s,"Remove power below: the stack turns off, and the light becomes green again.",at,85);s.idle(90);s.markAsFinished();
    }
    public static void light(SceneBuilder s,SceneBuildingUtil u) {
        s.title("train_light","Train Light: one lens, two colors");base(s);var at=new Vec3(2.5,3.5,2.5);
        s.world().showSection(u.select().fromTo(2,1,2,2,3,2),Direction.DOWN);
        text(s,"Place the single-lens light on a pole. Its connector aligns with the center of the pole.",at,85);s.idle(90);
        text(s,"No redstone means GREEN. The lamp emits light in either color.",at,75);s.idle(80);
        power(s,true);text(s,"Redstone power means RED. Connect the pole base to your railway control circuit.",at,85);s.idle(90);
        power(s,false);text(s,"Removing power returns it to GREEN. This is a display lamp, not an automatic train-stopping signal.",at,90);s.idle(95);s.markAsFinished();
    }
    private static void power(SceneBuilder s,boolean on){s.world().setBlock(new BlockPos(2,0,2),(on?Blocks.REDSTONE_BLOCK:Blocks.POLISHED_ANDESITE).defaultBlockState(),false);for(int y=1;y<=2;y++){s.idle(1);s.world().modifyBlock(new BlockPos(2,y,2),b->b.setValue(PoleBlock.POWER,on?15:0),false);}s.world().modifyBlock(new BlockPos(2,3,2),b->b.setValue(TrainLightBlock.POWERED,on),false);}
    public static void wrench(SceneBuilder s,SceneBuildingUtil u) {
        s.title("creative_train_wrench","Creative Train Wrench: announcements and relocation");base(s);var at=new Vec3(2.5,2,2.5);
        s.world().createEntity(l->new ItemEntity(l,2.5,1.4,2.5,new ItemStack(TrainUtils.CREATIVE_WRENCH.get())));
        s.overlay().showControls(at,Pointing.DOWN,70).withItem(new ItemStack(TrainUtils.CREATIVE_WRENCH.get()));
        text(s,"Creative-only: hold this purple wrench in your MAIN HAND. Your chat is sent to every online player's narrator.",at,100);s.idle(105);
        text(s,"Players also receive a text copy. The Train Utils Voice setting lets each player mute their own narration.",at,90);s.idle(95);
        s.overlay().showControls(at,Pointing.DOWN,60).rightClick().withItem(new ItemStack(TrainUtils.CREATIVE_WRENCH.get()));
        text(s,"Right-click a stopped assembled train to begin Create's normal relocation mode. Keep holding the wrench.",at,100);s.idle(105);
        text(s,"Aim at valid track and follow Create's relocation preview. Create's distance and train-placement checks still apply.",at,100);s.idle(105);s.markAsFinished();
    }
    public static void grass(SceneBuilder s,SceneBuildingUtil u) {
        s.title("grass_cutter","Grass Cutter: clear nearby grass");base(s);var at=new Vec3(2.5,1.5,2.5);
        s.world().showSection(u.select().fromTo(0,1,0,4,1,4),Direction.DOWN);
        s.overlay().showControls(at,Pointing.DOWN,65).withItem(new ItemStack(TrainUtils.GRASS_CUTTER.get()));
        text(s,"Hold the Grass Cutter in either hand. Every five ticks it removes short and tall grass within a five-block radius.",at,100);s.idle(105);
        for(var p:new BlockPos[]{new BlockPos(1,1,1),new BlockPos(2,1,2),new BlockPos(3,1,3)}){s.world().destroyBlock(p);s.idle(10);}
        text(s,"Grass produces no drops. Flowers and crops stay in place. Put the tool away to stop cutting.",at,95);s.idle(100);s.markAsFinished();
    }
    public static void vacuum(SceneBuilder s,SceneBuildingUtil u) {
        s.title("vacuum","Vacuum: delete dropped items");base(s);var at=new Vec3(2.5,1.5,2.5);
        var drop=s.world().createEntity(l->new ItemEntity(l,2.5,1.1,2.5,new ItemStack(Items.COBBLESTONE,12)));
        s.overlay().showControls(at,Pointing.DOWN,65).withItem(new ItemStack(TrainUtils.VACUUM.get()));
        text(s,"Hold the Vacuum in either hand to DELETE dropped item entities within five blocks, every five game ticks.",at,100);s.idle(105);
        s.world().modifyEntity(drop,e->e.discard());
        text(s,"This destroys items; it does not collect them. Player inventories, placed blocks and mobs are unaffected.",at,100);s.idle(105);
        text(s,"Put it away when finished. The Vacuum and Grass Cutter are in the Extra creative tab and have survival recipes.",at,95);s.idle(100);s.markAsFinished();
    }
}
