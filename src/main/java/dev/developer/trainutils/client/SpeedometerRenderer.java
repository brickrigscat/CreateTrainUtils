package dev.dylan.trainutils.client;
import dev.dylan.trainutils.*;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.simibubi.create.content.trains.entity.CarriageContraptionEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.*;
import net.minecraft.world.level.block.state.BlockState;
public class SpeedometerRenderer implements BlockEntityRenderer<SpeedometerEntity> {
 public SpeedometerRenderer(BlockEntityRendererProvider.Context c){}
 public void render(SpeedometerEntity be,float partial,PoseStack pose,MultiBufferSource buffer,int light,int overlay){face(be.getBlockState(),pose,buffer,0,true);}
 public static void receive(SpeedNetwork.Reading p){var level=Minecraft.getInstance().level;if(level!=null&&level.getEntity(p.entityId()) instanceof CarriageContraptionEntity e&&e.getContraption()!=null)for(var actor:e.getContraption().getActors()){var c=actor.getRight();if(c!=null&&c.state.is(AddedContent.TRAIN_SPEEDOMETER.get())){c.data.putFloat("TrainUtilsSpeed",Float.isFinite(p.speed())?p.speed():0);c.data.putLong("TrainUtilsSpeedAt",level.getGameTime());}}}
 public static void face(BlockState state,PoseStack pose,MultiBufferSource buffers,float speed,boolean fresh){
  pose.pushPose();pose.translate(.5,.5,.5);pose.mulPose(Axis.YP.rotationDegrees(-state.getValue(SpeedometerBlock.FACING).toYRot()+180));pose.translate(0,0,-.507);pose.mulPose(Axis.YP.rotationDegrees(180));pose.scale(.01f,-.01f,.01f);
  var font=Minecraft.getInstance().font;boolean kmh=state.getValue(SpeedometerBlock.KMH);
  String number=fresh?String.format(java.util.Locale.ROOT,"%.1f",Math.abs(speed)*(kmh?3.6:1)):"--";
  line(font,number,pose,buffers,-12,0xffa9f7cd);line(font,kmh?"km/h":"b/s",pose,buffers,2,0xffdbc488);line(font,!fresh?"WAIT":Math.abs(speed)<.01?"STOP":speed>0?"FWD":"REV",pose,buffers,15,0xffd6e2dc);pose.popPose();
 }
 private static void line(Font f,String text,PoseStack p,MultiBufferSource b,int y,int color){f.drawInBatch(text,-f.width(text)/2f,y,color,false,p.last().pose(),b,Font.DisplayMode.NORMAL,0,15728880);}
}
