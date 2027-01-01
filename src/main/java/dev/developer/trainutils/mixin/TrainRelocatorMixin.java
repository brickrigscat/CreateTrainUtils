package dev.dylan.trainutils.mixin;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import dev.dylan.trainutils.ExpansionEvents;
@Mixin(value=com.simibubi.create.content.trains.entity.TrainRelocator.class,remap=false)
public class TrainRelocatorMixin {
 @ModifyExpressionValue(method="clientTick",at=@At(value="INVOKE",target="Lcom/tterrag/registrate/util/entry/ItemEntry;isIn(Lnet/minecraft/world/item/ItemStack;)Z"),require=1)
 private static boolean trainutils$wrench(boolean original){var p=net.minecraft.client.Minecraft.getInstance().player;return original||(p!=null&&ExpansionEvents.creativeWrench(p));}
}
