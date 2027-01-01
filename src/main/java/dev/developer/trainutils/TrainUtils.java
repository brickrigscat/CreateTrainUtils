package dev.dylan.trainutils;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.registries.*;

@Mod(TrainUtils.ID)
public final class TrainUtils {
    public static final String ID = "trainutils";
    public static ResourceLocation id(String path) { return ResourceLocation.fromNamespaceAndPath(ID,path); }
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(ID);
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(ID);
    public static final DeferredRegister<BlockEntityType<?>> ENTITIES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE,ID);
    public static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB,ID);
    public static final DeferredBlock<ReaderBlock> READER = BLOCKS.register("stj_reader", () -> new ReaderBlock(BlockBehaviour.Properties.of().strength(3.5f).sound(SoundType.COPPER).noOcclusion()));
    public static final DeferredBlock<TenbaBlock> TENBA = BLOCKS.register("turn_tenba", () -> new TenbaBlock(BlockBehaviour.Properties.of().strength(4f).sound(SoundType.COPPER).noOcclusion().isSuffocating((s,l,p)->false).isViewBlocking((s,l,p)->false)));
    public static final DeferredBlock<StationBlock> TICKET_MACHINE=BLOCKS.register("ticket_machine",()->new StationBlock(BlockBehaviour.Properties.of().strength(3.5f).sound(SoundType.COPPER).noOcclusion()));
    public static final DeferredBlock<StationBlock> SPEAKER=BLOCKS.register("announcement_speaker",()->new StationBlock(BlockBehaviour.Properties.of().strength(3f).sound(SoundType.COPPER).noOcclusion()));
    public static final DeferredItem<BlockItem> TICKET_ITEM=ITEMS.registerSimpleBlockItem(TICKET_MACHINE);
    public static final DeferredItem<BlockItem> SPEAKER_ITEM=ITEMS.registerSimpleBlockItem(SPEAKER);
    public static final DeferredHolder<BlockEntityType<?>,BlockEntityType<StationEntity>> STATION_ENTITY=ENTITIES.register("station_utility",()->BlockEntityType.Builder.of(StationEntity::new,TICKET_MACHINE.get(),SPEAKER.get()).build(null));
    public static final DeferredBlock<UtilityBlock> VENDING=BLOCKS.register("vending_machine",()->new UtilityBlock(BlockBehaviour.Properties.of().strength(3.5f).sound(SoundType.COPPER).noOcclusion()));
    public static final DeferredBlock<UtilityBlock> SECURITY=BLOCKS.register("security_detector",()->new UtilityBlock(BlockBehaviour.Properties.of().strength(4f).sound(SoundType.METAL).noOcclusion().isSuffocating((s,l,p)->false)));
    public static final DeferredBlock<DepartureBlock> DEPARTURE=BLOCKS.register("departure_detector",()->new DepartureBlock(BlockBehaviour.Properties.of().strength(3f).sound(SoundType.COPPER).noOcclusion()));
    public static final DeferredBlock<PoleBlock> POLE=BLOCKS.register("pole",()->new PoleBlock(BlockBehaviour.Properties.of().strength(2f).sound(SoundType.METAL).noOcclusion()));
    public static final DeferredBlock<TrainLightBlock> LIGHT=BLOCKS.register("train_light",()->new TrainLightBlock(BlockBehaviour.Properties.of().strength(2f).sound(SoundType.COPPER).noOcclusion().lightLevel(s->12)));
    public static final DeferredItem<BlockItem> VENDING_ITEM=ITEMS.registerSimpleBlockItem(VENDING),SECURITY_ITEM=ITEMS.registerSimpleBlockItem(SECURITY),POLE_ITEM=ITEMS.registerSimpleBlockItem(POLE),LIGHT_ITEM=ITEMS.registerSimpleBlockItem(LIGHT);
    public static final DeferredItem<com.simibubi.create.content.trains.track.TrackTargetingBlockItem> DEPARTURE_ITEM=ITEMS.register("departure_detector",()->new com.simibubi.create.content.trains.track.TrackTargetingBlockItem(DEPARTURE.get(),new Item.Properties(),com.simibubi.create.content.trains.graph.EdgePointType.OBSERVER));
    public static final DeferredItem<CreativeTrainWrenchItem> CREATIVE_WRENCH=ITEMS.register("creative_train_wrench",()->new CreativeTrainWrenchItem(new Item.Properties().stacksTo(1).rarity(Rarity.EPIC)));
    public static final DeferredItem<Item> GRASS_CUTTER=ITEMS.register("grass_cutter",()->new CleanupToolItem(new Item.Properties().stacksTo(1),false));
    public static final DeferredItem<Item> VACUUM=ITEMS.register("vacuum",()->new CleanupToolItem(new Item.Properties().stacksTo(1),true));
    public static final DeferredHolder<BlockEntityType<?>,BlockEntityType<UtilityEntity>> UTILITY_ENTITY=ENTITIES.register("utility",()->BlockEntityType.Builder.of(UtilityEntity::new,VENDING.get(),SECURITY.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>,BlockEntityType<DepartureEntity>> DEPARTURE_ENTITY=ENTITIES.register("departure_detector",()->BlockEntityType.Builder.of(DepartureEntity::new,DEPARTURE.get()).build(null));
    public static final DeferredItem<BlockItem> READER_ITEM = ITEMS.registerSimpleBlockItem(READER);
    public static final DeferredItem<BlockItem> TENBA_ITEM = ITEMS.registerSimpleBlockItem(TENBA);
    public static final DeferredItem<StjItem> STJ = ITEMS.register("stj", () -> new StjItem(new Item.Properties().stacksTo(16)));
    public static final DeferredItem<TicketCheckerItem> CHECKER=ITEMS.register("ticket_checker",()->new TicketCheckerItem(new Item.Properties().stacksTo(1)));
    public static final DeferredItem<Item> TERRA_ICON = ITEMS.registerSimpleItem("terra_emblem");
    public static final DeferredItem<Item> ICON = ITEMS.registerSimpleItem("railway_emblem");
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TenbaEntity>> TENBA_ENTITY = ENTITIES.register("turn_tenba", () -> BlockEntityType.Builder.of(TenbaEntity::new,TENBA.get()).build(null));
    static {
        TABS.register("extra",()->CreativeModeTab.builder().title(Component.literal("Train Utils: Extra")).icon(()->GRASS_CUTTER.get().getDefaultInstance()).displayItems((p,o)->{o.accept(GRASS_CUTTER);o.accept(VACUUM);o.accept(NextContent.MEGAPHONE);o.accept(NextContent.BANANA);o.accept(NextContent.COCONUT);o.accept(NextContent.JUICE);o.accept(NextContent.SAPLING_ITEM);o.accept(NextContent.LEAVES_ITEM);o.accept(MachineContent.POPCORN);o.accept(MachineContent.FLESH);o.accept(MachineContent.SIGN_ITEM);o.accept(MachineContent.CRACKER_ITEM);o.accept(MachineContent.TAP_ITEM);AddedContent.add_extra(o::accept);}).build());
        TABS.register("terra",()->CreativeModeTab.builder().title(Component.literal("Train Utils: Terra")).icon(()->TERRA_ICON.get().getDefaultInstance()).displayItems((p,o)->{AddedContent.add_terra(o::accept);}).build());
        TABS.register("main", () -> CreativeModeTab.builder().title(Component.literal("Create: Train Utils"))
            .icon(() -> ICON.get().getDefaultInstance()).displayItems((parameters,output) -> {
                output.accept(READER_ITEM); output.accept(STJ); output.accept(TENBA_ITEM); output.accept(CHECKER);output.accept(TICKET_ITEM);output.accept(SPEAKER_ITEM);output.accept(VENDING_ITEM);output.accept(SECURITY_ITEM);output.accept(DEPARTURE_ITEM);output.accept(POLE_ITEM);output.accept(LIGHT_ITEM);output.accept(CREATIVE_WRENCH);output.accept(ICON);output.accept(NextContent.BOARD_ITEM);output.accept(NextContent.COUNTER_ITEM);output.accept(NextContent.LINKER);output.accept(NextContent.LOST_ITEM);output.accept(NextContent.LOST_POLE_ITEM);output.accept(NextContent.TROLLEY);output.accept(MachineContent.FAN_ITEM);output.accept(MachineContent.LAMP_ITEM);output.accept(MachineContent.LABEL);output.accept(MachineContent.LETTER);output.accept(MachineContent.MAILBOX_ITEM);output.accept(MachineContent.DOOR_ITEM);output.accept(MachineContent.SIGNAL_ITEM);AddedContent.add_main(output::accept);
            }).build());
    }
    public TrainUtils(IEventBus bus) { MachineContent.init(); NextContent.init(bus); AddedContent.init(); SpeedometerMovement.init(bus); BLOCKS.register(bus); ITEMS.register(bus); ENTITIES.register(bus); TABS.register(bus);
        bus.addListener(PaperNetwork::register);bus.addListener(StationNetwork::register);bus.addListener(UtilityNetwork::register);
        var gameBus=net.neoforged.neoforge.common.NeoForge.EVENT_BUS;if(Boolean.getBoolean("trainutils.smokeRestored"))gameBus.addListener(NativeSpeedFixture::tick);gameBus.addListener(ExpansionEvents::playerTick);gameBus.addListener(ExpansionEvents::livingTick);gameBus.addListener(ExpansionEvents::interact);gameBus.addListener(net.neoforged.bus.api.EventPriority.LOWEST,ExpansionEvents::chat);
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(this::feedCat);
    }
    private void feedCat(net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.EntityInteract event) {
        if(event.getTarget() instanceof net.minecraft.world.entity.player.Player target && event.getItemStack().is(CHECKER.get())) {
            var result=CHECKER.get().interactLivingEntity(event.getItemStack(),event.getEntity(),target,event.getHand());
            event.setCancellationResult(result);event.setCanceled(true);return;
        }
        if(event.getTarget() instanceof net.minecraft.world.entity.animal.Cat cat && event.getItemStack().is(STJ.get())) {
            var result=STJ.get().interactLivingEntity(event.getItemStack(),event.getEntity(),cat,event.getHand());
            event.setCancellationResult(result);event.setCanceled(true);
        }
    }
}
