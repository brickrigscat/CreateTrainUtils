package dev.dylan.trainutils;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.*;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;

public class TicketCheckerItem extends Item {
    public TicketCheckerItem(Properties p){super(p);}
    public record Check(int mainHand,int offHand) {
        public boolean found(){return mainHand+offHand>0;}
        public int total(){return mainHand+offHand;}
    }
    public static Check inspect(Player target){
        return new Check(target.getMainHandItem().is(TrainUtils.STJ.get())?target.getMainHandItem().getCount():0,target.getOffhandItem().is(TrainUtils.STJ.get())?target.getOffhandItem().getCount():0);
    }
    public static Component result(Player target,Check c){
        return Component.literal("Ticket check — ").append(target.getDisplayName()).append(c.found()?": STJ FOUND ("+c.total()+" held)":": NO STJ HELD").withStyle(c.found()?ChatFormatting.GREEN:ChatFormatting.RED);
    }
    @Override public InteractionResult interactLivingEntity(ItemStack stack,Player inspector,LivingEntity entity,InteractionHand hand){
        if(!(entity instanceof Player target)||target==inspector)return InteractionResult.PASS;
        if(!inspector.level().isClientSide&&!inspector.getCooldowns().isOnCooldown(this)){
            inspector.displayClientMessage(result(target,inspect(target)),true);
            inspector.getCooldowns().addCooldown(this,10);
        }
        return InteractionResult.sidedSuccess(inspector.level().isClientSide);
    }
    @Override public void appendHoverText(ItemStack s,TooltipContext c,java.util.List<Component> lines,TooltipFlag f){lines.add(Component.translatable("tooltip.trainutils.ticket_checker"));}
}
