package dev.dylan.trainutils.client;
import dev.dylan.trainutils.*;
import net.minecraft.client.model.HumanoidModel;
import net.neoforged.neoforge.client.event.RenderPlayerEvent;
public final class NextClient {
 public static void before(RenderPlayerEvent.Pre e){e.getPoseStack().pushPose();if(e.getEntity().hasEffect(NextContent.FULL))e.getPoseStack().scale(1.65f,1f,1.65f);}
 public static void pose(net.neoforged.neoforge.client.event.RenderLivingEvent.Pre<?,?> e){if(e.getEntity() instanceof net.minecraft.world.entity.player.Player p&&ExpansionEvents.holding(p,NextContent.TROLLEY.get())&&e.getRenderer().getModel() instanceof net.minecraft.client.model.PlayerModel<?> model){model.rightArmPose=HumanoidModel.ArmPose.CROSSBOW_HOLD;model.leftArmPose=HumanoidModel.ArmPose.CROSSBOW_HOLD;}}
 public static void after(RenderPlayerEvent.Post e){e.getPoseStack().popPose();}
}
