package dev.dylan.trainutils;

import com.mojang.serialization.MapCodec;
import com.simibubi.create.content.equipment.wrench.IWrenchable;
import net.minecraft.core.*;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.*;
import net.minecraft.util.RandomSource;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.item.context.*;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.block.state.properties.*;
import net.minecraft.world.phys.BlockHitResult;

public class ReaderBlock extends HorizontalDirectionalBlock implements IWrenchable {
    public static final MapCodec<ReaderBlock> CODEC = simpleCodec(ReaderBlock::new);
    public static final BooleanProperty INSERT = BooleanProperty.create("insert");
    public static final BooleanProperty POWERED = BlockStateProperties.POWERED;
    public ReaderBlock(Properties p) { super(p); registerDefaultState(stateDefinition.any().setValue(FACING,Direction.NORTH).setValue(INSERT,false).setValue(POWERED,false)); }
    @Override protected MapCodec<? extends HorizontalDirectionalBlock> codec() { return CODEC; }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b) { b.add(FACING,INSERT,POWERED); }
    @Override public BlockState getStateForPlacement(BlockPlaceContext c) { return defaultBlockState().setValue(FACING,c.getHorizontalDirection().getOpposite()); }
    @Override public InteractionResult onWrenched(BlockState s, UseOnContext c) {
        if (!c.getLevel().isClientSide) {
            c.getLevel().setBlock(c.getClickedPos(),s.cycle(INSERT),3);
            if (c.getPlayer()!=null) c.getPlayer().displayClientMessage(Component.translatable(s.getValue(INSERT)?"message.trainutils.tap":"message.trainutils.insert"),true);
            c.getLevel().playSound(null,c.getClickedPos(),SoundEvents.COPPER_BULB_TURN_ON,SoundSource.BLOCKS,0.7f,1.2f);
        }
        return InteractionResult.sidedSuccess(c.getLevel().isClientSide);
    }
    @Override protected ItemInteractionResult useItemOn(ItemStack stack, BlockState s, Level l, BlockPos p, Player player, InteractionHand hand, BlockHitResult hit) {
        if (!stack.is(TrainUtils.STJ.get())) return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if(hit.getDirection()!=s.getValue(FACING)) {
            if(!l.isClientSide) player.displayClientMessage(Component.translatable("message.trainutils.port"),true);
            return ItemInteractionResult.sidedSuccess(l.isClientSide);
        }
        if(!l.isClientSide && !s.getValue(POWERED)) {
            // Consume once, on a successful server-side INSERT activation only.
            if(s.getValue(INSERT)) stack.shrink(1);
            l.setBlock(p,s.setValue(POWERED,true),3);
            l.updateNeighborsAt(p,this);
            l.scheduleTick(p,this,40);
            l.playSound(null,p,s.getValue(INSERT)?SoundEvents.IRON_TRAPDOOR_CLOSE:SoundEvents.STONE_BUTTON_CLICK_ON,SoundSource.BLOCKS,0.8f,s.getValue(INSERT)?0.8f:1.3f);
        }
        return ItemInteractionResult.sidedSuccess(l.isClientSide);
    }
    @Override protected void tick(BlockState s, ServerLevel l, BlockPos p, RandomSource r) {
        if(s.getValue(POWERED)) { l.setBlock(p,s.setValue(POWERED,false),3); l.updateNeighborsAt(p,this); }
    }
    @Override protected boolean isSignalSource(BlockState s) { return true; }
    @Override protected int getSignal(BlockState s, BlockGetter l, BlockPos p, Direction d) { return s.getValue(POWERED)?15:0; }
    @Override protected int getDirectSignal(BlockState s, BlockGetter l, BlockPos p, Direction d) { return getSignal(s,l,p,d); }
    @Override protected BlockState rotate(BlockState s, Rotation r) { return s.setValue(FACING,r.rotate(s.getValue(FACING))); }
    @Override protected BlockState mirror(BlockState s, Mirror m) { return s.rotate(m.getRotation(s.getValue(FACING))); }
    @Override public void appendHoverText(ItemStack s, Item.TooltipContext c, java.util.List<Component> lines, TooltipFlag flag) { lines.add(Component.translatable("tooltip.trainutils.reader")); }
}
