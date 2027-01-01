package dev.dylan.trainutils;
import java.util.Optional;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.*;
import net.minecraft.world.effect.*;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.grower.TreeGrower;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.levelgen.feature.*;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.*;
public final class NextContent {
 public static final DeferredBlock<InfoBlock> BOARD=TrainUtils.BLOCKS.register("departure_board",()->new InfoBlock(BlockBehaviour.Properties.of().strength(3).sound(SoundType.COPPER).noOcclusion(),false));
 public static final DeferredBlock<InfoBlock> COUNTER=TrainUtils.BLOCKS.register("passenger_counter",()->new InfoBlock(BlockBehaviour.Properties.of().strength(2).sound(SoundType.METAL).noOcclusion(),true));
 public static final DeferredBlock<LostBoxBlock> LOST=TrainUtils.BLOCKS.register("lost_and_found",()->new LostBoxBlock(BlockBehaviour.Properties.of().strength(2.5f).sound(SoundType.WOOD)));
 public static final DeferredBlock<Block> LOST_POLE=TrainUtils.BLOCKS.register("lost_and_found_pole",()->new Block(BlockBehaviour.Properties.of().strength(2).sound(SoundType.METAL).noOcclusion()){@Override protected net.minecraft.world.phys.shapes.VoxelShape getShape(net.minecraft.world.level.block.state.BlockState s,net.minecraft.world.level.BlockGetter l,net.minecraft.core.BlockPos p,net.minecraft.world.phys.shapes.CollisionContext c){return net.minecraft.world.phys.shapes.Shapes.or(box(7,0,7,9,16,9),box(1,10,6,15,16,10));}});
 public static final DeferredRegister<Feature<?>> FEATURES=DeferredRegister.create(Registries.FEATURE,TrainUtils.ID);
 public static final DeferredHolder<Feature<?>,CoconutTreeFeature> TREE=FEATURES.register("coconut_tree",()->new CoconutTreeFeature());
 public static final TreeGrower GROWER=new TreeGrower("trainutils_coconut",Optional.empty(),Optional.of(ResourceKey.create(Registries.CONFIGURED_FEATURE,TrainUtils.id("coconut_tree"))),Optional.empty());
 public static final DeferredBlock<SaplingBlock> SAPLING=TrainUtils.BLOCKS.register("coconut_sapling",()->new SaplingBlock(GROWER,BlockBehaviour.Properties.ofFullCopy(Blocks.JUNGLE_SAPLING)));
 public static final DeferredBlock<LeavesBlock> LEAVES=TrainUtils.BLOCKS.register("coconut_leaves",()->new LeavesBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.JUNGLE_LEAVES)));
 public static final DeferredItem<BlockItem> BOARD_ITEM=TrainUtils.ITEMS.registerSimpleBlockItem(BOARD),COUNTER_ITEM=TrainUtils.ITEMS.registerSimpleBlockItem(COUNTER),LOST_ITEM=TrainUtils.ITEMS.registerSimpleBlockItem(LOST),LOST_POLE_ITEM=TrainUtils.ITEMS.registerSimpleBlockItem(LOST_POLE),SAPLING_ITEM=TrainUtils.ITEMS.registerSimpleBlockItem(SAPLING),LEAVES_ITEM=TrainUtils.ITEMS.registerSimpleBlockItem(LEAVES);
 public static final DeferredItem<LinkerItem> LINKER=TrainUtils.ITEMS.register("station_linker",()->new LinkerItem(new Item.Properties().stacksTo(1)));
 public static final DeferredItem<TrolleyItem> TROLLEY=TrainUtils.ITEMS.register("luggage_trolley",()->new TrolleyItem(new Item.Properties().stacksTo(1)));
 public static final DeferredItem<MegaphoneItem> MEGAPHONE=TrainUtils.ITEMS.register("megaphone",()->new MegaphoneItem(new Item.Properties().stacksTo(1)));
 public static final DeferredItem<Item> BANANA=TrainUtils.ITEMS.registerSimpleItem("banana",new Item.Properties().food(new FoodProperties.Builder().nutrition(4).saturationModifier(.3f).build()));
 public static final DeferredItem<Item> COCONUT=TrainUtils.ITEMS.registerSimpleItem("coconut",new Item.Properties().food(new FoodProperties.Builder().nutrition(2).saturationModifier(.1f).alwaysEdible().build()));
 public static final DeferredItem<Item> JUICE=TrainUtils.ITEMS.register("coconut_juice",()->new Item(new Item.Properties().stacksTo(16).food(new FoodProperties.Builder().nutrition(4).saturationModifier(.4f).alwaysEdible().usingConvertsTo(Items.GLASS_BOTTLE).build())){@Override public UseAnim getUseAnimation(ItemStack s){return UseAnim.DRINK;}});
 public static final DeferredRegister<MobEffect> EFFECTS=DeferredRegister.create(Registries.MOB_EFFECT,TrainUtils.ID);
 public static final DeferredHolder<MobEffect,MobEffect> FULL=EFFECTS.register("coconut_fullness",()->new MobEffect(MobEffectCategory.NEUTRAL,0x997044){});
 public static final DeferredHolder<BlockEntityType<?>,BlockEntityType<InfoEntity>> INFO_ENTITY=TrainUtils.ENTITIES.register("station_information",()->BlockEntityType.Builder.of(InfoEntity::new,BOARD.get(),COUNTER.get()).build(null));
 public static final DeferredHolder<BlockEntityType<?>,BlockEntityType<LostBoxEntity>> LOST_ENTITY=TrainUtils.ENTITIES.register("lost_and_found",()->BlockEntityType.Builder.of(LostBoxEntity::new,LOST.get()).build(null));
 public static void init(IEventBus bus){FEATURES.register(bus);EFFECTS.register(bus);var b=net.neoforged.neoforge.common.NeoForge.EVENT_BUS;b.addListener(NextEvents::eat);b.addListener(NextEvents::link);b.addListener(net.neoforged.bus.api.EventPriority.LOWEST,NextEvents::chat);}
}
