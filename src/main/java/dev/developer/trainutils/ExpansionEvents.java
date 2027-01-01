package dev.dylan.trainutils;
import net.minecraft.core.*;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.animal.*;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.*;
import net.neoforged.neoforge.event.tick.*;
import net.neoforged.neoforge.event.entity.player.*;
import net.neoforged.neoforge.event.ServerChatEvent;
import net.neoforged.neoforge.network.PacketDistributor;
public final class ExpansionEvents {
 public static boolean holding(Player p,Item item){return p.getMainHandItem().is(item)||p.getOffhandItem().is(item);}
 public static boolean creativeWrench(Player p){return p.getAbilities().instabuild&&p.getMainHandItem().is(TrainUtils.CREATIVE_WRENCH.get());}
 public static void playerTick(PlayerTickEvent.Post e){var p=e.getEntity();if(p.level().isClientSide||p.isSpectator()||p.tickCount%5!=0)return;boolean grass=holding(p,TrainUtils.GRASS_CUTTER.get()),vacuum=holding(p,TrainUtils.VACUUM.get());if(grass||vacuum)clean(p,grass,vacuum);}
 public static void clean(Player p,boolean grass,boolean vacuum){if(!(p.level() instanceof ServerLevel level))return;
  if(grass)for(var pos:BlockPos.betweenClosed(p.blockPosition().offset(-5,-5,-5),p.blockPosition().offset(5,5,5))){if(Vec3.atCenterOf(pos).distanceToSqr(p.position())>25)continue;var s=level.getBlockState(pos);if(s.is(Blocks.SHORT_GRASS)||s.is(Blocks.TALL_GRASS))level.destroyBlock(pos,false);}
  if(vacuum)for(var item:level.getEntitiesOfClass(ItemEntity.class,p.getBoundingBox().inflate(5),i->i.distanceToSqr(p)<=25))item.discard();
 }
 public static void chat(ServerChatEvent e){if(e.isCanceled()||!creativeWrench(e.getPlayer()))return;String text=e.getMessage().getString();if(text.length()>240)text=text.substring(0,240);PacketDistributor.sendToAllPlayers(new StationNetwork.Speak(text));}
 public static void interact(PlayerInteractEvent.EntityInteract e){var p=e.getEntity();var stack=e.getItemStack();
  if(e.getTarget() instanceof Cat cat&&stack.is(TrainUtils.CREATIVE_WRENCH.get())&&p.getAbilities().instabuild){if(!p.level().isClientSide){startDance(cat);}e.setCancellationResult(net.minecraft.world.InteractionResult.sidedSuccess(p.level().isClientSide));e.setCanceled(true);}
  else if(e.getTarget() instanceof Wolf wolf&&stack.is(TrainUtils.LIGHT_ITEM.get())){if(!p.level().isClientSide)wolfToCat(p,wolf,stack);e.setCancellationResult(net.minecraft.world.InteractionResult.sidedSuccess(p.level().isClientSide));e.setCanceled(true);}
 }
 public static Cat wolfToCat(Player p,Wolf wolf,ItemStack stack){if(!(p.level() instanceof ServerLevel level))return null;Cat cat=EntityType.CAT.create(level);if(cat==null)return null;cat.moveTo(wolf.getX(),wolf.getY(),wolf.getZ(),wolf.getYRot(),wolf.getXRot());cat.setTame(wolf.isTame(),true);cat.setOwnerUUID(wolf.getOwnerUUID());cat.setOrderedToSit(wolf.isOrderedToSit());cat.setAge(wolf.getAge());cat.setCustomName(wolf.getCustomName());cat.setCustomNameVisible(wolf.isCustomNameVisible());cat.setHealth(cat.getMaxHealth()*wolf.getHealth()/wolf.getMaxHealth());var conversionTag=new net.minecraft.nbt.CompoundTag();cat.saveWithoutId(conversionTag);conversionTag.putByte("CollarColor",(byte)wolf.getCollarColor().getId());cat.load(conversionTag);cat.setPersistenceRequired();if(!level.addFreshEntity(cat))return null;for(var slot:EquipmentSlot.values()){var gear=wolf.getItemBySlot(slot);if(!gear.isEmpty())wolf.spawnAtLocation(gear.copy());}wolf.discard();if(!p.isCreative())stack.shrink(1);level.sendParticles(ParticleTypes.HEART,cat.getX(),cat.getY()+.7,cat.getZ(),10,.3,.3,.3,0);return cat;}
 public static void startDance(Cat cat){var t=cat.getPersistentData();if(!t.contains("TrainUtilsDanceUntil")){t.putBoolean("DanceNoAI",cat.isNoAi());t.putBoolean("DanceNoGravity",cat.isNoGravity());}t.putLong("TrainUtilsDanceUntil",cat.level().getGameTime()+200);cat.setNoAi(true);cat.setNoGravity(true);}
 public static void livingTick(EntityTickEvent.Post e){if(!(e.getEntity() instanceof Cat cat)||cat.level().isClientSide)return;long end=cat.getPersistentData().getLong("TrainUtilsDanceUntil");if(end==0)return;if(cat.level().getGameTime()>=end){cat.setNoGravity(cat.getPersistentData().getBoolean("DanceNoGravity"));cat.setNoAi(cat.getPersistentData().getBoolean("DanceNoAI"));cat.setDeltaMovement(Vec3.ZERO);cat.getPersistentData().remove("TrainUtilsDanceUntil");return;}float angle=(cat.tickCount*24)%360;cat.setYRot(angle);cat.setYHeadRot(angle);cat.yBodyRot=angle;cat.setDeltaMovement(0,Math.sin(cat.tickCount*.6)*.045,0);cat.hasImpulse=true;if(cat.tickCount%10==0)((ServerLevel)cat.level()).sendParticles(ParticleTypes.NOTE,cat.getX(),cat.getY()+1,cat.getZ(),1,.2,.1,.2,0);}
}
