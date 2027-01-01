package dev.dylan.trainutils;

import net.minecraft.core.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.world.*;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Cat;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.phys.*;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.neoforged.neoforge.gametest.*;

@GameTestHolder("trainutils")
@PrefixGameTestTemplate(false)
public class TrainUtilsGameTests {
    @GameTest(template="empty",timeoutTicks=70)
    public static void readerPulse(GameTestHelper h) {
        var p=new BlockPos(2,1,2);var world=h.getLevel();var absolute=h.absolutePos(p);
        world.setBlock(absolute,TrainUtils.READER.get().defaultBlockState(),3);
        var player=h.makeMockPlayer(net.minecraft.world.level.GameType.SURVIVAL);var stack=new ItemStack(TrainUtils.STJ.get());
        var reader=TrainUtils.READER.get();
        var result=reader.useItemOn(stack,world.getBlockState(absolute),world,absolute,player,InteractionHand.MAIN_HAND,new BlockHitResult(Vec3.atCenterOf(absolute),Direction.NORTH,absolute,false));
        h.assertTrue(stack.getCount()==1,"TAP must keep the STJ");
        h.assertTrue(world.getBlockState(absolute).getValue(ReaderBlock.POWERED),"Reader must activate immediately");
        h.assertTrue(reader.getSignal(world.getBlockState(absolute),world,absolute,Direction.SOUTH)==15,"Pulse strength must be 15");
        h.runAtTickTime(39,()->h.assertTrue(world.getBlockState(absolute).getValue(ReaderBlock.POWERED),"Pulse must last through tick 39"));
        h.runAtTickTime(41,()->{h.assertTrue(!world.getBlockState(absolute).getValue(ReaderBlock.POWERED),"Pulse must end after 40 ticks");h.succeed();});
    }
    @GameTest(template="empty")
    public static void readerWrongFace(GameTestHelper h) {
        var p=h.absolutePos(new BlockPos(2,1,2));var world=h.getLevel();var reader=TrainUtils.READER.get();
        world.setBlock(p,reader.defaultBlockState(),3);
        reader.useItemOn(new ItemStack(TrainUtils.STJ.get()),world.getBlockState(p),world,p,h.makeMockPlayer(net.minecraft.world.level.GameType.SURVIVAL),InteractionHand.MAIN_HAND,new BlockHitResult(Vec3.atCenterOf(p),Direction.SOUTH,p,false));
        h.assertTrue(!world.getBlockState(p).getValue(ReaderBlock.POWERED),"Back face must reject STJ");h.succeed();
    }
    @GameTest(template="empty")
    public static void tenbaCollision(GameTestHelper h) {
        var p=h.absolutePos(new BlockPos(2,1,2));var world=h.getLevel();var block=TrainUtils.TENBA.get();
        world.setBlock(p.south(),Blocks.STONE.defaultBlockState(),3);world.setBlock(p,block.defaultBlockState(),3);
        h.assertTrue(!world.getBlockState(p).getCollisionShape(world,p).isEmpty(),"Unpowered gate must block passage");
        world.setBlock(p.east(),Blocks.REDSTONE_BLOCK.defaultBlockState(),3);
        h.assertTrue(world.getBlockState(p).getCollisionShape(world,p).isEmpty(),"Powered gate must be passable");
        var facing=world.getBlockState(p).getValue(TenbaBlock.FACING);
        block.neighborChanged(world.getBlockState(p),world,p,Blocks.REDSTONE_BLOCK,p.east(),false);
        h.assertTrue(world.getBlockState(p).getValue(TenbaBlock.FACING)==facing,"Continuous power must not repeat rotation");
        world.removeBlock(p.east(),false);
        h.assertTrue(!world.getBlockState(p).getCollisionShape(world,p).isEmpty(),"Clear unpowered gate must close");h.succeed();
    }
    @GameTest(template="empty",timeoutTicks=40)
    public static void safeClose(GameTestHelper h) {
        var p=h.absolutePos(new BlockPos(2,1,2));var world=h.getLevel();
        world.setBlock(p.south(),Blocks.STONE.defaultBlockState(),3);world.setBlock(p,TrainUtils.TENBA.get().defaultBlockState(),3);world.setBlock(p.east(),Blocks.REDSTONE_BLOCK.defaultBlockState(),3);
        Cat cat=EntityType.CAT.create(world);cat.setNoAi(true);cat.setPos(p.getX()+.5,p.getY(),p.getZ()+.5);world.addFreshEntity(cat);
        world.removeBlock(p.east(),false);
        h.assertTrue(world.getBlockState(p).getValue(TenbaBlock.OPEN),"Occupied gate must defer closure");
        h.runAtTickTime(5,()->{h.assertTrue(world.getBlockState(p).getValue(TenbaBlock.OPEN),"Gate must remain open while occupied");cat.discard();});
        h.runAtTickTime(10,()->{h.assertTrue(!world.getBlockState(p).getValue(TenbaBlock.OPEN),"Gate must close after occupant exits");h.succeed();});
    }
    @GameTest(template="empty")
    public static void catSnack(GameTestHelper h) {
        var world=h.getLevel();Cat cat=EntityType.CAT.create(world);var player=h.makeMockPlayer(net.minecraft.world.level.GameType.SURVIVAL);cat.tame(player);cat.setHealth(6);
        var owner=cat.getOwnerUUID();var stack=new ItemStack(TrainUtils.STJ.get(),3);
        TrainUtils.STJ.get().interactLivingEntity(stack,player,cat,InteractionHand.MAIN_HAND);
        h.assertTrue(stack.getCount()==2,"Survival cat must eat exactly one STJ");
        h.assertTrue(cat.isTame()&&owner.equals(cat.getOwnerUUID())&&cat.getHealth()==6,"Cat ownership, taming and health must survive");
        h.assertTrue(cat.getTags().contains(StjItem.CAT_TAG)&&cat.isCurrentlyGlowing(),"Cat must have persistent marker and synchronized glow");h.succeed();
    }
    @GameTest(template="empty",timeoutTicks=70)
    public static void insertPulse(GameTestHelper h) {
        var p=h.absolutePos(new BlockPos(2,1,2));var world=h.getLevel();var reader=TrainUtils.READER.get();
        world.setBlock(p,reader.defaultBlockState().setValue(ReaderBlock.INSERT,true),3);
        var token=new ItemStack(TrainUtils.STJ.get(),3);
        reader.useItemOn(token,world.getBlockState(p),world,p,h.makeMockPlayer(net.minecraft.world.level.GameType.SURVIVAL),InteractionHand.MAIN_HAND,new BlockHitResult(Vec3.atCenterOf(p),Direction.NORTH,p,false));
        h.assertTrue(world.getBlockState(p).getValue(ReaderBlock.POWERED),"INSERT must activate");
        h.assertTrue(token.getCount()==2,"INSERT must consume exactly one STJ");
        reader.useItemOn(token,world.getBlockState(p),world,p,h.makeMockPlayer(net.minecraft.world.level.GameType.SURVIVAL),InteractionHand.MAIN_HAND,new BlockHitResult(Vec3.atCenterOf(p),Direction.NORTH,p,false));
        h.assertTrue(token.getCount()==2,"Clicking during an active pulse must not consume another STJ");
        h.runAtTickTime(39,()->h.assertTrue(world.getBlockState(p).getValue(ReaderBlock.POWERED),"INSERT must last 40 ticks"));
        h.runAtTickTime(41,()->{h.assertTrue(!world.getBlockState(p).getValue(ReaderBlock.POWERED),"INSERT must stop");h.succeed();});
    }
    @GameTest(template="empty",timeoutTicks=70)
    public static void playerQuarterTurn(GameTestHelper h) {
        var p=h.absolutePos(new BlockPos(2,1,2));var world=h.getLevel();var block=TrainUtils.TENBA.get();
        world.setBlock(p.south(),Blocks.STONE.defaultBlockState(),3);world.setBlock(p,block.defaultBlockState(),3);
        world.setBlock(p.east(),Blocks.REDSTONE_BLOCK.defaultBlockState(),3);
        var player=new net.neoforged.neoforge.common.util.FakePlayer(world,new com.mojang.authlib.GameProfile(java.util.UUID.randomUUID(),"GateTester"));
        player.setNoGravity(true);player.setPos(p.getX()-2,p.getY(),p.getZ()+.5);world.addNewPlayer(player);
        h.runAtTickTime(5,()->{h.assertTrue(world.getBlockState(p).getValue(TenbaBlock.ROTATION)==0,"Empty powered gate must not rotate");player.setPos(p.getX()+.5,p.getY(),p.getZ()+.5);});
        h.runAtTickTime(10,()->h.assertTrue(world.getBlockState(p).getValue(TenbaBlock.ROTATION)==1,"Entry after power was already on must turn arms"));
        h.runAtTickTime(25,()->{h.assertTrue(world.getBlockState(p).getValue(TenbaBlock.ROTATION)==1,"Standing inside must not repeat");h.assertTrue(world.getBlockState(p).getValue(TenbaBlock.FACING)==Direction.NORTH,"Wall bracket must not turn");player.setPos(p.getX()-2,p.getY(),p.getZ()+.5);});
        h.runAtTickTime(30,()->player.setPos(p.getX()+.5,p.getY(),p.getZ()+.5));
        h.runAtTickTime(35,()->{h.assertTrue(world.getBlockState(p).getValue(TenbaBlock.ROTATION)==2,"Reentry under continuous power must turn again");world.removeBlock(p.east(),false);h.assertTrue(world.getBlockState(p).getValue(TenbaBlock.OPEN),"Player must not be trapped");});
        h.runAtTickTime(40,()->{player.discard();});
        h.runAtTickTime(45,()->{h.assertTrue(!world.getBlockState(p).getValue(TenbaBlock.OPEN),"Clear gate must lock");h.succeed();});
    }
    @GameTest(template="empty")
    public static void wallPlacement(GameTestHelper h) {
        var world=h.getLevel();var p=h.absolutePos(new BlockPos(2,1,2));var block=TrainUtils.TENBA.get();
        var player=h.makeMockPlayer(net.minecraft.world.level.GameType.CREATIVE);
        for(var face:Direction.values()) {
            var support=p.relative(face.getOpposite());world.setBlock(support,Blocks.STONE.defaultBlockState(),3);
            var context=new net.minecraft.world.item.context.BlockPlaceContext(world,player,InteractionHand.MAIN_HAND,new ItemStack(block),new BlockHitResult(Vec3.atCenterOf(support).add(Vec3.atLowerCornerOf(face.getNormal()).scale(.5)),face,support,false));
            var placed=block.getStateForPlacement(context);
            if(face.getAxis().isVertical())h.assertTrue(placed==null,"Floor/ceiling placement must fail");
            else h.assertTrue(placed!=null&&placed.getValue(TenbaBlock.FACING)==face,"Wall placement must face away from support");
            world.removeBlock(support,false);
        }
        world.setBlock(p.south(),Blocks.STONE.defaultBlockState(),3);world.setBlock(p,block.defaultBlockState(),3);
        world.removeBlock(p.south(),false);h.assertTrue(world.getBlockState(p).isAir(),"Removing supporting wall must remove gate");h.succeed();
    }
    @GameTest(template="empty")
    public static void catPersistence(GameTestHelper h) {
        var world=h.getLevel();var cat=EntityType.CAT.create(world);var player=h.makeMockPlayer(net.minecraft.world.level.GameType.SURVIVAL);
        cat.tame(player);cat.setHealth(5);cat.setOrderedToSit(true);
        TrainUtils.STJ.get().interactLivingEntity(new ItemStack(TrainUtils.STJ.get()),player,cat,InteractionHand.MAIN_HAND);
        var tag=new net.minecraft.nbt.CompoundTag();cat.saveWithoutId(tag);
        var restored=EntityType.CAT.create(world);restored.load(tag);
        h.assertTrue(restored.getTags().contains(StjItem.CAT_TAG)&&restored.isCurrentlyGlowing(),"Cat cosmetic must persist through NBT reload");
        h.assertTrue(restored.isTame()&&player.getUUID().equals(restored.getOwnerUUID())&&restored.getHealth()==5&&restored.isOrderedToSit(),"Cat state must persist");h.succeed();
    }
    @GameTest(template="empty")
    public static void creativeCatSnack(GameTestHelper h) {
        var player=h.makeMockPlayer(net.minecraft.world.level.GameType.CREATIVE);player.getAbilities().instabuild=true;
        var stack=new ItemStack(TrainUtils.STJ.get(),3);var cat=EntityType.CAT.create(h.getLevel());
        TrainUtils.STJ.get().interactLivingEntity(stack,player,cat,InteractionHand.MAIN_HAND);
        h.assertTrue(stack.getCount()==3,"Creative feeding must not consume STJ");h.succeed();
    }
    @GameTest(template="empty")
    public static void tenbaPersistence(GameTestHelper h) {
        var world=h.getLevel();var p=h.absolutePos(new BlockPos(2,1,2));
        var state=TrainUtils.TENBA.get().defaultBlockState().setValue(TenbaBlock.FACING,Direction.WEST).setValue(TenbaBlock.ROTATION,3).setValue(TenbaBlock.OPEN,true);
        world.setBlock(p,state,3);var be=(TenbaEntity)world.getBlockEntity(p);be.startRotation(1234);be.occupiedLastTick=true;
        var tag=be.saveWithFullMetadata(world.registryAccess());
        var restored=(TenbaEntity)net.minecraft.world.level.block.entity.BlockEntity.loadStatic(p,state,tag,world.registryAccess());
        h.assertTrue(restored!=null&&restored.rotationStart==1234&&restored.occupiedLastTick&&restored.getBlockState().getValue(TenbaBlock.ROTATION)==3&&restored.getBlockState().getValue(TenbaBlock.FACING)==Direction.WEST,"Gate orientation and animation data must survive NBT reload");h.succeed();
    }
    @GameTest(template="empty")
    public static void wrenchModes(GameTestHelper h) {
        var world=h.getLevel();var p=h.absolutePos(new BlockPos(2,1,2));var reader=TrainUtils.READER.get();
        world.setBlock(p,reader.defaultBlockState(),3);
        var player=h.makeMockPlayer(net.minecraft.world.level.GameType.SURVIVAL);
        player.setItemInHand(InteractionHand.MAIN_HAND,com.simibubi.create.AllItems.WRENCH.asStack());
        var context=new net.minecraft.world.item.context.UseOnContext(player,InteractionHand.MAIN_HAND,new BlockHitResult(Vec3.atCenterOf(p),Direction.NORTH,p,false));
        reader.onWrenched(world.getBlockState(p),context);
        h.assertTrue(world.getBlockState(p).getValue(ReaderBlock.INSERT),"Wrench must select INSERT");
        reader.onWrenched(world.getBlockState(p),context);
        h.assertTrue(!world.getBlockState(p).getValue(ReaderBlock.INSERT),"Second wrench must select TAP");h.succeed();
    }
    @GameTest(template="empty")
    public static void ownedCatInteraction(GameTestHelper h) {
        var player=h.makeMockPlayer(net.minecraft.world.level.GameType.SURVIVAL);var cat=EntityType.CAT.create(h.getLevel());
        cat.tame(player);cat.setOrderedToSit(true);player.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(TrainUtils.STJ.get(),2));
        var event=new net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.EntityInteract(player,InteractionHand.MAIN_HAND,cat);
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(event);
        h.assertTrue(event.isCanceled()&&event.getCancellationResult().consumesAction(),"STJ must intercept vanilla owner sit interaction");
        h.assertTrue(player.getMainHandItem().getCount()==1&&cat.isOrderedToSit()&&cat.getTags().contains(StjItem.CAT_TAG),"Owned cat must eat one STJ without toggling sitting");h.succeed();
    }
    @GameTest(template="empty")
    public static void insertConsumptionEdges(GameTestHelper h) {
        var world=h.getLevel();var p=h.absolutePos(new BlockPos(2,1,2));var reader=TrainUtils.READER.get();
        world.setBlock(p,reader.defaultBlockState().setValue(ReaderBlock.INSERT,true),3);
        var player=h.makeMockPlayer(net.minecraft.world.level.GameType.CREATIVE);player.getAbilities().instabuild=true;
        var token=new ItemStack(TrainUtils.STJ.get());
        reader.useItemOn(token,world.getBlockState(p),world,p,player,InteractionHand.MAIN_HAND,new BlockHitResult(Vec3.atCenterOf(p),Direction.SOUTH,p,false));
        h.assertTrue(token.getCount()==1&&!world.getBlockState(p).getValue(ReaderBlock.POWERED),"Wrong face must not consume or activate");
        reader.useItemOn(token,world.getBlockState(p),world,p,player,InteractionHand.MAIN_HAND,new BlockHitResult(Vec3.atCenterOf(p),Direction.NORTH,p,false));
        h.assertTrue(token.isEmpty()&&world.getBlockState(p).getValue(ReaderBlock.POWERED),"Last STJ must be consumed, including Creative testing");h.succeed();
    }
    private static StationEntity station(GameTestHelper h,boolean ticket) {
        var p=h.absolutePos(new BlockPos(2,1,2));h.getLevel().setBlock(p,(ticket?TrainUtils.TICKET_MACHINE.get():TrainUtils.SPEAKER.get()).defaultBlockState(),3);return (StationEntity)h.getLevel().getBlockEntity(p);
    }
    @GameTest(template="empty")
    public static void ticketPurchase(GameTestHelper h) {
        var be=station(h,true);var p=h.makeMockPlayer(net.minecraft.world.level.GameType.SURVIVAL);p.setPos(Vec3.atCenterOf(be.getBlockPos()));
        p.getInventory().add(new ItemStack(Items.EMERALD,10));
        h.assertTrue(be.price==5&&be.currency.equals("minecraft:emerald"),"Default price must be five emeralds");
        h.assertTrue(be.purchase(p),"Five emerald purchase succeeds");
        h.assertTrue(p.getInventory().countItem(Items.EMERALD)==5&&p.getInventory().countItem(TrainUtils.STJ.get())==1,"Exactly five emeralds exchanged for one STJ");
        h.assertTrue(be.purchase(p)&&!be.purchase(p),"Second purchase succeeds, third fails without funds");
        h.assertTrue(p.getInventory().countItem(TrainUtils.STJ.get())==2,"Cannot get extra ticket without payment");h.succeed();
    }
    @GameTest(template="empty")
    public static void stationSettings(GameTestHelper h) {
        var be=station(h,true);var owner=h.makeMockPlayer(net.minecraft.world.level.GameType.SURVIVAL);owner.setPos(Vec3.atCenterOf(be.getBlockPos()));be.owner=owner.getUUID();
        h.assertTrue(be.configure(owner,"",2,"minecraft:iron_ingot"),"Owner may change price and payment item");
        owner.getInventory().add(new ItemStack(Items.IRON_INGOT,3));h.assertTrue(be.purchase(owner)&&owner.getInventory().countItem(Items.IRON_INGOT)==1,"Custom price used");
        h.assertTrue(!be.configure(owner,"",-1,"minecraft:emerald")&&!be.configure(owner,"",65,"minecraft:emerald")&&!be.configure(owner,"",1,"missing:item"),"Invalid costs/items rejected");
        h.assertTrue(be.configure(owner,"",0,"minecraft:emerald")&&be.purchase(owner),"Owner may offer free tickets");
        be.owner=java.util.UUID.randomUUID();h.assertTrue(!be.configure(owner,"",1,"minecraft:emerald"),"Non-owner cannot change settings");
        owner.setPos(Vec3.atCenterOf(be.getBlockPos()).add(20,0,0));h.assertTrue(!be.purchase(owner),"Remote purchases rejected");h.succeed();
    }
    @GameTest(template="empty",timeoutTicks=70)
    public static void speakerRangeAndTrigger(GameTestHelper h) {
        var be=station(h,false);var p=h.makeMockPlayer(net.minecraft.world.level.GameType.SURVIVAL);p.setPos(Vec3.atCenterOf(be.getBlockPos()));be.owner=p.getUUID();
        h.assertTrue(be.configure(p,"Platform 2 is ready.",8,""),"Owner sets message and radius");
        h.assertTrue(!be.configure(p,"",8,"")&&!be.configure(p,"Hello",129,"")&&!be.configure(p,"Hello",0,""),"Invalid text/range rejected");
        p.setPos(Vec3.atCenterOf(be.getBlockPos()).add(8,0,0));h.assertTrue(be.inRange(p),"Boundary is included");
        p.setPos(Vec3.atCenterOf(be.getBlockPos()).add(8.01,0,0));h.assertTrue(!be.inRange(p),"Outside radius excluded");
        var pos=be.getBlockPos();h.getLevel().setBlock(pos.east(),Blocks.REDSTONE_BLOCK.defaultBlockState(),3);long first=be.lastAnnouncement;
        h.assertTrue(first==h.getLevel().getGameTime(),"Rising redstone triggers announcement");
        h.runAtTickTime(10,()->{TrainUtils.SPEAKER.get().neighborChanged(be.getBlockState(),h.getLevel(),pos,Blocks.REDSTONE_BLOCK,pos.east(),false);h.assertTrue(be.lastAnnouncement==first,"Continuous power does not repeat");h.assertTrue(!be.announce(),"Cooldown blocks rapid announcements");});
        h.runAtTickTime(45,()->{h.getLevel().removeBlock(pos.east(),false);h.getLevel().setBlock(pos.east(),Blocks.REDSTONE_BLOCK.defaultBlockState(),3);h.assertTrue(be.lastAnnouncement>first,"New pulse after cooldown announces again");h.succeed();});
    }
    @GameTest(template="empty")
    public static void stationPersistence(GameTestHelper h) {
        var be=station(h,false);be.owner=java.util.UUID.randomUUID();be.message="The train is ready.";be.range=37;be.price=9;be.currency="minecraft:gold_nugget";be.lastAnnouncement=123;
        var saved=be.saveWithFullMetadata(h.getLevel().registryAccess());var loaded=(StationEntity)net.minecraft.world.level.block.entity.BlockEntity.loadStatic(be.getBlockPos(),be.getBlockState(),saved,h.getLevel().registryAccess());
        h.assertTrue(loaded!=null&&be.owner.equals(loaded.owner)&&loaded.message.equals(be.message)&&loaded.range==37&&loaded.price==9&&loaded.currency.equals(be.currency)&&loaded.lastAnnouncement==123,"Settings and ownership survive NBT");h.succeed();
    }
    @GameTest(template="empty")
    public static void checkerHeldTickets(GameTestHelper h) {
        var passenger=h.makeMockPlayer(net.minecraft.world.level.GameType.SURVIVAL);
        passenger.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(TrainUtils.STJ.get(),3));passenger.setItemInHand(InteractionHand.OFF_HAND,new ItemStack(TrainUtils.STJ.get(),2));
        var check=TicketCheckerItem.inspect(passenger);h.assertTrue(check.found()&&check.mainHand()==3&&check.offHand()==2&&check.total()==5,"Both hands counted");
        h.assertTrue(TicketCheckerItem.result(passenger,check).getString().contains("STJ FOUND (5 held)"),"Positive feedback includes total");
        passenger.setItemInHand(InteractionHand.MAIN_HAND,ItemStack.EMPTY);h.assertTrue(TicketCheckerItem.inspect(passenger).total()==2,"Offhand alone is accepted");h.succeed();
    }
    @GameTest(template="empty")
    public static void checkerRejectsHiddenAndFake(GameTestHelper h) {
        var passenger=h.makeMockPlayer(net.minecraft.world.level.GameType.SURVIVAL);passenger.getInventory().setItem(9,new ItemStack(TrainUtils.STJ.get(),4));
        var fake=new ItemStack(Items.PAPER);fake.set(net.minecraft.core.component.DataComponents.CUSTOM_NAME,net.minecraft.network.chat.Component.literal("STJ"));passenger.setItemInHand(InteractionHand.MAIN_HAND,fake);
        var check=TicketCheckerItem.inspect(passenger);h.assertTrue(!check.found(),"Hidden tickets and renamed paper do not count");h.assertTrue(TicketCheckerItem.result(passenger,check).getString().contains("NO STJ HELD"),"Negative feedback is explicit");h.succeed();
    }
    @GameTest(template="empty")
    public static void checkerInteractionEvent(GameTestHelper h) {
        var inspector=h.makeMockPlayer(net.minecraft.world.level.GameType.SURVIVAL);var passenger=h.makeMockPlayer(net.minecraft.world.level.GameType.SURVIVAL);
        inspector.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(TrainUtils.CHECKER.get()));passenger.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(TrainUtils.STJ.get(),3));
        var event=new net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.EntityInteract(inspector,InteractionHand.MAIN_HAND,passenger);net.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(event);
        h.assertTrue(event.isCanceled()&&event.getCancellationResult().consumesAction(),"Checker interaction routed through entity event");
        h.assertTrue(inspector.getCooldowns().isOnCooldown(TrainUtils.CHECKER.get()),"Successful check applies short anti-spam cooldown");
        h.assertTrue(passenger.getMainHandItem().getCount()==3&&inspector.getMainHandItem().getCount()==1,"No ticket or checker consumed");
        h.assertTrue(TrainUtils.CHECKER.get().interactLivingEntity(inspector.getMainHandItem(),inspector,EntityType.CAT.create(h.getLevel()),InteractionHand.MAIN_HAND)==InteractionResult.PASS,"Non-player interaction ignored");h.succeed();
    }
}
