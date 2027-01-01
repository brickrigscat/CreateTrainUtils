package dev.dylan.trainutils.client;
import java.util.*;
import dev.dylan.trainutils.*;
import net.minecraft.client.*;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.core.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.*;
import net.minecraft.world.item.*;
import net.minecraft.world.level.*;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.createmod.ponder.foundation.*;
import net.createmod.ponder.foundation.ui.PonderUI;
import net.neoforged.neoforge.client.event.ClientTickEvent;
public class NextSmoke {
 private static int stage,ticks,index;private static List<PonderScene> scenes;private static BlockPos pos;private static int received;
 private static class SingleScene extends PonderUI {SingleScene(PonderScene s){super(List.of(s));}}
 public static void tick(ClientTickEvent.Post e){var mc=Minecraft.getInstance();try{
  if(stage==0&&mc.getOverlay()==null&&mc.screen!=null&&!(mc.screen instanceof TitleScreen)){mc.options.onboardingAccessibilityFinished();mc.setScreen(new TitleScreen());}
  if(stage==0&&mc.getOverlay()==null&&mc.screen instanceof TitleScreen){stage=1;mc.createWorldOpenFlows().createFreshLevel("TrainUtilsNext_"+System.currentTimeMillis(),new LevelSettings("Train Utils 1.3 QA",GameType.CREATIVE,false,net.minecraft.world.Difficulty.PEACEFUL,true,new GameRules(),WorldDataConfiguration.DEFAULT),new WorldOptions(13,false,false),r->r.registryOrThrow(Registries.WORLD_PRESET).getHolderOrThrow(WorldPresets.FLAT).value().createWorldDimensions(),mc.screen);}
  else if(stage==1&&mc.level!=null&&mc.player!=null){stage=2;ticks=0;mc.setScreen(null);}
  else if(stage==2&&++ticks==50){if(Boolean.getBoolean("trainutils.smokeArt")){mc.setScreen(new ArtPreview());stage=80;ticks=0;return;}Map<String,PonderScene> unique=new LinkedHashMap<>();for(String id:List.of("departure_board","luggage_trolley","coconut","coconut_sapling","coconut_leaves","coconut_juice","passenger_counter","lost_and_found","lost_and_found_pole","megaphone","banana","station_linker")){var list=PonderIndex.getSceneAccess().compile(TrainUtils.id(id));int expected=List.of("departure_board","luggage_trolley","coconut","coconut_sapling","coconut_leaves","coconut_juice").contains(id)?5:1;if(list.size()!=expected)throw new IllegalStateException(id+" expected "+expected+" pages, got "+list.size());for(var s:list)unique.putIfAbsent(s.getId().toString(),s);}scenes=new ArrayList<>(unique.values());if(Boolean.getBoolean("trainutils.smokeNextVisual"))scenes.removeIf(scene->!List.of("board_1","board_3","coconut_1","coconut_2","coconut_3","trolley_1").contains(scene.getId().getPath()));System.out.println("TRAINUTILS_NEXT: "+scenes.size()+" unique pages compiled; five-page groups verified");mc.setScreen(new SingleScene(scenes.get(0)));stage=3;ticks=0;}
  else if(stage==3){ticks++;var ui=(PonderUI)mc.screen;ui.setComfyReadingEnabled(false);for(int i=0;i<3;i++)ui.getActiveScene().tick();if(ticks==30)shot("next-"+scenes.get(index).getId().getPath()+".png");if(ticks>35&&ui.getActiveScene().isFinished()||ticks==170){if(!ui.getActiveScene().isFinished())throw new IllegalStateException("Scene did not finish "+scenes.get(index).getId());System.out.println("TRAINUTILS_NEXT: playback PASS "+scenes.get(index).getId());if(++index<scenes.size()){mc.setScreen(new SingleScene(scenes.get(index)));ticks=0;}else{mc.setScreen(null);stage=40;ticks=0;pos=mc.player.blockPosition().offset(2,0,0);mc.getSingleplayerServer().execute(()->{var p=mc.getSingleplayerServer().getPlayerList().getPlayer(mc.player.getUUID());p.getInventory().clearContent();var trolley=new ItemStack(NextContent.TROLLEY.get());p.setItemInHand(InteractionHand.MAIN_HAND,trolley);p.getInventory().setItem(9,new ItemStack(Items.DIAMOND,12));});}}}
  else if(stage==80&&++ticks==60){shot("item-art-1.3.1.png");System.out.println("TRAINUTILS_ART: six inventory models rendered PASS");stage=81;ticks=0;}
  else if(stage==81&&++ticks==30){stage=99;mc.stop();}
  else if(stage==40&&++ticks==40){int id=mc.player.inventoryMenu.containerId;mc.gameMode.handleInventoryMouseClick(id,9,0,net.minecraft.world.inventory.ClickType.PICKUP,mc.player);mc.gameMode.handleInventoryMouseClick(id,36,0,net.minecraft.world.inventory.ClickType.PICKUP,mc.player);stage=41;ticks=0;}
  else if(stage==41&&++ticks==35){if(!mc.player.inventoryMenu.getCarried().isEmpty()||TrolleyItem.contents(mc.player.getMainHandItem()).get(0).getCount()!=12)throw new IllegalStateException("Real inventory cursor insertion failed");mc.gameMode.handleInventoryMouseClick(mc.player.inventoryMenu.containerId,36,1,net.minecraft.world.inventory.ClickType.PICKUP,mc.player);stage=4;ticks=0;}
  else if(stage==4&&++ticks==40){if(!(mc.player.containerMenu instanceof net.minecraft.world.inventory.ChestMenu menu)||menu.getRowCount()!=6||menu.getSlot(0).getItem().getCount()!=12)throw new IllegalStateException("Trolley 54-slot GUI/contents missing");shot("next-trolley-gui.png");mc.gameMode.handleInventoryMouseClick(menu.containerId,0,0,net.minecraft.world.inventory.ClickType.QUICK_MOVE,mc.player);stage=5;ticks=0;}
  else if(stage==5&&++ticks==30){if(mc.player.getInventory().countItem(Items.DIAMOND)!=12)throw new IllegalStateException("Network luggage withdrawal failed");mc.player.closeContainer();stage=6;ticks=0;mc.getSingleplayerServer().execute(()->{var p=mc.getSingleplayerServer().getPlayerList().getPlayer(mc.player.getUUID());TrolleyItem.insert(p.getMainHandItem(),new ItemStack(Items.EMERALD,17));TrolleyItem.open(p,p.getMainHandItem());});}
  else if(stage==6&&++ticks==35){if(mc.player.containerMenu.getSlot(0).getItem().getCount()!=17||!mc.player.containerMenu.getSlot(0).getItem().is(Items.EMERALD))throw new IllegalStateException("Trolley saved/reopened contents failed");mc.player.closeContainer();stage=7;ticks=0;mc.getSingleplayerServer().execute(()->{var p=mc.getSingleplayerServer().getPlayerList().getPlayer(mc.player.getUUID());p.serverLevel().setBlock(pos,NextContent.LOST.get().defaultBlockState(),3);var be=(LostBoxEntity)p.serverLevel().getBlockEntity(pos);be.setItem(0,new ItemStack(Items.BREAD,4));p.openMenu(be);});}
  else if(stage==7&&++ticks==35){if(!(mc.player.containerMenu instanceof net.minecraft.world.inventory.ChestMenu menu)||menu.getRowCount()!=3)throw new IllegalStateException("Lost box GUI missing");shot("next-lost-box-gui.png");mc.player.closeContainer();stage=8;ticks=0;received=StationClient.receivedAnnouncements;mc.getSingleplayerServer().execute(()->{var p=mc.getSingleplayerServer().getPlayerList().getPlayer(mc.player.getUUID());p.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(NextContent.MEGAPHONE.get()));net.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(new net.neoforged.neoforge.event.ServerChatEvent(p,"Megaphone test",net.minecraft.network.chat.Component.literal("Megaphone test")));p.addEffect(new net.minecraft.world.effect.MobEffectInstance(NextContent.FULL,72000));});}
  else if(stage==8&&++ticks==40){if(StationClient.receivedAnnouncements!=received+1||!StationClient.lastAnnouncement.contains("Megaphone test"))throw new IllegalStateException("Megaphone payload missing");if(!mc.player.hasEffect(NextContent.FULL))throw new IllegalStateException("Effect failed to sync");mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT);mc.getSingleplayerServer().execute(()->{var p=mc.getSingleplayerServer().getPlayerList().getPlayer(mc.player.getUUID());p.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(NextContent.TROLLEY.get()));});stage=9;ticks=0;}
  else if(stage==9&&++ticks==40){shot("next-fullness-trolley.png");System.out.println("TRAINUTILS_NEXT: trolley menu, withdrawal, reopening, lost box, megaphone payload and effect sync PASS");System.out.println("TRAINUTILS_NEXT: PASS");stage=99;mc.stop();}
 }catch(Throwable t){System.out.println("TRAINUTILS_NEXT: FAIL");t.printStackTrace();stage=99;mc.stop();}}
 private static class ArtPreview extends net.minecraft.client.gui.screens.Screen {
  ArtPreview(){super(net.minecraft.network.chat.Component.literal("Train Utils 1.3.1"));}
  @Override public void render(net.minecraft.client.gui.GuiGraphics g,int mx,int my,float dt){
   g.fill(0,0,width,height,0xff25292e);
   g.drawCenteredString(font,"Create: Train Utils 1.3.1",width/2,25,0xffffff);
   String[] ids={"station_linker","megaphone","banana","coconut","coconut_juice","coconut_sapling"};
   for(int i=0;i<ids.length;i++){
    var item=net.minecraft.core.registries.BuiltInRegistries.ITEM.get(TrainUtils.id(ids[i]));
    int x=width/2-125+(i%3)*100,y=60+(i/3)*85;
    g.pose().pushPose();g.pose().translate(x,y,0);g.pose().scale(3,3,1);g.renderItem(new ItemStack(item),0,0);g.pose().popPose();
    g.drawCenteredString(font,item.getDescription(),x+24,y+52,0xeeeeee);
   }
  }
 }
 private static void shot(String name){var mc=Minecraft.getInstance();Screenshot.grab(mc.gameDirectory,name,mc.getMainRenderTarget(),c->System.out.println("TRAINUTILS_NEXT screenshot "+c.getString()));}
}
