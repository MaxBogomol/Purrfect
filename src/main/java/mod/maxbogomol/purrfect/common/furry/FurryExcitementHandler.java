package mod.maxbogomol.purrfect.common.furry;

import mod.maxbogomol.purrfect.common.capability.IFurryPlayer;
import mod.maxbogomol.purrfect.common.network.PurrfectPacketHandler;
import mod.maxbogomol.purrfect.common.network.furry.FurryExcitedEffectPacket;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.TickEvent;

import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

public class FurryExcitementHandler {
    public static void levelTick(TickEvent.LevelTickEvent event) {
        Level level = event.level;
        if (!level.isClientSide()) {
            for (Player player : level.players()) {
                if (isExcited(player)) {
                    removeExcitement(player, 10);
                }
            }
        }
    }

    public static void showExcitementEffect(Player player) {
        float excitement = FurryExcitementHandler.getExcitement(player);
        float g = excitement / 1000f;
        g = 1.0f - g;
        g = Mth.clamp(g, 0.0f, 1.0f);
        PurrfectPacketHandler.sendToTracking(player.level(), player.blockPosition(), new FurryExcitedEffectPacket(player.getUUID(), 1.0f, g, 0));
    }

    public static boolean isExcited(Player player) {
        AtomicBoolean isExcited = new AtomicBoolean(false);
        player.getCapability(IFurryPlayer.INSTANCE, null).ifPresent((s) -> {
            isExcited.set(s.isExcited());
        });
        return isExcited.get();
    }

    public static void addExcitement(Player player, float excitement) {
        player.getCapability(IFurryPlayer.INSTANCE, null).ifPresent((s) -> {
            s.addExcitement(excitement);
        });
    }

    public static void removeExcitement(Player player, float excitement) {
        player.getCapability(IFurryPlayer.INSTANCE, null).ifPresent((s) -> {
            s.removeExcitement(excitement);
        });
    }

    public static void setExcitement(Player player, float excitement) {
        player.getCapability(IFurryPlayer.INSTANCE, null).ifPresent((s) -> {
            s.setExcitement(excitement);
        });
    }

    public static float getExcitement(Player player) {
        AtomicReference<Float> excitement = new AtomicReference<>((float) 0);
        player.getCapability(IFurryPlayer.INSTANCE, null).ifPresent((s) -> {
            excitement.set(s.getExcitement());
        });
        return excitement.get();
    }
}
