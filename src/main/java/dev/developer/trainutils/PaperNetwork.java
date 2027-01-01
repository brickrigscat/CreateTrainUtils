package dev.dylan.trainutils;
import java.util.*;import java.util.function.*;import net.minecraft.network.RegistryFriendlyByteBuf;import net.minecraft.network.codec.StreamCodec;import net.minecraft.network.protocol.common.custom.CustomPacketPayload;import net.minecraft.world.InteractionHand;import net.minecraft.core.component.DataComponents;import net.minecraft.world.item.component.CustomData;import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
public final class PaperNetwork{
 public static Consumer<Open> openClient=p->{};
 private static <T> StreamCodec<RegistryFriendlyByteBuf,T> codec(BiConsumer<RegistryFriendlyByteBuf,T>w,Function<RegistryFriendlyByteBuf,T>r){return new StreamCodec<>(){public void encode(RegistryFriendlyByteBuf b,T t){w.accept(b,t);}public T decode(RegistryFriendlyByteBuf b){return r.apply(b);}};}
 public record Open(boolean offhand,boolean label,String text,boolean sealed,UUID id) implements CustomPacketPayload{
  public static final Type<Open> TYPE=new Type<>(TrainUtils.id("paper_open"));public Type<Open> type(){return TYPE;}
  public static final StreamCodec<RegistryFriendlyByteBuf,Open> CODEC=codec((b,p)->{b.writeBoolean(p.offhand);b.writeBoolean(p.label);b.writeUtf(p.text,512);b.writeBoolean(p.sealed);b.writeUUID(p.id);},b->new Open(b.readBoolean(),b.readBoolean(),b.readUtf(512),b.readBoolean(),b.readUUID()));
 }
 public record Save(boolean offhand,String text,boolean seal,UUID id) implements CustomPacketPayload{
  public static final Type<Save> TYPE=new Type<>(TrainUtils.id("paper_save"));public Type<Save> type(){return TYPE;}
  public static final StreamCodec<RegistryFriendlyByteBuf,Save> CODEC=codec((b,p)->{b.writeBoolean(p.offhand);b.writeUtf(p.text,512);b.writeBoolean(p.seal);b.writeUUID(p.id);},b->new Save(b.readBoolean(),b.readUtf(512),b.readBoolean(),b.readUUID()));
 }
 public static boolean save(net.minecraft.world.entity.player.Player who,Save request){var s=who.getItemInHand(request.offhand?InteractionHand.OFF_HAND:InteractionHand.MAIN_HAND);if(!(s.getItem() instanceof PaperItem item))return false;var d=PaperItem.data(s);if(!d.hasUUID("EditId")||!d.getUUID("EditId").equals(request.id)||d.getBoolean("Sealed")||request.text.length()>(item.label?64:512))return false;d.putString("Text",request.text.replaceAll("[\\p{Cntrl}&&[^\\n]]",""));d.putBoolean("Sealed",!item.label&&request.seal);d.putString("Author",who.getName().getString());s.set(DataComponents.CUSTOM_DATA,CustomData.of(d));who.getInventory().setChanged();return true;}
 public static void register(RegisterPayloadHandlersEvent e){var r=e.registrar("1");r.playToClient(Open.TYPE,Open.CODEC,(p,c)->openClient.accept(p));r.playToServer(Save.TYPE,Save.CODEC,(p,c)->save(c.player(),p));}
}
