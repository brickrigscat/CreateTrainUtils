package dev.dylan.trainutils.client;

import dev.dylan.trainutils.TrainUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.Difficulty;
import net.minecraft.world.level.*;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.createmod.ponder.foundation.PonderIndex;
import net.createmod.ponder.foundation.ui.PonderUI;
import net.neoforged.neoforge.client.event.ClientTickEvent;

/** Explicit opt-in development smoke test. Never runs in normal installations. */
public final class ClientSmoke {
    private static int stage,ticks,expansionScene;
    private static final String[] EXPANSION={"vending_machine","security_detector","departure_detector","pole","train_light","creative_train_wrench","grass_cutter","vacuum"};
    private static net.minecraft.core.BlockPos stationPos;
    public static void tick(ClientTickEvent.Post event) {
        var mc=Minecraft.getInstance();
        if(!Boolean.getBoolean("trainutils.smoke"))return;
        try {
            if(stage==0 && mc.getOverlay()==null && mc.screen!=null && !(mc.screen instanceof TitleScreen)) {
                System.out.println("TRAINUTILS_SMOKE: bypassing startup screen "+mc.screen.getClass().getSimpleName());
                mc.options.onboardingAccessibilityFinished();mc.setScreen(new TitleScreen());
            }
            if(stage==0 && mc.getOverlay()==null && mc.screen instanceof TitleScreen) {
                stage=1;
                mc.createWorldOpenFlows().createFreshLevel("TrainUtilsSmoke_"+System.currentTimeMillis(),
                    new LevelSettings("Train Utils QA",GameType.CREATIVE,false,Difficulty.PEACEFUL,true,new GameRules(),WorldDataConfiguration.DEFAULT),
                    new WorldOptions(004L,false,false),
                    registry->registry.registryOrThrow(Registries.WORLD_PRESET).getHolderOrThrow(WorldPresets.FLAT).value().createWorldDimensions(),mc.screen);
            } else if(stage==1 && mc.level!=null && mc.player!=null) {
                ticks=0;stage=2;mc.setScreen(null);
                System.out.println("TRAINUTILS_SMOKE: client world loaded");
            } else if(stage==2 && ++ticks==60) {
                if(!PonderIndex.getSceneAccess().doScenesExistForId(TrainUtils.id("stj_reader"))||!PonderIndex.getSceneAccess().doScenesExistForId(TrainUtils.id("turn_tenba")))throw new IllegalStateException("Ponder registration missing");
                if(!PonderIndex.getSceneAccess().doScenesExistForId(TrainUtils.id("ticket_machine"))||!PonderIndex.getSceneAccess().doScenesExistForId(TrainUtils.id("announcement_speaker")))throw new IllegalStateException("Station Ponder registration missing");
                if(!PonderIndex.getSceneAccess().doScenesExistForId(TrainUtils.id("ticket_checker")))throw new IllegalStateException("Checker Ponder missing");
                if(Boolean.getBoolean("trainutils.smokeExpansionOnly")){for(String id:EXPANSION)if(!PonderIndex.getSceneAccess().doScenesExistForId(TrainUtils.id(id)))throw new IllegalStateException("Ponder missing: "+id);mc.setScreen(PonderUI.of(TrainUtils.id(EXPANSION[0])));stage=30;ticks=0;}else if(Boolean.getBoolean("trainutils.smokeCheckerOnly")){mc.setScreen(PonderUI.of(TrainUtils.id("ticket_checker")));stage=20;ticks=0;}else if(Boolean.getBoolean("trainutils.smokeStationOnly")){mc.setScreen(PonderUI.of(TrainUtils.id("ticket_machine")));stage=8;ticks=0;}else{mc.setScreen(PonderUI.of(TrainUtils.id("stj_reader")));stage=3;ticks=0;}
            } else if(stage==30) {
                if(++ticks==140)shot(EXPANSION[expansionScene]+"-ponder.png");
                if(ticks==600){System.out.println("TRAINUTILS_SMOKE: expansion Ponder completed "+EXPANSION[expansionScene]);ticks=0;if(++expansionScene<EXPANSION.length)mc.setScreen(PonderUI.of(TrainUtils.id(EXPANSION[expansionScene])));else{mc.setScreen(null);stationPos=mc.player.blockPosition().offset(2,0,0);mc.getSingleplayerServer().execute(()->{var player=mc.getSingleplayerServer().getPlayerList().getPlayer(mc.player.getUUID());var level=player.serverLevel();level.setBlock(stationPos,TrainUtils.VENDING.get().defaultBlockState(),3);var be=(dev.dylan.trainutils.UtilityEntity)level.getBlockEntity(stationPos);be.owner=player.getUUID();be.stock=10;player.getInventory().clearContent();player.getInventory().add(new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.EMERALD,5));be.open(player);});stage=31;}}
            } else if(stage==31 && ++ticks==40) {
                if(!(mc.screen instanceof UtilityScreen screen)||screen.data.security()||screen.data.stock()!=10)throw new IllegalStateException("Vending GUI missing");shot("vending-gui.png");net.neoforged.neoforge.network.PacketDistributor.sendToServer(new dev.dylan.trainutils.UtilityNetwork.Action(stationPos,0));stage=32;ticks=0;
            } else if(stage==32 && ++ticks==40) {
                if(mc.player.getInventory().countItem(net.minecraft.world.item.Items.EMERALD)!=4||mc.player.getInventory().countItem(net.minecraft.world.item.Items.BREAD)!=1)throw new IllegalStateException("Vending network purchase failed");
                if(!(mc.screen instanceof UtilityScreen screen)||screen.data.stock()!=9||screen.data.bank()!=1)throw new IllegalStateException("Vending stock did not sync");
                mc.getSingleplayerServer().execute(()->{var player=mc.getSingleplayerServer().getPlayerList().getPlayer(mc.player.getUUID());var level=player.serverLevel();level.setBlock(stationPos,TrainUtils.SECURITY.get().defaultBlockState(),2);level.setBlock(stationPos.above(),TrainUtils.SECURITY.get().defaultBlockState().setValue(dev.dylan.trainutils.UtilityBlock.HALF,net.minecraft.world.level.block.state.properties.DoubleBlockHalf.UPPER),3);var be=(dev.dylan.trainutils.UtilityEntity)level.getBlockEntity(stationPos);be.owner=player.getUUID();be.open(player);});stage=33;ticks=0;
            } else if(stage==33 && ++ticks==40) {
                if(!(mc.screen instanceof UtilityScreen screen)||!screen.data.security())throw new IllegalStateException("Security GUI missing");shot("security-gui.png");net.neoforged.neoforge.network.PacketDistributor.sendToServer(new dev.dylan.trainutils.UtilityNetwork.Configure(stationPos,"","",0,1,"minecraft:tnt,#minecraft:swords"));stage=34;ticks=0;
            } else if(stage==34 && ++ticks==40) {
                if(!(mc.screen instanceof UtilityScreen screen)||!screen.data.banned().equals("minecraft:tnt,#minecraft:swords"))throw new IllegalStateException("Security settings round-trip failed");
                mc.setScreen(null);mc.getSingleplayerServer().execute(()->{var player=mc.getSingleplayerServer().getPlayerList().getPlayer(mc.player.getUUID());player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND,new net.minecraft.world.item.ItemStack(TrainUtils.CREATIVE_WRENCH.get()));net.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(new net.neoforged.neoforge.event.ServerChatEvent(player,"Creative wrench test",net.minecraft.network.chat.Component.literal("Creative wrench test")));});stage=35;ticks=0;
            } else if(stage==35 && ++ticks==60) {
                if(StationClient.receivedAnnouncements!=1||!StationClient.lastAnnouncement.contains("Creative wrench test"))throw new IllegalStateException("Creative wrench chat payload missing");shot("creative-wrench-held.png");verifyRelocation();System.out.println("TRAINUTILS_SMOKE: vending purchase and stock sync, security settings, creative chat payload PASS");System.out.println("TRAINUTILS_SMOKE: PASS");stage=99;mc.stop();
            } else if(stage==3) {
                if(++ticks==110)shot("reader-ponder.png");
                if(ticks==500) { System.out.println("TRAINUTILS_SMOKE: reader Ponder playback completed");mc.setScreen(PonderUI.of(TrainUtils.id("turn_tenba")));stage=4;ticks=0; }
            } else if(stage==4) {
                if(++ticks==30)shot("tenba-unpowered.png");
                if(ticks==200)shot("tenba-ponder.png");
                if(ticks==760)shot("tenba-closed.png");
                if(ticks==800) { System.out.println("TRAINUTILS_SMOKE: tenba Ponder playback completed");mc.setScreen(new TrainUtilsScreen(null));stage=5;ticks=0; }
            } else if(stage==5 && ++ticks==20) {
                var s=mc.screen;
                for(int i=0;i<10;i++)s.mouseClicked(s.width/2.0,28,0);
                stage=6;ticks=0;
            } else if(stage==6 && ++ticks==30) {
                shot("secret-cat.png");var s=mc.screen;
                for(int i=0;i<5;i++)s.mouseClicked(s.width/2.0+44,110,0);
                stage=7;ticks=0;
            } else if(stage==7 && ++ticks==30) {
                shot("guess-the-block.png");var s=(TrainUtilsScreen)mc.screen;
                if(!s.gameOpen()||s.round()!=1)throw new IllegalStateException("Secret minigame did not open");
                s.mouseClicked(s.width/2.0-80,140,0);
                if(!s.answered())throw new IllegalStateException("Answer was not recorded");
                s.mouseClicked(s.width/2.0-50,190,0);
                if(s.round()!=2||s.answered())throw new IllegalStateException("Next round failed");
                s.mouseClicked(s.width/2.0+50,190,0);
                if(s.round()!=1||s.score()!=0)throw new IllegalStateException("Restart failed");
                System.out.println("TRAINUTILS_SMOKE: cat reveal, minigame answer, next and restart exercised");
                mc.setScreen(PonderUI.of(TrainUtils.id("ticket_machine")));stage=8;ticks=0;
            } else if(stage==8) {
                if(++ticks==130)shot("ticket-machine-ponder.png");
                if(ticks==460){System.out.println("TRAINUTILS_SMOKE: ticket Ponder completed");mc.setScreen(PonderUI.of(TrainUtils.id("announcement_speaker")));stage=9;ticks=0;}
            } else if(stage==9) {
                if(++ticks==230)shot("speaker-ponder.png");
                if(ticks==620){
                    System.out.println("TRAINUTILS_SMOKE: speaker Ponder completed");mc.setScreen(null);stationPos=mc.player.blockPosition().offset(2,0,0);
                    mc.getSingleplayerServer().execute(()->{
                        var player=mc.getSingleplayerServer().getPlayerList().getPlayer(mc.player.getUUID());var level=player.serverLevel();
                        level.setBlock(stationPos,TrainUtils.TICKET_MACHINE.get().defaultBlockState(),3);var be=(dev.dylan.trainutils.StationEntity)level.getBlockEntity(stationPos);be.owner=player.getUUID();
                        player.getInventory().clearContent();player.getInventory().add(new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.EMERALD,10));be.open(player);
                    });stage=10;ticks=0;
                }
            } else if(stage==10 && ++ticks==40) {
                if(!(mc.screen instanceof StationScreen screen)||!screen.data.ticket()||screen.data.value()!=5)throw new IllegalStateException("Ticket GUI/default price missing");
                shot("ticket-machine-gui.png");screen.mouseClicked(screen.width/2.0-80,screen.height/2.0+35,0);stage=11;ticks=0;
            } else if(stage==11 && ++ticks==40) {
                if(mc.player.getInventory().countItem(net.minecraft.world.item.Items.EMERALD)!=5||mc.player.getInventory().countItem(TrainUtils.STJ.get())!=1)throw new IllegalStateException("Network ticket purchase failed");
                mc.getSingleplayerServer().execute(()->{
                    var player=mc.getSingleplayerServer().getPlayerList().getPlayer(mc.player.getUUID());var level=player.serverLevel();level.setBlock(stationPos,TrainUtils.SPEAKER.get().defaultBlockState(),3);
                    var be=(dev.dylan.trainutils.StationEntity)level.getBlockEntity(stationPos);be.owner=player.getUUID();be.open(player);
                });stage=12;ticks=0;
            } else if(stage==12 && ++ticks==40) {
                if(!(mc.screen instanceof StationScreen screen)||screen.data.ticket())throw new IllegalStateException("Speaker GUI missing");
                screen.text.setValue("Smoke test platform message.");screen.value.setValue("12");screen.save();stage=13;ticks=0;
            } else if(stage==13 && ++ticks==40) {
                if(!(mc.screen instanceof StationScreen screen)||screen.data.value()!=12||!screen.data.text().equals("Smoke test platform message."))throw new IllegalStateException("Speaker settings did not round-trip");
                shot("speaker-gui.png");mc.getSingleplayerServer().execute(()->{var player=mc.getSingleplayerServer().getPlayerList().getPlayer(mc.player.getUUID());player.serverLevel().setBlock(stationPos.east(),net.minecraft.world.level.block.Blocks.REDSTONE_BLOCK.defaultBlockState(),3);});stage=14;ticks=0;
            } else if(stage==14 && ++ticks==40) {
                if(StationClient.receivedAnnouncements!=1||!StationClient.lastAnnouncement.equals("Smoke test platform message."))throw new IllegalStateException("Speaker delivery missing or duplicated");
                System.out.println("TRAINUTILS_SMOKE: ticket GUI purchase, speaker settings round-trip, and announcement payload PASS");
                System.out.println("TRAINUTILS_SMOKE: narrator engine audibility NOT VERIFIED (null audio environment)");
                mc.setScreen(PonderUI.of(TrainUtils.id("ticket_checker")));stage=20;ticks=0;
            } else if(stage==20) {
                if(++ticks==125)shot("ticket-checker-ponder.png");
                if(ticks==330)shot("ticket-checker-offhand.png");
                if(ticks==435)shot("ticket-checker-empty.png");
                if(ticks==510){System.out.println("TRAINUTILS_SMOKE: checker Ponder completed");System.out.println("TRAINUTILS_SMOKE: PASS");stage=21;mc.stop();}
            }
        } catch(Throwable t) {System.out.println("TRAINUTILS_SMOKE: FAIL");t.printStackTrace();stage=99;mc.stop();}
    }
    private static void verifyRelocation() throws Exception {
        var mc=Minecraft.getInstance();
        var bogey=new com.simibubi.create.content.trains.entity.CarriageBogey(com.simibubi.create.AllBlocks.SMALL_BOGEY.get(),false,new net.minecraft.nbt.CompoundTag());
        var carriage=new com.simibubi.create.content.trains.entity.Carriage(bogey,null,0);
        var train=new com.simibubi.create.content.trains.entity.Train(java.util.UUID.randomUUID(),mc.player.getUUID(),null,new java.util.ArrayList<>(java.util.List.of(carriage)),new java.util.ArrayList<>(),false,0);
        var entity=new com.simibubi.create.content.trains.entity.CarriageContraptionEntity(com.simibubi.create.AllEntityTypes.CARRIAGE_CONTRAPTION.get(),mc.level){@Override public com.simibubi.create.content.trains.entity.Carriage getCarriage(){return carriage;}};
        entity.setPos(mc.player.position());
        var railways=com.simibubi.create.Create.RAILWAYS.sided(mc.level);railways.trains.put(train.id,train);
        var hit=mc.hitResult;mc.hitResult=null;
        try {
            var method=com.simibubi.create.content.contraptions.ContraptionHandlerClient.class.getDeclaredMethod("handleSpecialInteractions",com.simibubi.create.content.contraptions.AbstractContraptionEntity.class,net.minecraft.world.entity.player.Player.class,net.minecraft.core.BlockPos.class,net.minecraft.core.Direction.class,net.minecraft.world.InteractionHand.class);method.setAccessible(true);
            boolean started=(boolean)method.invoke(null,entity,mc.player,net.minecraft.core.BlockPos.ZERO,net.minecraft.core.Direction.UP,net.minecraft.world.InteractionHand.MAIN_HAND);
            if(!started||!com.simibubi.create.content.trains.entity.TrainRelocator.isRelocating())throw new IllegalStateException("Creative wrench did not enter Create relocation");
            com.simibubi.create.content.trains.entity.TrainRelocator.clientTick();
            if(!com.simibubi.create.content.trains.entity.TrainRelocator.isRelocating())throw new IllegalStateException("Create rejected held creative wrench");
            mc.player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND,net.minecraft.world.item.ItemStack.EMPTY);com.simibubi.create.content.trains.entity.TrainRelocator.clientTick();
            if(com.simibubi.create.content.trains.entity.TrainRelocator.isRelocating())throw new IllegalStateException("Changing held tool failed to end relocation");
            System.out.println("TRAINUTILS_SMOKE: actual Create relocation entry, held-tool retention and cancellation PASS (fixture carriage; no full train move)");
        } finally {railways.trains.remove(train.id);mc.hitResult=hit;}
    }
    private static void shot(String name) {var mc=Minecraft.getInstance();Screenshot.grab(mc.gameDirectory,name,mc.getMainRenderTarget(),c->System.out.println("TRAINUTILS_SMOKE screenshot: "+c.getString()));}
}
