package dev.dylan.trainutils.client;
import com.mojang.blaze3d.vertex.PoseStack;import com.mojang.math.Axis;import dev.dylan.trainutils.*;import net.minecraft.client.Minecraft;import net.minecraft.client.renderer.*;import net.minecraft.client.renderer.blockentity.*;import net.minecraft.client.resources.model.ModelResourceLocation;
public class MachineRenderer implements BlockEntityRenderer<MachineEntity>{
 public MachineRenderer(BlockEntityRendererProvider.Context c){}
 private void model(String name,MachineEntity be,PoseStack p,MultiBufferSource b,int light,int overlay){var mc=Minecraft.getInstance();var m=mc.getModelManager().getModel(ModelResourceLocation.standalone(TrainUtils.id("block/"+name)));mc.getBlockRenderer().getModelRenderer().renderModel(p.last(),b.getBuffer(RenderType.entityCutoutNoCull(net.minecraft.client.renderer.texture.TextureAtlas.LOCATION_BLOCKS)),be.getBlockState(),m,1,1,1,light,overlay);}
 @Override public void render(MachineEntity be,float partial,PoseStack p,MultiBufferSource b,int light,int overlay){p.pushPose();p.translate(.5,0,.5);p.mulPose(Axis.YP.rotationDegrees(180-be.getBlockState().getValue(MachineBlock.FACING).toYRot()));p.translate(-.5,0,-.5);float a=be.previousAngle+(be.angle-be.previousAngle)*partial;if(be.kind()==0)a=net.createmod.catnip.animation.AnimationTickHolder.getRenderTime(be.getLevel())*be.getSpeed()*.3f;
 switch(be.kind()){
 case 0->{p.translate(.5,.6,.5);p.mulPose(Axis.YP.rotationDegrees(a));p.translate(-.5,-.6,-.5);model("fan_rotor",be,p,b,light,overlay);}
 case 1->{float move=(float)Math.sin(Math.PI*be.progress/80)*.2f;p.pushPose();p.translate(move,0,0);model("cracker_left",be,p,b,light,overlay);p.popPose();p.pushPose();p.translate(-move,0,0);model("cracker_right",be,p,b,light,overlay);p.popPose();if(!be.stored.isEmpty()){p.translate(.5,.45,.5);p.scale(.4f,.4f,.4f);Minecraft.getInstance().getItemRenderer().renderStatic(be.stored,net.minecraft.world.item.ItemDisplayContext.FIXED,light,overlay,p,b,be.getLevel(),0);}}
 case 2->{p.translate(.5,.65,.2);p.mulPose(Axis.XP.rotationDegrees(be.progress>0?-45:0));p.translate(-.5,-.65,-.2);model("tap_handle",be,p,b,light,overlay);}
 case 3->{for(int y=1;y<be.height;y++){p.pushPose();p.translate(0,y,0);model("signal_pole",be,p,b,light,overlay);p.popPose();}p.translate(0,be.height-1,0);model("signal_head",be,p,b,light,overlay);p.translate(.5,.75,.45);p.mulPose(Axis.ZP.rotationDegrees(a));p.scale(be.arm,1,1);model("signal_arm",be,p,b,light,overlay);}
 case 4->{p.translate(.5,0,.5);p.mulPose(Axis.YP.rotationDegrees(a));p.translate(-.5,0,-.5);model("door_rotor",be,p,b,light,overlay);}
 }p.popPose();}
 @Override public boolean shouldRenderOffScreen(MachineEntity be){return be.kind()==3;}
 @Override public int getViewDistance(){return 128;}
}
