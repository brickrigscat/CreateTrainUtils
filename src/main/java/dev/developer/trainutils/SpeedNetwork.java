package dev.dylan.trainutils;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
public final class SpeedNetwork {
 public static java.util.function.Consumer<Reading> client=p->{};
 public record Reading(int entityId,float speed) implements CustomPacketPayload {
  public static final Type<Reading> TYPE=new Type<>(TrainUtils.id("train_speed"));
  public static final StreamCodec<RegistryFriendlyByteBuf,Reading> CODEC=new StreamCodec<>(){public Reading decode(RegistryFriendlyByteBuf b){return new Reading(b.readVarInt(),b.readFloat());}public void encode(RegistryFriendlyByteBuf b,Reading p){b.writeVarInt(p.entityId);b.writeFloat(p.speed);}};
  public Type<Reading> type(){return TYPE;}
 }
 public static void register(RegisterPayloadHandlersEvent e){e.registrar("1").playToClient(Reading.TYPE,Reading.CODEC,(p,c)->c.enqueueWork(()->client.accept(p)));}
}
