package dev.dylan.trainutils;
import java.util.function.*;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
public final class UtilityNetwork {
 public static Consumer<Open> openClient=p->{};
 private static <T> StreamCodec<RegistryFriendlyByteBuf,T> codec(BiConsumer<RegistryFriendlyByteBuf,T>w,Function<RegistryFriendlyByteBuf,T>r){return new StreamCodec<>(){public T decode(RegistryFriendlyByteBuf b){return r.apply(b);}public void encode(RegistryFriendlyByteBuf b,T p){w.accept(b,p);}};}
 public record Open(BlockPos pos,boolean security,boolean edit,String product,String currency,int price,int quantity,String banned,int stock,int bank) implements CustomPacketPayload {
  public static final Type<Open> TYPE=new Type<>(TrainUtils.id("utility_open"));
  public static final StreamCodec<RegistryFriendlyByteBuf,Open> CODEC=codec((b,p)->{b.writeBlockPos(p.pos);b.writeBoolean(p.security);b.writeBoolean(p.edit);b.writeUtf(p.product,128);b.writeUtf(p.currency,128);b.writeVarInt(p.price);b.writeVarInt(p.quantity);b.writeUtf(p.banned,1024);b.writeVarInt(p.stock);b.writeVarInt(p.bank);},b->new Open(b.readBlockPos(),b.readBoolean(),b.readBoolean(),b.readUtf(128),b.readUtf(128),b.readVarInt(),b.readVarInt(),b.readUtf(1024),b.readVarInt(),b.readVarInt()));public Type<Open> type(){return TYPE;}
 }
 public record Configure(BlockPos pos,String product,String currency,int price,int quantity,String banned) implements CustomPacketPayload {
  public static final Type<Configure> TYPE=new Type<>(TrainUtils.id("utility_configure"));public static final StreamCodec<RegistryFriendlyByteBuf,Configure> CODEC=codec((b,p)->{b.writeBlockPos(p.pos);b.writeUtf(p.product,128);b.writeUtf(p.currency,128);b.writeVarInt(p.price);b.writeVarInt(p.quantity);b.writeUtf(p.banned,1024);},b->new Configure(b.readBlockPos(),b.readUtf(128),b.readUtf(128),b.readVarInt(),b.readVarInt(),b.readUtf(1024)));public Type<Configure> type(){return TYPE;}
 }
 public record Action(BlockPos pos,int action) implements CustomPacketPayload {
  public static final Type<Action> TYPE=new Type<>(TrainUtils.id("utility_action"));public static final StreamCodec<RegistryFriendlyByteBuf,Action> CODEC=codec((b,p)->{b.writeBlockPos(p.pos);b.writeVarInt(p.action);},b->new Action(b.readBlockPos(),b.readVarInt()));public Type<Action> type(){return TYPE;}
 }
 private static UtilityEntity get(ServerPlayer p,BlockPos pos){return p.serverLevel().hasChunkAt(pos)&&p.serverLevel().getBlockEntity(pos) instanceof UtilityEntity be&&be.nearby(p)?be:null;}
 public static void register(RegisterPayloadHandlersEvent e){var r=e.registrar("1");r.playToClient(Open.TYPE,Open.CODEC,(p,c)->openClient.accept(p));r.playToServer(Configure.TYPE,Configure.CODEC,(p,c)->{if(c.player() instanceof ServerPlayer player){var be=get(player,p.pos);if(be!=null){boolean ok=be.configure(player,p.product,p.currency,p.price,p.quantity,p.banned);player.displayClientMessage(net.minecraft.network.chat.Component.literal(ok?"Settings saved.":"Cannot save. Check values/ownership; empty stock and payments before changing item types."),true);be.open(player);}}});r.playToServer(Action.TYPE,Action.CODEC,(p,c)->{if(c.player() instanceof ServerPlayer player){var be=get(player,p.pos);if(be!=null){boolean ok=be.action(player,p.action);player.displayClientMessage(net.minecraft.network.chat.Component.literal(ok?"Done.":"Check stock, funds, ownership, or your held item."),true);be.open(player);}}});}
}
