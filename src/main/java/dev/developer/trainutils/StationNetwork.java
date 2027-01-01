package dev.dylan.trainutils;
import java.util.function.*;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.PacketDistributor;

public final class StationNetwork {
    // Installed only by the client entry point. Common payload registration never loads client classes.
    public static Consumer<Open> openClient=p->{};
    public static Consumer<Speak> speakClient=p->{};
    private static <T> StreamCodec<RegistryFriendlyByteBuf,T> codec(BiConsumer<RegistryFriendlyByteBuf,T> write,Function<RegistryFriendlyByteBuf,T> read){return new StreamCodec<>(){public void encode(RegistryFriendlyByteBuf b,T p){write.accept(b,p);}public T decode(RegistryFriendlyByteBuf b){return read.apply(b);}};}
    public record Open(BlockPos pos,boolean ticket,boolean editable,String text,int value,String currency) implements CustomPacketPayload {
        public static final Type<Open> TYPE=new Type<>(TrainUtils.id("station_open"));
        public static final StreamCodec<RegistryFriendlyByteBuf,Open> CODEC=codec((b,p)->{b.writeBlockPos(p.pos);b.writeBoolean(p.ticket);b.writeBoolean(p.editable);b.writeUtf(p.text,240);b.writeVarInt(p.value);b.writeUtf(p.currency,128);},b->new Open(b.readBlockPos(),b.readBoolean(),b.readBoolean(),b.readUtf(240),b.readVarInt(),b.readUtf(128)));
        public Type<Open> type(){return TYPE;}
    }
    public record Configure(BlockPos pos,String text,int value,String currency) implements CustomPacketPayload {
        public static final Type<Configure> TYPE=new Type<>(TrainUtils.id("station_configure"));
        public static final StreamCodec<RegistryFriendlyByteBuf,Configure> CODEC=codec((b,p)->{b.writeBlockPos(p.pos);b.writeUtf(p.text,240);b.writeVarInt(p.value);b.writeUtf(p.currency,128);},b->new Configure(b.readBlockPos(),b.readUtf(240),b.readVarInt(),b.readUtf(128)));
        public Type<Configure> type(){return TYPE;}
    }
    public record Request(BlockPos pos,int action) implements CustomPacketPayload {
        public static final Type<Request> TYPE=new Type<>(TrainUtils.id("station_request"));
        public static final StreamCodec<RegistryFriendlyByteBuf,Request> CODEC=codec((b,p)->{b.writeBlockPos(p.pos);b.writeVarInt(p.action);},b->new Request(b.readBlockPos(),b.readVarInt()));
        public Type<Request> type(){return TYPE;}
    }
    public record Speak(String text) implements CustomPacketPayload {
        public static final Type<Speak> TYPE=new Type<>(TrainUtils.id("station_speak"));
        public static final StreamCodec<RegistryFriendlyByteBuf,Speak> CODEC=codec((b,p)->b.writeUtf(p.text,240),b->new Speak(b.readUtf(240)));
        public Type<Speak> type(){return TYPE;}
    }
    public static StationEntity station(ServerPlayer player,BlockPos pos){if(!player.serverLevel().hasChunkAt(pos))return null;return player.serverLevel().getBlockEntity(pos) instanceof StationEntity be&&be.nearby(player)?be:null;}
    public static void register(RegisterPayloadHandlersEvent event){
        var r=event.registrar("1");
        r.playToClient(Open.TYPE,Open.CODEC,(p,c)->openClient.accept(p));
        r.playToClient(Speak.TYPE,Speak.CODEC,(p,c)->speakClient.accept(p));
        r.playToServer(Configure.TYPE,Configure.CODEC,(p,c)->{if(c.player() instanceof ServerPlayer player){var be=station(player,p.pos);if(be!=null){boolean ok=be.configure(player,p.text,p.value,p.currency);player.displayClientMessage(net.minecraft.network.chat.Component.literal(ok?"Settings saved.":"Cannot save: check ownership, distance, and values."),true);if(ok)be.open(player);}}});
        r.playToServer(Request.TYPE,Request.CODEC,(p,c)->{if(c.player() instanceof ServerPlayer player){var be=station(player,p.pos);if(be!=null){if(p.action==0)be.purchase(player);else if(p.action==1&&!be.isTicket()&&be.canEdit(player))PacketDistributor.sendToPlayer(player,new Speak(be.message));}}});
    }
}
