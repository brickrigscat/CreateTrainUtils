package dev.dylan.trainutils;
import java.util.*;
import com.simibubi.create.Create;
import com.simibubi.create.content.trains.station.*;
import com.simibubi.create.content.trains.entity.Train;
import net.minecraft.core.*;
import net.minecraft.nbt.*;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
public class InfoEntity extends BlockEntity {
 public UUID owner;public long entries;public final List<BlockPos> links=new ArrayList<>();public List<String> lines=new ArrayList<>(List.of("DEPARTURES","Use a Station Linker","Station/counter -> board"));private Set<UUID> inside=new HashSet<>();
 public InfoEntity(BlockPos p,BlockState s){super(NextContent.INFO_ENTITY.get(),p,s);}
 public boolean counter(){return getBlockState().is(NextContent.COUNTER.get());}
 public boolean editor(Player p){return p.hasPermissions(2)||p.getUUID().equals(owner);}
 public void changed(){setChanged();if(level!=null)level.sendBlockUpdated(worldPosition,getBlockState(),getBlockState(),3);}
 public boolean link(Player player,BlockPos source){if(!editor(player)||source.equals(worldPosition)||!level.hasChunkAt(source))return false;var target=level.getBlockEntity(source);if(!(target instanceof StationBlockEntity)&&!(target instanceof InfoEntity info&&info.counter()))return false;var layout=BoardLayout.of(this);var shared=layout.sources();if(!shared.contains(source)){if(shared.size()>=BoardLayout.MAX_LINKS)return false;shared.add(source.immutable());}for(var panel:layout.panels()){panel.links.clear();panel.links.addAll(shared);panel.changed();}layout.anchor().refresh();return true;}
 public void clearLinks(){var layout=BoardLayout.of(this);for(var panel:layout.panels()){panel.links.clear();panel.changed();}layout.anchor().refresh();}
 public static void tick(Level l,BlockPos p,BlockState s,InfoEntity be){if(be.counter()){Set<UUID> now=new HashSet<>();for(var player:l.getEntitiesOfClass(Player.class,new AABB(p).expandTowards(0,2,0),e->e.isAlive()&&!e.isSpectator())){now.add(player.getUUID());if(!be.inside.contains(player.getUUID())){be.entries=Math.min(Long.MAX_VALUE-1,be.entries)+1;be.changed();}}be.inside=now;}else if(l.getGameTime()%20==0&&BoardLayout.of(be).anchor()==be)be.refresh();}
 public static String approaching(GlobalStation station,Collection<Train> trains){Train nearest=null;double distance=Double.POSITIVE_INFINITY;for(var train:trains){if(station.id.equals(train.currentStation))return train.name.getString()+" | AT PLATFORM";if(train.navigation.destination!=null&&station.id.equals(train.navigation.destination.id)&&Double.isFinite(train.navigation.distanceToDestination)&&train.navigation.distanceToDestination>=0&&train.navigation.distanceToDestination<distance){nearest=train;distance=train.navigation.distanceToDestination;}}return nearest==null?"No approaching train":nearest.name.getString()+" | "+(long)Math.ceil(distance)+" blocks";}
 public void refresh(){if(level==null||level.isClientSide||counter())return;var layout=BoardLayout.of(this);if(layout.anchor()!=this){layout.anchor().refresh();return;}var shared=layout.sources();List<String> next=new ArrayList<>();next.add("DEPARTURES / ENTRIES");for(var p:shared){if(!level.hasChunkAt(p)){next.add("Link unloaded: "+p.toShortString());continue;}var target=level.getBlockEntity(p);if(target instanceof StationBlockEntity station){var global=station.getStation();if(global==null){next.add("Station not connected");continue;}var result=StationApproach.scan(global,Create.RAILWAYS.sided(level).trains.values());next.add(global.name+":");if(result.arrivals().isEmpty())next.add("No trains behind station");else for(var train:result.arrivals())next.add(train.line());if(result.limited())next.add("Rail scan limit reached");}else if(target instanceof InfoEntity info&&info.counter())next.add("Counter "+p.toShortString()+": "+info.entries+" entries");else next.add("Missing link: "+p.toShortString());}if(shared.isEmpty()){next.add("Use a Station Linker");next.add("Station/counter -> board");}for(var panel:layout.panels()){boolean update=!panel.links.equals(shared)||!panel.lines.equals(next);panel.links.clear();panel.links.addAll(shared);panel.lines=new ArrayList<>(next);if(update)panel.changed();}}
 @Override protected void saveAdditional(CompoundTag t,HolderLookup.Provider r){super.saveAdditional(t,r);if(owner!=null)t.putUUID("Owner",owner);t.putLong("Entries",entries);t.putLongArray("Links",links.stream().mapToLong(BlockPos::asLong).toArray());ListTag list=new ListTag();for(String line:lines)list.add(StringTag.valueOf(line));t.put("Lines",list);}
 @Override protected void loadAdditional(CompoundTag t,HolderLookup.Provider r){super.loadAdditional(t,r);owner=t.hasUUID("Owner")?t.getUUID("Owner"):null;entries=Math.max(0,t.getLong("Entries"));links.clear();for(long p:t.getLongArray("Links")){if(links.size()==BoardLayout.MAX_LINKS)break;links.add(BlockPos.of(p));}lines=new ArrayList<>();for(Tag line:t.getList("Lines",Tag.TAG_STRING))lines.add(line.getAsString());inside.clear();}
 @Override public CompoundTag getUpdateTag(HolderLookup.Provider r){return saveWithoutMetadata(r);}
 @Override public ClientboundBlockEntityDataPacket getUpdatePacket(){return ClientboundBlockEntityDataPacket.create(this);}
}
