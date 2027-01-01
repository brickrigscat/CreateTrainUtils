package dev.dylan.trainutils;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.ServerChatEvent;
import net.neoforged.neoforge.network.PacketDistributor;
public final class NextEvents {
 public static void coconutEaten(Player p){int eaten=p.getPersistentData().getInt("TrainUtilsCoconuts")+1;if(eaten>=20){eaten=0;p.addEffect(new MobEffectInstance(NextContent.FULL,72000));}p.getPersistentData().putInt("TrainUtilsCoconuts",eaten);}
 public static void eat(LivingEntityUseItemEvent.Finish e){if(e.getEntity() instanceof Player p&&!p.level().isClientSide&&e.getItem().is(NextContent.COCONUT.get()))coconutEaten(p);}
 public static void link(PlayerInteractEvent.RightClickBlock e){if(!e.getItemStack().is(NextContent.LINKER.get()))return;var c=new net.minecraft.world.item.context.UseOnContext(e.getEntity(),e.getHand(),e.getHitVec());e.setCancellationResult(NextContent.LINKER.get().useOn(c));e.setCanceled(true);}
 public static void chat(ServerChatEvent e){if(e.isCanceled()||!e.getPlayer().getMainHandItem().is(NextContent.MEGAPHONE.get()))return;var p=e.getPlayer();int radius=MegaphoneItem.radius(p.getMainHandItem());String message=e.getMessage().getString();if(message.length()>240)message=message.substring(0,240);for(var target:p.serverLevel().players())if(target.distanceToSqr(p)<=radius*radius)PacketDistributor.sendToPlayer(target,new StationNetwork.Speak(message));}
}
