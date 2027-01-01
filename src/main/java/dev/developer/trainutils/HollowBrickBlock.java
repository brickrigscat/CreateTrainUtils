package dev.dylan.trainutils;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.phys.shapes.*;
public class HollowBrickBlock extends Block implements com.simibubi.create.content.equipment.wrench.IWrenchable {
    private static final VoxelShape FRAME = Shapes.or(box(0,0,0,16,4,16),box(0,12,0,16,16,16),box(0,4,0,4,12,16),box(12,4,0,16,12,16));
    public HollowBrickBlock(BlockBehaviour.Properties props){super(props.noOcclusion());}
    @Override protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context){return FRAME;}
    @Override protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context){return FRAME;}
}
