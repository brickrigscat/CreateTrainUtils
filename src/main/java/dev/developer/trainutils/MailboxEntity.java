package dev.dylan.trainutils;
import net.minecraft.core.BlockPos;import net.minecraft.world.level.block.state.BlockState;import net.minecraft.network.chat.Component;
public class MailboxEntity extends LostBoxEntity {
 public MailboxEntity(BlockPos p,BlockState s){super(MachineContent.MAIL_ENTITY.get(),p,s);}
 @Override protected Component getDefaultName(){return Component.literal("Mailbox — Letters & Parcels");}
}
