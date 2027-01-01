package dev.dylan.trainutils;
import com.simibubi.create.Create;
import com.simibubi.create.api.behaviour.movement.MovementBehaviour;
import com.simibubi.create.content.contraptions.behaviour.*;
import com.simibubi.create.content.trains.entity.CarriageContraptionEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.api.distmarker.*;
public class SpeedometerMovement implements MovementBehaviour {
 private static final java.util.Map<net.minecraft.world.entity.Entity,Long> SENT=new java.util.WeakHashMap<>();
 public static final DeferredHolder<BlockEntityType<?>,BlockEntityType<SpeedometerEntity>> ENTITY=TrainUtils.ENTITIES.register("train_speedometer",()->BlockEntityType.Builder.of(SpeedometerEntity::new,AddedContent.TRAIN_SPEEDOMETER.get()).build(null));
 public static void init(net.neoforged.bus.api.IEventBus bus){bus.addListener(SpeedNetwork::register);bus.addListener((net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent e)->e.enqueueWork(()->{MovementBehaviour.REGISTRY.register(AddedContent.TRAIN_SPEEDOMETER.get(),new SpeedometerMovement());MovementBehaviour.REGISTRY.register(AddedContent.TRAIN_SEAT.get(),new com.simibubi.create.content.contraptions.actors.seat.SeatMovementBehaviour());}));}
 public static float readTrain(MovementContext c){if(c.contraption.entity instanceof CarriageContraptionEntity carriage&&carriage.trainId!=null){var train=Create.RAILWAYS.sided(c.world).trains.get(carriage.trainId);if(train!=null&&Double.isFinite(train.speed))return (float)(train.speed*20);}return 0;}
 @Override public void tick(MovementContext c){if(!c.world.isClientSide&&c.world.getGameTime()%5==0&&c.contraption.entity!=null&&!java.util.Objects.equals(SENT.put(c.contraption.entity,c.world.getGameTime()),c.world.getGameTime()))net.neoforged.neoforge.network.PacketDistributor.sendToPlayersTrackingEntity(c.contraption.entity,new SpeedNetwork.Reading(c.contraption.entity.getId(),readTrain(c)));}
 @Override public boolean disableBlockEntityRendering(){return true;}
 @Override public net.minecraft.world.item.ItemStack canBeDisabledVia(MovementContext c){return null;}
 @Override @OnlyIn(Dist.CLIENT) public void renderInContraption(MovementContext c,com.simibubi.create.foundation.virtualWorld.VirtualRenderWorld world,com.simibubi.create.content.contraptions.render.ContraptionMatrices matrices,net.minecraft.client.renderer.MultiBufferSource buffers){
  var pose=new com.mojang.blaze3d.vertex.PoseStack();pose.mulPose(matrices.getViewProjection().last().pose());pose.mulPose(matrices.getModel().last().pose());
  boolean fresh=c.data.contains("TrainUtilsSpeed")&&c.world.getGameTime()-c.data.getLong("TrainUtilsSpeedAt")<40;
  dev.dylan.trainutils.client.SpeedometerRenderer.face(c.state,pose,buffers,c.data.getFloat("TrainUtilsSpeed"),fresh);
 }
}
