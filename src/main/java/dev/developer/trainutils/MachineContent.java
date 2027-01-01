package dev.dylan.trainutils;
import net.minecraft.world.item.*;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.neoforge.registries.*;
public final class MachineContent {
 static BlockBehaviour.Properties props(){return BlockBehaviour.Properties.of().strength(3).sound(SoundType.COPPER).noOcclusion().isSuffocating((s,l,p)->false);}
 public static final DeferredBlock<MachineBlock> FAN=TrainUtils.BLOCKS.register("platform_fan",()->new MachineBlock(props(),0));
 public static final DeferredBlock<MachineBlock> CRACKER=TrainUtils.BLOCKS.register("coconut_cracker",()->new MachineBlock(props(),1));
 public static final DeferredBlock<MachineBlock> TAP=TrainUtils.BLOCKS.register("juice_dispenser",()->new MachineBlock(props(),2));
 public static final DeferredBlock<MachineBlock> SIGNAL=TrainUtils.BLOCKS.register("shaft_signal",()->new MachineBlock(props(),3));
 public static final DeferredBlock<MachineBlock> DOOR=TrainUtils.BLOCKS.register("rotating_door",()->new MachineBlock(props(),4));
 public static final DeferredBlock<SignalMastBlock> MAST=TrainUtils.BLOCKS.register("signal_mast",()->new SignalMastBlock(props()));
 public static final DeferredBlock<StationLampBlock> LAMP=TrainUtils.BLOCKS.register("station_lamp",()->new StationLampBlock(props().lightLevel(s->s.getValue(StationLampBlock.LIT)?15:0)));
 public static final DeferredBlock<MailboxBlock> MAILBOX=TrainUtils.BLOCKS.register("mailbox",()->new MailboxBlock(props()));
 public static final DeferredBlock<BananaSignBlock> SIGN=TrainUtils.BLOCKS.register("banana_peel_sign",()->new BananaSignBlock(props()));
 public static final DeferredItem<BlockItem> FAN_ITEM=TrainUtils.ITEMS.registerSimpleBlockItem(FAN),CRACKER_ITEM=TrainUtils.ITEMS.registerSimpleBlockItem(CRACKER),TAP_ITEM=TrainUtils.ITEMS.registerSimpleBlockItem(TAP),SIGNAL_ITEM=TrainUtils.ITEMS.registerSimpleBlockItem(SIGNAL),DOOR_ITEM=TrainUtils.ITEMS.registerSimpleBlockItem(DOOR),LAMP_ITEM=TrainUtils.ITEMS.registerSimpleBlockItem(LAMP),MAILBOX_ITEM=TrainUtils.ITEMS.registerSimpleBlockItem(MAILBOX),SIGN_ITEM=TrainUtils.ITEMS.registerSimpleBlockItem(SIGN);
 public static final DeferredItem<PaperItem> LETTER=TrainUtils.ITEMS.register("letter",()->new PaperItem(new Item.Properties().stacksTo(1),false));
 public static final DeferredItem<PaperItem> LABEL=TrainUtils.ITEMS.register("luggage_label",()->new PaperItem(new Item.Properties().stacksTo(1),true));
 public static final DeferredItem<Item> POPCORN=TrainUtils.ITEMS.registerSimpleItem("popcorn",new Item.Properties().food(new FoodProperties.Builder().nutrition(5).saturationModifier(.4f).build()));
 public static final DeferredItem<Item> FLESH=TrainUtils.ITEMS.registerSimpleItem("coconut_flesh",new Item.Properties().food(new FoodProperties.Builder().nutrition(3).saturationModifier(.4f).build()));
 public static final DeferredHolder<BlockEntityType<?>,BlockEntityType<MachineEntity>> ENTITY=TrainUtils.ENTITIES.register("station_machine",()->BlockEntityType.Builder.of(MachineEntity::new,FAN.get(),CRACKER.get(),TAP.get(),SIGNAL.get(),DOOR.get()).build(null));
 public static final DeferredHolder<BlockEntityType<?>,BlockEntityType<MailboxEntity>> MAIL_ENTITY=TrainUtils.ENTITIES.register("mailbox",()->BlockEntityType.Builder.of(MailboxEntity::new,MAILBOX.get()).build(null));
 public static void init(){}
}
