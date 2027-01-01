package dev.dylan.trainutils.client;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.dylan.trainutils.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.blockentity.*;
import net.minecraft.client.resources.model.ModelResourceLocation;

public class TenbaRenderer implements BlockEntityRenderer<TenbaEntity> {
    public TenbaRenderer(BlockEntityRendererProvider.Context c) {}
    @Override public void render(TenbaEntity be,float partial,PoseStack pose,MultiBufferSource buffers,int light,int overlay) {
        var state=be.getBlockState();
        float age=be.getLevel() instanceof net.createmod.ponder.api.level.PonderLevel
            ? net.createmod.catnip.animation.AnimationTickHolder.getRenderTime(be.getLevel())-be.rotationStart
            : be.getLevel()==null?20:(float)(be.getLevel().getGameTime()-be.rotationStart)+partial;
        float t=Math.max(0,Math.min(1,age/10f));
        float eased=t*t*(3-2*t);
        float angle=180-state.getValue(TenbaBlock.FACING).toYRot();
        pose.pushPose(); pose.translate(.5,.5,.5); pose.mulPose(Axis.YP.rotationDegrees(angle)); pose.translate(-.5,-.5,-.5);
        var mc=Minecraft.getInstance();
        var model=mc.getModelManager().getModel(ModelResourceLocation.standalone(TrainUtils.id(state.getValue(TenbaBlock.OPEN)?"block/turn_tenba_open":"block/turn_tenba")));
        mc.getBlockRenderer().getModelRenderer().renderModel(pose.last(),buffers.getBuffer(RenderType.entityCutoutNoCull(net.minecraft.client.renderer.texture.TextureAtlas.LOCATION_BLOCKS)),state,model,1,1,1,light,overlay);
        pose.translate(.5,.5,.375);
        pose.mulPose(Axis.ZP.rotationDegrees(-state.getValue(TenbaBlock.ROTATION)*90+(1-eased)*90));
        pose.translate(-.5,-.5,-.375);
        var rotor=mc.getModelManager().getModel(ModelResourceLocation.standalone(TrainUtils.id("block/turn_tenba_rotor")));
        mc.getBlockRenderer().getModelRenderer().renderModel(pose.last(),buffers.getBuffer(RenderType.entityCutoutNoCull(net.minecraft.client.renderer.texture.TextureAtlas.LOCATION_BLOCKS)),state,rotor,1,1,1,light,overlay);
        pose.popPose();
    }
}
