package dev.dylan.trainutils;
import java.util.*;
import net.minecraft.core.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.phys.*;
import net.neoforged.neoforge.network.PacketDistributor;
public class UtilityEntity extends BlockEntity {
 public UUID owner;
 public String product="minecraft:bread",currency="minecraft:emerald",banned="#minecraft:swords";
 public int price=1,quantity=1,stock,bank;
 public long pulseUntil;
 private Set<UUID> inside=new HashSet<>();
 public UtilityEntity(BlockPos p,BlockState s){super(TrainUtils.UTILITY_ENTITY.get(),p,s);}
 public boolean security(){return getBlockState().is(TrainUtils.SECURITY.get());}
 public boolean nearby(Player p){return level==p.level()&&!p.isSpectator()&&p.distanceToSqr(Vec3.atCenterOf(worldPosition))<=64;}
 public boolean editor(Player p){return p.hasPermissions(2)||p.getUUID().equals(owner);}
 public void changed(){setChanged();if(level!=null)level.sendBlockUpdated(worldPosition,getBlockState(),getBlockState(),3);}
 public void open(ServerPlayer p){PacketDistributor.sendToPlayer(p,new UtilityNetwork.Open(worldPosition,security(),editor(p),product,currency,price,quantity,banned,stock,bank));}
 public static boolean validItem(String name){var id=ResourceLocation.tryParse(name);return id!=null&&BuiltInRegistries.ITEM.containsKey(id)&&BuiltInRegistries.ITEM.get(id)!=Items.AIR;}
 public static boolean validBans(String list){if(list.length()>1024)return false;if(list.isBlank())return true;var tokens=list.split(",",-1);if(tokens.length>32)return false;for(var t:tokens){t=t.trim();if(t.startsWith("#")){if(ResourceLocation.tryParse(t.substring(1))==null)return false;}else if(!validItem(t))return false;}return true;}
 public boolean configure(Player p,String prod,String money,int cost,int amount,String bans){if(!nearby(p)||!editor(p))return false;if(security()){if(!validBans(bans))return false;banned=bans;}else{if(!validItem(prod)||!validItem(money)||cost<0||cost>64||amount<1||amount>64)return false;if((stock>0&&!prod.equals(product))||(bank>0&&!money.equals(currency)))return false;product=prod;currency=money;price=cost;quantity=amount;}changed();return true;}
 public boolean forbidden(Player p){for(int i=0;i<p.getInventory().getContainerSize();i++){var s=p.getInventory().getItem(i);if(s.isEmpty())continue;for(String token:banned.split(",")){token=token.trim();if(token.isEmpty())continue;if(token.startsWith("#")){var id=ResourceLocation.tryParse(token.substring(1));if(id!=null&&s.is(TagKey.create(net.minecraft.core.registries.Registries.ITEM,id)))return true;}else if(BuiltInRegistries.ITEM.getKey(s.getItem()).toString().equals(token))return true;}}return false;}
 public static void tick(Level l,BlockPos p,BlockState s,UtilityEntity be){if(!be.security())return;Set<UUID> now=new HashSet<>();for(Player player:l.getEntitiesOfClass(Player.class,new AABB(p).expandTowards(0,1,0),e->e.isAlive()&&!e.isSpectator())){if(be.forbidden(player)){now.add(player.getUUID());if(!be.inside.contains(player.getUUID())){be.pulseUntil=l.getGameTime()+20;be.setChanged();}}}be.inside=now;boolean on=l.getGameTime()<be.pulseUntil;for(BlockPos part:new BlockPos[]{p,p.above()}){var state=l.getBlockState(part);if(state.is(TrainUtils.SECURITY.get())&&state.getValue(UtilityBlock.POWERED)!=on){l.setBlock(part,state.setValue(UtilityBlock.POWERED,on),3);l.updateNeighborsAt(part,state.getBlock());}}}
 public boolean action(Player p,int action){if(security()||!nearby(p))return false;Item goods=BuiltInRegistries.ITEM.get(ResourceLocation.parse(product)),money=BuiltInRegistries.ITEM.get(ResourceLocation.parse(currency));
  if(action==0){if(stock<quantity||bank+price>4096||p.getInventory().countItem(money)<price)return false;int left=price;for(int i=0;i<p.getInventory().getContainerSize()&&left>0;i++){var s=p.getInventory().getItem(i);if(s.is(money)){int n=Math.min(left,s.getCount());s.shrink(n);left-=n;}}stock-=quantity;bank+=price;give(p,goods,quantity);}
  else if(!editor(p))return false;
  else if(action==1){var held=p.getMainHandItem();if(!held.is(goods)||stock>=4096)return false;int n=Math.min(held.getCount(),4096-stock);stock+=n;held.shrink(n);}
  else if(action==2){give(p,money,bank);bank=0;}
  else if(action==3){give(p,goods,stock);stock=0;}
  else return false;changed();p.getInventory().setChanged();return true;
 }
 private static void give(Player p,Item item,int n){while(n>0){int count=Math.min(n,item.getDefaultMaxStackSize());var s=new ItemStack(item,count);if(!p.getInventory().add(s))p.drop(s,false);n-=count;}}
 public void dropContents(){if(security()||level==null)return;for(var entry:Map.of(product,stock).entrySet())drop(entry.getKey(),entry.getValue());drop(currency,bank);stock=bank=0;}
 private void drop(String id,int n){var item=BuiltInRegistries.ITEM.get(ResourceLocation.parse(id));while(n>0){int amount=Math.min(n,item.getDefaultMaxStackSize());Block.popResource(level,worldPosition,new ItemStack(item,amount));n-=amount;}}
 @Override protected void saveAdditional(CompoundTag t,HolderLookup.Provider r){super.saveAdditional(t,r);if(owner!=null)t.putUUID("Owner",owner);t.putString("Product",product);t.putString("Currency",currency);t.putString("Banned",banned);t.putInt("Price",price);t.putInt("Quantity",quantity);t.putInt("Stock",stock);t.putInt("Bank",bank);t.putLong("PulseUntil",pulseUntil);}
 @Override protected void loadAdditional(CompoundTag t,HolderLookup.Provider r){super.loadAdditional(t,r);owner=t.hasUUID("Owner")?t.getUUID("Owner"):null;if(validItem(t.getString("Product")))product=t.getString("Product");if(validItem(t.getString("Currency")))currency=t.getString("Currency");if(t.contains("Banned")&&validBans(t.getString("Banned")))banned=t.getString("Banned");price=t.contains("Price")?Math.clamp(t.getInt("Price"),0,64):1;quantity=Math.clamp(t.getInt("Quantity"),1,64);stock=Math.clamp(t.getInt("Stock"),0,4096);bank=Math.clamp(t.getInt("Bank"),0,4096);pulseUntil=t.getLong("PulseUntil");}
 @Override public CompoundTag getUpdateTag(HolderLookup.Provider r){return saveWithoutMetadata(r);}
 @Override public ClientboundBlockEntityDataPacket getUpdatePacket(){return ClientboundBlockEntityDataPacket.create(this);}
}
