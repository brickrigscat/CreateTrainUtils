package dev.dylan.trainutils.client;
import dev.dylan.trainutils.TrainUtils;
import net.createmod.ponder.foundation.PonderIndex;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.*;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

@Mod(value=TrainUtils.ID,dist=Dist.CLIENT)
public final class ClientInit {
    public static final net.neoforged.neoforge.common.ModConfigSpec SPEC;
    public static final net.neoforged.neoforge.common.ModConfigSpec.BooleanValue SHOW_TIPS;
    public static final net.neoforged.neoforge.common.ModConfigSpec.BooleanValue SPEAKER_VOICE;
    static {
        var builder = new net.neoforged.neoforge.common.ModConfigSpec.Builder();
        SHOW_TIPS=builder.comment("Show instructions in Train Utils settings. Secret version button is in Mods > Train Utils > Config.").define("showInstructions",true);
        SPEAKER_VOICE=builder.comment("Read nearby announcement speaker messages aloud using the local narrator engine.").define("speakerVoice",true);
        SPEC=builder.build();
    }
    public ClientInit(IEventBus bus,ModContainer container) {
 dev.dylan.trainutils.PaperNetwork.openClient=p->net.minecraft.client.Minecraft.getInstance().setScreen(new PaperScreen(p));
        dev.dylan.trainutils.UtilityNetwork.openClient=p->net.minecraft.client.Minecraft.getInstance().setScreen(new UtilityScreen(p));
        dev.dylan.trainutils.StationNetwork.openClient=StationClient::open;
        dev.dylan.trainutils.StationNetwork.speakClient=StationClient::speak;
        container.registerConfig(net.neoforged.fml.config.ModConfig.Type.CLIENT,SPEC);
        container.registerExtensionPoint(IConfigScreenFactory.class,(mc,parent)->new TrainUtilsScreen(parent));
        bus.addListener(this::setup);
        dev.dylan.trainutils.SpeedNetwork.client=SpeedometerRenderer::receive;
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(NextClient::before);net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(NextClient::pose);net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(NextClient::after);
        bus.addListener(this::renderers);
        bus.addListener(this::models);bus.addListener(TerraColors::blocks);bus.addListener(TerraColors::items);
        if(Boolean.getBoolean("trainutils.smoke")){if(Boolean.getBoolean("trainutils.smokeRestored"))net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(RestoredSmoke::tick);else if(Boolean.getBoolean("trainutils.smokeBoard"))net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(BoardSmoke::tick);else if(Boolean.getBoolean("trainutils.smokeMachines"))net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(MachineSmoke::tick);else if(Boolean.getBoolean("trainutils.smokeNextOnly"))net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(NextSmoke::tick);else net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(ClientSmoke::tick);}
    }
    private void setup(FMLClientSetupEvent e) {
        PonderIndex.addPlugin(new TrainUtilsPonder());
        e.enqueueWork(() -> net.createmod.catnip.config.ui.BaseConfigScreen.setDefaultActionFor(TrainUtils.ID, base -> base.withSpecs(SPEC,null,null)));
    }
    private void renderers(EntityRenderersEvent.RegisterRenderers e) {e.registerBlockEntityRenderer(dev.dylan.trainutils.SpeedometerMovement.ENTITY.get(),SpeedometerRenderer::new);e.registerBlockEntityRenderer(dev.dylan.trainutils.MachineContent.ENTITY.get(),MachineRenderer::new); e.registerBlockEntityRenderer(TrainUtils.TENBA_ENTITY.get(),TenbaRenderer::new);e.registerBlockEntityRenderer(dev.dylan.trainutils.NextContent.INFO_ENTITY.get(),InfoRenderer::new); }
    private void models(ModelEvent.RegisterAdditional e) {for(String part:new String[]{"board_screen","board_trim"})e.register(ModelResourceLocation.standalone(TrainUtils.id("block/"+part)));for(String name:new String[]{"fan_rotor","cracker_left","cracker_right","tap_handle","signal_pole","signal_head","signal_arm","door_rotor"})e.register(ModelResourceLocation.standalone(TrainUtils.id("block/"+name))); e.register(ModelResourceLocation.standalone(TrainUtils.id("block/turn_tenba_rotor"))); e.register(ModelResourceLocation.standalone(TrainUtils.id("block/turn_tenba"))); e.register(ModelResourceLocation.standalone(TrainUtils.id("block/turn_tenba_open"))); }
}
