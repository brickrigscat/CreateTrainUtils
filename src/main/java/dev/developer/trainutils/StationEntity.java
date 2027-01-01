package dev.dylan.trainutils;

import java.util.UUID;
import net.minecraft.core.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;

public class StationEntity extends BlockEntity {
    public UUID owner;
    public String message="The next train is arriving. Please stand back.";
    public int range=16, price=5;
    public String currency="minecraft:emerald";
    public long lastAnnouncement=-100;
    public StationEntity(BlockPos p,BlockState s) {super(TrainUtils.STATION_ENTITY.get(),p,s);}
    public boolean isTicket() {return getBlockState().is(TrainUtils.TICKET_MACHINE.get());}
    public boolean canEdit(Player p) {return (owner!=null&&owner.equals(p.getUUID()))||p.hasPermissions(2);}
    public boolean nearby(Player p) {return level!=null&&p.level()==level&&p.distanceToSqr(Vec3.atCenterOf(worldPosition))<=64&&!p.isSpectator();}
    public void changed() {setChanged();if(level!=null)level.sendBlockUpdated(worldPosition,getBlockState(),getBlockState(),3);}
    public void open(ServerPlayer p) {
        PacketDistributor.sendToPlayer(p,new StationNetwork.Open(worldPosition,isTicket(),canEdit(p),message,isTicket()?price:range,currency));
    }
    public boolean configure(Player p,String text,int value,String item) {
        if(!nearby(p)||!canEdit(p))return false;
        if(isTicket()) {
            var id=ResourceLocation.tryParse(item);
            if(value<0||value>64||id==null||!BuiltInRegistries.ITEM.containsKey(id)||BuiltInRegistries.ITEM.get(id)==Items.AIR)return false;
            currency=id.toString();price=value;
        } else {
            if(value<1||value>128||text.isBlank()||text.length()>240||text.chars().anyMatch(c->Character.isISOControl(c)||c==167))return false;
            message=text.strip();range=value;
        }
        changed();return true;
    }
    public boolean purchase(Player p) {
        if(!isTicket()||!nearby(p)||level.isClientSide)return false;
        Item payment=BuiltInRegistries.ITEM.get(ResourceLocation.parse(currency));int count=0;
        for(var stack:p.getInventory().items)if(stack.is(payment))count+=stack.getCount();
        if(count<price) {p.displayClientMessage(Component.literal("Need "+price+" "+payment.getDescription().getString()+" for one STJ."),true);return false;}
        int left=price;
        for(var stack:p.getInventory().items)if(stack.is(payment)&&left>0) {int n=Math.min(left,stack.getCount());stack.shrink(n);left-=n;}
        var ticket=new ItemStack(TrainUtils.STJ.get());
        if(!p.getInventory().add(ticket))p.drop(ticket,false);
        p.getInventory().setChanged();
        level.playSound(null,worldPosition,net.minecraft.sounds.SoundEvents.EXPERIENCE_ORB_PICKUP,net.minecraft.sounds.SoundSource.BLOCKS,.6f,1.2f);
        p.displayClientMessage(Component.literal("One STJ issued."),true);return true;
    }
    public boolean inRange(Player p) {return p.level()==level&&p.distanceToSqr(Vec3.atCenterOf(worldPosition))<=range*range&&!p.isSpectator();}
    public boolean announce() {
        if(!(level instanceof ServerLevel server)||isTicket()||server.getGameTime()-lastAnnouncement<40)return false;
        lastAnnouncement=server.getGameTime();setChanged();
        for(var p:server.players())if(inRange(p))PacketDistributor.sendToPlayer(p,new StationNetwork.Speak(message));
        server.playSound(null,worldPosition,net.minecraft.sounds.SoundEvents.NOTE_BLOCK_CHIME.value(),net.minecraft.sounds.SoundSource.BLOCKS,.5f,1f);
        return true;
    }
    @Override protected void saveAdditional(CompoundTag t,HolderLookup.Provider lookup) {
        super.saveAdditional(t,lookup);if(owner!=null)t.putUUID("Owner",owner);t.putString("Message",message);t.putInt("Range",range);t.putInt("Price",price);t.putString("Currency",currency);t.putLong("LastAnnouncement",lastAnnouncement);
    }
    @Override protected void loadAdditional(CompoundTag t,HolderLookup.Provider lookup) {
        super.loadAdditional(t,lookup);owner=t.hasUUID("Owner")?t.getUUID("Owner"):null;
        if(t.contains("Message"))message=t.getString("Message");range=t.contains("Range")?Math.clamp(t.getInt("Range"),1,128):16;price=t.contains("Price")?Math.clamp(t.getInt("Price"),0,64):5;
        var id=ResourceLocation.tryParse(t.getString("Currency"));currency=id!=null&&BuiltInRegistries.ITEM.containsKey(id)&&BuiltInRegistries.ITEM.get(id)!=Items.AIR?id.toString():"minecraft:emerald";
        lastAnnouncement=t.contains("LastAnnouncement")?t.getLong("LastAnnouncement"):-100;
    }
    @Override public CompoundTag getUpdateTag(HolderLookup.Provider lookup) {return saveWithoutMetadata(lookup);}
    @Override public ClientboundBlockEntityDataPacket getUpdatePacket() {return ClientboundBlockEntityDataPacket.create(this);}
}
