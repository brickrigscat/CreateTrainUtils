package dev.dylan.trainutils;
import java.util.*;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import net.minecraft.core.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.phys.*;
public class MachineEntity extends KineticBlockEntity {
 public float angle,previousAngle,progress; public int height=1,arm=2,juice; public ItemStack stored=ItemStack.EMPTY; public boolean resizing; private int doorTicks;private final Set<UUID> inside=new HashSet<>();
 public MachineEntity(BlockPos p,BlockState s){super(MachineContent.ENTITY.get(),p,s);}
 public int kind(){return ((MachineBlock)getBlockState().getBlock()).kind;}
 @Override public float calculateStressApplied(){return lastStressApplied=kind()==2?0:2;}
 @Override public void tick(){super.tick();previousAngle=angle;if(level==null)return;
  if(level.isClientSide){if(kind()==0)angle=(angle+getSpeed()*.3f)%360;if(kind()==3)angle=Mth.clamp(angle+getSpeed()*.025f,0,90);if(kind()==4&&getBlockState().getValue(MachineBlock.OPEN)&&(doorTicks>0||getSpeed()!=0)){angle=(angle+(getSpeed()==0?4.5f:getSpeed()*.3f))%360;if(doorTicks>0)doorTicks--;}if(kind()==2&&progress>0)progress--;return;}
  float rpm=getSpeed();
  if(kind()==0){angle=(angle+rpm*.3f)%360;if(Math.abs(rpm)>0){var column=new AABB(worldPosition).expandTowards(0,-4,0);for(var e:level.getEntities((net.minecraft.world.entity.Entity)null,column,e->e instanceof Player||e instanceof ItemEntity)){if(e instanceof Player p&&(p.isSpectator()||p.getAbilities().flying))continue;boolean blocked=false;for(int y=worldPosition.getY()-1;y>e.getY();y--)if(!level.getBlockState(new BlockPos(worldPosition.getX(),y,worldPosition.getZ())).getCollisionShape(level,new BlockPos(worldPosition.getX(),y,worldPosition.getZ())).isEmpty()){blocked=true;break;}if(!blocked){e.push(0,-Math.min(.10,Math.abs(rpm)/1280),0);e.hurtMarked=true;}}}}
  if(kind()==1&&!stored.isEmpty()&&rpm!=0){progress+=Math.abs(rpm)/32f;if(progress>=80){stored=ItemStack.EMPTY;progress=0;Block.popResource(level,worldPosition.relative(getBlockState().getValue(MachineBlock.FACING)),new ItemStack(MachineContent.FLESH.get(),2));level.playSound(null,worldPosition,net.minecraft.sounds.SoundEvents.WOOD_BREAK,net.minecraft.sounds.SoundSource.BLOCKS,1,.7f);sync();}else if(level.getGameTime()%5==0)sync();}
  if(kind()==3){float next=Mth.clamp(angle+rpm*.025f,0,90);if(next!=angle){angle=next;setChanged();if(level.getGameTime()%2==0||angle==0||angle==90)sendData();}setOpen(angle>=89.9f);}
  if(kind()==4){var players=level.getEntitiesOfClass(Player.class,new AABB(worldPosition).inflate(.35,0,.35).expandTowards(0,1,0),p->!p.isSpectator());Set<UUID> now=new HashSet<>();for(var p:players){now.add(p.getUUID());if(!inside.contains(p.getUUID())&&doorTicks==0)doorTicks=20;}inside.clear();inside.addAll(now);if(rpm!=0)doorTicks=2;if(doorTicks>0){doorTicks--;angle=(angle+(rpm==0?4.5f:rpm*.3f))%360;setOpen(true);sync();}else if(players.isEmpty()&&getBlockState().getValue(MachineBlock.OPEN)){angle=Math.round(angle/90)*90;setOpen(false);sync();}}
 }
 public void setOpen(boolean open){var s=getBlockState();if(s.getValue(MachineBlock.OPEN)==open)return;level.setBlock(worldPosition,s.setValue(MachineBlock.OPEN,open),3);if(kind()==4&&level.getBlockState(worldPosition.above()).is(s.getBlock()))level.setBlock(worldPosition.above(),s.setValue(MachineBlock.OPEN,open).setValue(MachineBlock.HALF,DoubleBlockHalf.UPPER),3);}
 public void sync(){setChanged();sendData();}
 public void interact(Player p,InteractionHand hand){var held=p.getItemInHand(hand);if(kind()==3&&held.is(com.simibubi.create.AllItems.WRENCH.get())){if(p.isShiftKeyDown())arm=arm%4+1;else if(!resize(height%8+1)){p.displayClientMessage(Component.literal("Clear space above before extending the signal."),true);return;}sync();p.displayClientMessage(Component.literal("Height: "+height+" blocks | Arm: "+arm+" blocks. Sneak-wrench changes arm."),true);return;}
  if(kind()==1){if(held.is(NextContent.COCONUT.get())&&stored.isEmpty()){stored=new ItemStack(NextContent.COCONUT.get());if(!p.isCreative())held.shrink(1);sync();}else p.displayClientMessage(Component.literal(stored.isEmpty()?"Insert a coconut, then connect a shaft at the back.":"Coconut loaded: supply rotation to crack it."),true);return;}
  if(kind()==2){if(held.is(NextContent.JUICE.get())&&juice<16){juice++;if(!p.isCreative()){held.shrink(1);give(p,new ItemStack(Items.GLASS_BOTTLE));}sync();}else if(held.is(Items.GLASS_BOTTLE)&&juice>0){juice--;if(!p.isCreative())held.shrink(1);give(p,new ItemStack(NextContent.JUICE.get()));progress=10;sync();level.playSound(null,worldPosition,net.minecraft.sounds.SoundEvents.BOTTLE_FILL,net.minecraft.sounds.SoundSource.BLOCKS,1,1);}else p.displayClientMessage(Component.literal("Juice: "+juice+" / 16. Load coconut juice; use an empty bottle to pour."),true);return;}
  if(kind()==4){doorTicks=20;setOpen(true);sync();return;}
  p.displayClientMessage(Component.literal("Platform fan: connect a vertical shaft above. More RPM spins faster."),true);
 }
 public static void give(Player p,ItemStack s){if(!p.getInventory().add(s))p.drop(s,false);}
 public boolean resize(int n){if(level==null||n<1||n>8||worldPosition.getY()+n>level.getMaxBuildHeight())return false;for(int i=1;i<n;i++){var pos=worldPosition.above(i);var s=level.getBlockState(pos);if(!s.isAir()&&!(s.is(MachineContent.MAST.get())&&s.getValue(SignalMastBlock.OFFSET)==i))return false;}resizing=true;for(int i=1;i<height;i++)if(level.getBlockState(worldPosition.above(i)).is(MachineContent.MAST.get()))level.removeBlock(worldPosition.above(i),false);height=n;for(int i=1;i<n;i++)level.setBlock(worldPosition.above(i),MachineContent.MAST.get().defaultBlockState().setValue(SignalMastBlock.OFFSET,i),3);resizing=false;sync();return true;}
 public void clearMast(){resizing=true;for(int i=1;i<height;i++)if(level.getBlockState(worldPosition.above(i)).is(MachineContent.MAST.get()))level.removeBlock(worldPosition.above(i),false);resizing=false;}
 public void dropStored(){if(level==null||level.isClientSide)return;if(!stored.isEmpty())Block.popResource(level,worldPosition,stored);for(int i=0;i<juice;i++)Block.popResource(level,worldPosition,new ItemStack(NextContent.JUICE.get()));stored=ItemStack.EMPTY;juice=0;}
 @Override protected void write(CompoundTag t,HolderLookup.Provider r,boolean packet){super.write(t,r,packet);t.putFloat("ArmAngle",angle);t.putFloat("Progress",progress);t.putInt("Height",height);t.putInt("ArmLength",arm);t.putInt("Juice",juice);t.putInt("DoorTicks",doorTicks);if(!stored.isEmpty())t.put("Stored",stored.save(r));}
 @Override protected void read(CompoundTag t,HolderLookup.Provider r,boolean packet){super.read(t,r,packet);angle=t.getFloat("ArmAngle");previousAngle=angle;progress=t.getFloat("Progress");height=Mth.clamp(t.getInt("Height"),1,8);arm=Mth.clamp(t.getInt("ArmLength"),1,4);juice=Mth.clamp(t.getInt("Juice"),0,16);doorTicks=Mth.clamp(t.getInt("DoorTicks"),0,20);stored=t.contains("Stored")?ItemStack.parseOptional(r,t.getCompound("Stored")):ItemStack.EMPTY;}
 @Override public AABB getRenderBoundingBox(){return new AABB(worldPosition).inflate(5).expandTowards(0,8,0);}
}
