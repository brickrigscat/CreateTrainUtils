package dev.dylan.trainutils;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.block.state.properties.*;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.*;

public class TenbaBlock extends BaseEntityBlock {
    public static final MapCodec<TenbaBlock> CODEC = simpleCodec(TenbaBlock::new);
    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    public static final BooleanProperty POWERED = BlockStateProperties.POWERED;
    public static final IntegerProperty ROTATION = IntegerProperty.create("rotation",0,3);
    public static final BooleanProperty OPEN = BooleanProperty.create("open");
    public TenbaBlock(Properties p) { super(p); registerDefaultState(stateDefinition.any().setValue(FACING,Direction.NORTH).setValue(POWERED,false).setValue(OPEN,false).setValue(ROTATION,0)); }
    @Override protected MapCodec<? extends BaseEntityBlock> codec() { return CODEC; }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b) { b.add(FACING,POWERED,OPEN,ROTATION); }
    @Override public BlockState getStateForPlacement(BlockPlaceContext c) {
        if(c.getClickedFace().getAxis().isVertical()) return null;
        boolean on=c.getLevel().hasNeighborSignal(c.getClickedPos());
        BlockState s=defaultBlockState().setValue(FACING,c.getClickedFace()).setValue(POWERED,on).setValue(OPEN,on);
        return s.canSurvive(c.getLevel(),c.getClickedPos())?s:null;
    }
    @Override protected boolean canSurvive(BlockState s,LevelReader l,BlockPos p) {
        Direction face=s.getValue(FACING);
        return l.getBlockState(p.relative(face.getOpposite())).isFaceSturdy(l,p.relative(face.getOpposite()),face);
    }
    @Override protected BlockState updateShape(BlockState s,Direction d,BlockState n,LevelAccessor l,BlockPos p,BlockPos np) {
        return d==s.getValue(FACING).getOpposite()&&!s.canSurvive(l,p)?Blocks.AIR.defaultBlockState():super.updateShape(s,d,n,l,p,np);
    }
    @Override protected RenderShape getRenderShape(BlockState s) { return RenderShape.ENTITYBLOCK_ANIMATED; }
    @Override public BlockEntity newBlockEntity(BlockPos p,BlockState s) { return new TenbaEntity(p,s); }
    @Override protected VoxelShape getCollisionShape(BlockState s,BlockGetter l,BlockPos p,CollisionContext c) { return s.getValue(OPEN)?Shapes.empty():Shapes.block(); }
    @Override protected VoxelShape getShape(BlockState s,BlockGetter l,BlockPos p,CollisionContext c) { return Shapes.block(); }
    public static boolean occupied(Level l,BlockPos p) { return !l.getEntitiesOfClass(Entity.class,new AABB(p).inflate(0.06),e->e.isAlive()&&!e.isSpectator()).isEmpty(); }
    @Override protected void neighborChanged(BlockState s,Level l,BlockPos p,Block neighbor,BlockPos from,boolean moving) {
        if(l.isClientSide) return;
        boolean powered=l.hasNeighborSignal(p);
        if(powered==s.getValue(POWERED)) return;
        BlockState next=s.setValue(POWERED,powered);
        if(powered) {
            next=next.setValue(OPEN,true);
            if(l.getBlockEntity(p) instanceof TenbaEntity be) be.occupiedLastTick=false;
            l.scheduleTick(p,this,1);
        } else {
            next=next.setValue(OPEN,occupied(l,p));
            if(next.getValue(OPEN)) l.scheduleTick(p,this,2);
        }
        l.setBlock(p,next,3);
        if(l.getBlockEntity(p) instanceof TenbaEntity be) { be.setChanged(); l.sendBlockUpdated(p,s,next,3); }
        l.playSound(null,p,net.minecraft.sounds.SoundEvents.COPPER_BULB_TURN_ON,net.minecraft.sounds.SoundSource.BLOCKS,0.7f,powered?1.2f:0.7f);
    }
    @Override protected void tick(BlockState s,ServerLevel l,BlockPos p,RandomSource r) {
        if(s.getValue(POWERED)) {
            if(l.getBlockEntity(p) instanceof TenbaEntity be) {
                boolean inside=!l.getEntitiesOfClass(Player.class,new AABB(p),e->e.isAlive()&&!e.isSpectator()).isEmpty();
                // A visitor triggers once; a clear activation area rearms the turnstile.
                if(inside&&!be.occupiedLastTick&&l.getGameTime()-be.rotationStart>=10) {
                    be.startRotation(l.getGameTime());
                    l.setBlock(p,s.setValue(ROTATION,(s.getValue(ROTATION)+1)%4),3);
                    l.sendBlockUpdated(p,s,l.getBlockState(p),3);
                    l.playSound(null,p,net.minecraft.sounds.SoundEvents.COPPER_BULB_TURN_ON,net.minecraft.sounds.SoundSource.BLOCKS,.6f,1.3f);
                    be.occupiedLastTick=true;be.setChanged();
                } else if(!inside&&be.occupiedLastTick) {be.occupiedLastTick=false;be.setChanged();}
            }
            l.scheduleTick(p,this,1);
        } else if(s.getValue(OPEN)) {
            if(occupied(l,p)) l.scheduleTick(p,this,2); else l.setBlock(p,s.setValue(OPEN,false),3);
        }
    }
    @Override protected void onPlace(BlockState s,Level l,BlockPos p,BlockState old,boolean moving) {
        if(!l.isClientSide&&(s.getValue(POWERED)||s.getValue(OPEN))) l.scheduleTick(p,this,1);
    }
    @Override protected BlockState rotate(BlockState s,Rotation r) { return s.setValue(FACING,r.rotate(s.getValue(FACING))); }
    @Override protected BlockState mirror(BlockState s,Mirror m) { return s.rotate(m.getRotation(s.getValue(FACING))); }
}
