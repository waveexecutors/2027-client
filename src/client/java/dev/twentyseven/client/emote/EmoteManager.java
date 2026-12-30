package dev.twentyseven.client.emote;

import dev.twentyseven.client.music.MusicManager;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.entity.model.PlayerEntityModel;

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

    private static final int DURATION_TICKS = 240;
    private static String activeName = "";
    private static int activeTicks;
    private static int activeIndex;

    private EmoteManager() { }
    public static List<Emote> all() { return EMOTES; }
    public static String activeName() { return activeName; }
    public static int activeTicks() { return activeTicks; }
    public static boolean isActive() { return activeTicks > 0 && !activeName.isEmpty(); }

    public static void trigger(Emote emote) {
        activeName = emote.name();
        activeIndex = EMOTES.indexOf(emote);
        activeTicks = DURATION_TICKS;
        MusicManager.search(emote.songSearch()).thenAccept(found -> {
            if (!found.isEmpty() && activeName.equals(emote.name())) MusicManager.play(found.get(0));
        });
    }

    public static void tick(MinecraftClient client) {
        if (activeTicks <= 0 || client.player == null) return;
        activeTicks--;
        if (activeTicks == 0) activeName = "";
    }

    public static void applyPose(PlayerEntityModel model, float age) {
        if (!isActive()) return;
        float t = (DURATION_TICKS - activeTicks) * 0.20F;
        float a = (float) Math.sin(t);
        float b = (float) Math.sin(t * 2.0F + activeIndex * 0.37F);
        float step = (float) Math.signum(Math.sin(t * 1.35F));
        float bounce = (float) Math.abs(Math.sin(t * 1.7F));
        float phase = activeIndex * 0.37F;
        int style = Math.floorMod(activeIndex, 8);

        model.body.pitch = 0.0F;
        model.body.yaw = 0.0F;
        model.body.roll = 0.0F;
        model.head.pitch = 0.0F;
        model.head.yaw = 0.0F;
        model.rightArm.pitch = 0.0F;
        model.leftArm.pitch = 0.0F;
        model.rightArm.yaw = 0.0F;
        model.leftArm.yaw = 0.0F;
        model.rightArm.roll = 0.0F;
        model.leftArm.roll = 0.0F;
        model.rightLeg.pitch = 0.0F;
        model.leftLeg.pitch = 0.0F;
        model.rightLeg.yaw = 0.0F;
        model.leftLeg.yaw = 0.0F;
        model.rightLeg.roll = 0.0F;
        model.leftLeg.roll = 0.0F;

        switch (style) {
            case 0 -> { // Floss / side-to-side routines
                model.body.roll = a * 0.30F;
                model.rightArm.pitch = -1.35F + b * 0.20F;
                model.leftArm.pitch = -1.35F - b * 0.20F;
                model.rightArm.yaw = 0.70F + a * 0.75F;
                model.leftArm.yaw = -0.70F + a * 0.75F;
                model.rightLeg.pitch = b * 0.55F;
                model.leftLeg.pitch = -b * 0.55F;
            }
            case 1 -> { // Griddy / hype
                model.body.pitch = -0.10F + bounce * 0.10F;
                model.rightArm.pitch = -2.30F + a * 0.45F;
                model.leftArm.pitch = -2.30F - a * 0.45F;
                model.rightArm.roll = -0.30F;
                model.leftArm.roll = 0.30F;
                model.rightLeg.pitch = (float) Math.sin(t * 1.4F) * 0.8F;
                model.leftLeg.pitch = (float) Math.sin(t * 1.4F + Math.PI) * 0.8F;
            }
            case 2 -> { // Robot / sharp locking
                model.body.yaw = step * 0.18F;
                model.body.roll = step * 0.10F;
                model.head.yaw = -step * 0.22F;
                model.rightArm.pitch = -1.65F + step * 0.22F;
                model.leftArm.pitch = -1.65F - step * 0.22F;
                model.rightArm.roll = 0.42F;
                model.leftArm.roll = -0.42F;
                model.rightLeg.pitch = step * 0.18F;
                model.leftLeg.pitch = -step * 0.18F;
            }
            case 3 -> { // Moonwalk / glide illusion
                model.body.pitch = 0.20F;
                model.body.roll = a * 0.08F;
                model.rightArm.pitch = -0.65F + a * 0.16F;
                model.leftArm.pitch = -0.65F - a * 0.16F;
                model.rightLeg.pitch = (float) Math.sin(t * 1.15F) * 0.65F;
                model.leftLeg.pitch = (float) Math.sin(t * 1.15F + Math.PI) * 0.65F;
                model.rightLeg.yaw = 0.13F;
                model.leftLeg.yaw = -0.13F;
            }
            case 4 -> { // Shuffle / footwork
                model.body.yaw = a * 0.22F;
                model.rightArm.pitch = -1.0F + b * 0.45F;
                model.leftArm.pitch = -1.0F - b * 0.45F;
                model.rightArm.roll = 0.22F;
                model.leftArm.roll = -0.22F;
                model.rightLeg.pitch = (float) Math.sin(t * 2.2F) * 0.75F;
                model.leftLeg.pitch = (float) Math.sin(t * 2.2F + Math.PI) * 0.75F;
                model.rightLeg.yaw = a * 0.25F;
                model.leftLeg.yaw = -a * 0.25F;
            }
            case 5 -> { // Dab / arm pose
                model.body.roll = a * 0.12F;
                model.head.pitch = -0.48F;
                model.rightArm.pitch = -2.65F;
                model.rightArm.roll = 0.25F;
                model.leftArm.pitch = -0.45F;
                model.leftArm.roll = -1.00F;
                model.rightLeg.pitch = b * 0.25F;
                model.leftLeg.pitch = -b * 0.25F;
            }
            case 6 -> { // Breakdance / big body movement
                model.body.roll = a * 0.55F;
                model.body.pitch = 0.16F + bounce * 0.10F;
                model.rightArm.pitch = -1.25F + b * 0.4F;
                model.leftArm.pitch = -1.25F - b * 0.4F;
                model.rightArm.roll = -0.60F;
                model.leftArm.roll = 0.60F;
                model.rightLeg.pitch = (float) Math.sin(t * 1.3F) * 1.0F;
                model.leftLeg.pitch = (float) Math.sin(t * 1.3F + Math.PI) * 1.0F;
            }
            default -> { // Disco / victory / headbang
                model.body.roll = a * 0.22F;
                model.body.yaw = b * 0.18F;
                model.head.pitch = (float) Math.sin(t * 2.0F + phase) * 0.18F;
                model.rightArm.pitch = -2.55F + a * 0.35F;
                model.leftArm.pitch = -0.75F - a * 0.35F;
                model.rightArm.roll = 0.30F;
                model.leftArm.roll = -0.75F;
                model.rightLeg.pitch = bounce * 0.55F;
                model.leftLeg.pitch = -bounce * 0.35F;
            }
        }

        // Add a small continuous bounce so every routine moves from head to toe.
        model.body.pivotY = 0.0F + bounce * 0.7F;
        model.head.yaw += (float) Math.sin(t * 0.65F + phase) * 0.07F;
        model.leftSleeve.pitch = model.leftArm.pitch;
        model.leftSleeve.yaw = model.leftArm.yaw;
        model.leftSleeve.roll = model.leftArm.roll;
        model.rightSleeve.pitch = model.rightArm.pitch;
        model.rightSleeve.yaw = model.rightArm.yaw;
        model.rightSleeve.roll = model.rightArm.roll;
        model.jacket.pitch = model.body.pitch;
        model.jacket.yaw = model.body.yaw;
        model.jacket.roll = model.body.roll;
        model.leftPants.pitch = model.leftLeg.pitch;
        model.leftPants.yaw = model.leftLeg.yaw;
        model.leftPants.roll = model.leftLeg.roll;
        model.rightPants.pitch = model.rightLeg.pitch;
        model.rightPants.yaw = model.rightLeg.yaw;
        model.rightPants.roll = model.rightLeg.roll;
    }
}
