package dev.dylan.trainutils;
import net.minecraft.core.particles.*;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.*;
import net.minecraft.world.*;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Cat;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
public class StjItem extends Item {
    public static final String CAT_TAG="trainutils_easter_cat";
    public StjItem(Properties p) { super(p); }
    @Override public InteractionResult interactLivingEntity(ItemStack stack,Player player,LivingEntity entity,InteractionHand hand) {
        if(!(entity instanceof Cat cat)) return InteractionResult.PASS;
        if(!cat.level().isClientSide) {
            if(!player.getAbilities().instabuild) stack.shrink(1);
            cat.addTag(CAT_TAG); // Saved vanilla entity tag: preserves the very same cat, owner, AI, and health.
            cat.setGlowingTag(true); // Vanilla synchronized entity flag; no custom packet required.
            ((ServerLevel)cat.level()).sendParticles(new ItemParticleOption(ParticleTypes.ITEM,new ItemStack(this)),cat.getX(),cat.getEyeY(),cat.getZ(),12,.15,.12,.15,.02);
            cat.level().playSound(null,cat.blockPosition(),SoundEvents.GENERIC_EAT,SoundSource.NEUTRAL,0.8f,1.2f);
            cat.level().playSound(null,cat.blockPosition(),SoundEvents.CAT_PURR,SoundSource.NEUTRAL,0.7f,1f);
        }
        return InteractionResult.sidedSuccess(cat.level().isClientSide);
    }
    @Override public void appendHoverText(ItemStack s,TooltipContext c,java.util.List<Component> lines,TooltipFlag flag) { lines.add(Component.translatable("tooltip.trainutils.stj")); }
}
