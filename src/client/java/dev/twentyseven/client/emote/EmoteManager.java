package dev.twentyseven.client.emote;

import dev.twentyseven.client.music.MusicManager;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.Hand;

import java.util.List;

public final class EmoteManager {
    public record Emote(String name, String songSearch) { }
    private static final List<Emote> EMOTES = List.of(
            new Emote("Renegade", "renegade K CAMP"), new Emote("Savage Love", "savage love Jawsh 685"),
            new Emote("Say So", "say so Doja Cat"), new Emote("Blinding Lights", "blinding lights The Weeknd"),
            new Emote("Woah", "woah Krypto9095"), new Emote("Griddy", "right foot creep"),
            new Emote("Orange Justice", "orange justice dance"), new Emote("Floss", "floss dance"),
            new Emote("Take the L", "take the L dance"), new Emote("Shuffle", "shuffle dance"),
            new Emote("Rollie", "rollie A Boogie"), new Emote("Toosie Slide", "toosie slide Drake"),
            new Emote("Waka Waka", "waka waka Shakira"), new Emote("Macarena", "macarena"),
            new Emote("Never Gonna", "never gonna give you up"), new Emote("Sturdy", "sturdy dance"),
            new Emote("Milly Rock", "milly rock 2 milly"), new Emote("Thriller", "thriller Michael Jackson"),
            new Emote("Cupid Shuffle", "cupid shuffle"), new Emote("Chicken Dance", "chicken dance"),
            new Emote("Robot", "robot dance music"), new Emote("Moonwalk", "billie jean Michael Jackson"),
            new Emote("Breakdance", "breakdance music"), new Emote("Hype", "hype dance music"),
            new Emote("Side Step", "side step dance"), new Emote("Heartbeat", "heartbeat dance music"),
            new Emote("Groove", "funk groove"), new Emote("Bounce", "bounce dance music"),
            new Emote("Footwork", "footwork dance music"), new Emote("Wave", "wave dance music"),
            new Emote("Dab", "dab dance"), new Emote("Guitar Solo", "rock guitar solo"),
            new Emote("Headbang", "headbang rock"), new Emote("Victory", "victory dance music"),
            new Emote("Electro Swing", "electro swing music"), new Emote("Disco", "disco dance music")
    );

    private static String activeName = "";
    private static int activeTicks;
    private static int swingTick;

    private EmoteManager() { }
    public static List<Emote> all() { return EMOTES; }
    public static String activeName() { return activeName; }
    public static int activeTicks() { return activeTicks; }

    public static void trigger(Emote emote) {
        activeName = emote.name();
        activeTicks = 100;
        swingTick = 0;
        MusicManager.search(emote.songSearch()).thenAccept(found -> {
            if (!found.isEmpty() && activeName.equals(emote.name())) MusicManager.play(found.get(0));
        });
    }

    public static void tick(MinecraftClient client) {
        if (activeTicks <= 0 || client.player == null) return;
        activeTicks--;
        if (++swingTick >= 9) {
            swingTick = 0;
            client.player.swingHand((activeTicks / 9) % 2 == 0 ? Hand.MAIN_HAND : Hand.OFF_HAND);
        }
        if (activeTicks == 0) activeName = "";
    }
}
