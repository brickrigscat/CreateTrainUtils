package dev.dylan.trainutils.client;
import dev.dylan.trainutils.StationNetwork;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
public final class StationClient {
    private static com.mojang.text2speech.Narrator narrator;
    public static int receivedAnnouncements;
    public static String lastAnnouncement="";
    public static void open(StationNetwork.Open p){Minecraft.getInstance().setScreen(new StationScreen(p));}
    public static void speak(StationNetwork.Speak p){
        var mc=Minecraft.getInstance();receivedAnnouncements++;lastAnnouncement=p.text();
        if(mc.player!=null)mc.player.displayClientMessage(Component.literal("[Station] "+p.text()),false);
        if(!ClientInit.SPEAKER_VOICE.get())return;
        try {if(narrator==null)narrator=com.mojang.text2speech.Narrator.getNarrator();if(narrator.active())narrator.say(p.text(),true);}
        catch(Throwable ex){org.slf4j.LoggerFactory.getLogger("trainutils").warn("Station narrator unavailable; announcement shown as text",ex);}
    }
}
