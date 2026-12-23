package mod.maxbogomol.purrfect.common.furry;

import mod.maxbogomol.fluffy_fur.client.particle.ParticleBuilder;
import mod.maxbogomol.fluffy_fur.client.particle.data.ColorParticleData;
import mod.maxbogomol.fluffy_fur.client.particle.data.GenericParticleData;
import mod.maxbogomol.fluffy_fur.client.particle.data.SpinParticleData;
import mod.maxbogomol.fluffy_fur.common.easing.Easing;
import mod.maxbogomol.fluffy_fur.registry.client.FluffyFurRenderTypes;
import mod.maxbogomol.purrfect.common.capability.IFurryPlayer;
import mod.maxbogomol.purrfect.common.network.PurrfectPacketHandler;
import mod.maxbogomol.purrfect.common.network.furry.FurryExcitedEffectPacket;
import mod.maxbogomol.purrfect.common.network.furry.FurryPlayerUpdatePacket;
import mod.maxbogomol.purrfect.registry.client.PurrfectParticles;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.TickEvent;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

public class FurryExcitementHandler {
    public static final Random random = new Random();

    public static List<SoundEvent> standardExcitedSounds = new ArrayList<>();

    public static void levelTick(TickEvent.LevelTickEvent event) {
        Level level = event.level;
        if (!level.isClientSide()) {
            for (Player player : level.players()) {
                if (!isExcitedCooldown(player)) {
                    if (isExcited(player)) {
                        removeExcitement(player, 10);
                    }
                } else {
                    removeExcitementCooldown(player, 1);
                }
            }
        } else {
            for (Player player : level.players()) {
                if (getExcitement(player) >= 1000) {
                    if (random.nextFloat() < 0.08f) {
                        ParticleBuilder.create(PurrfectParticles.OVERWHELMED)
                                .setRenderType(random.nextBoolean() ? FluffyFurRenderTypes.TRANSLUCENT_PARTICLE : FluffyFurRenderTypes.ADDITIVE_PARTICLE)
                                .setColorData(ColorParticleData.create(new Color(DyeColor.PURPLE.getMapColor().col)).build())
                                .setTransparencyData(GenericParticleData.create(0.1f, 0.4f, 0).setEasing(Easing.QUINTIC_IN_OUT).build())
                                .setScaleData(GenericParticleData.create(0.1f, 0.3f, 0).setEasing(Easing.QUINTIC_IN_OUT).build())
                                .setSpinData(SpinParticleData.create().randomOffset().randomSpin(0.25f).build())
                                .setLifetime(35, 40)
                                .randomVelocity(0.05f)
                                .flatRandomOffset(player.getBbWidth(), player.getBbWidth(), player.getBbWidth())
                                .spawn(player.level(), player.getX(), player.getY() + player.getEyeHeight(), player.getZ());
                    }
                }
            }
        }
    }

    public static void addExcitementWithEffect(Player player, float excitement) {
        float firstExcitement = getExcitement(player) % 100;
        addExcitement(player, excitement);
        if (firstExcitement + excitement >= 100) {
            FurryExcitementHandler.showExcitedEffect(player);
            FurryExcitementHandler.playExcitedSound(player);
        }
    }

    public static void showExcitedEffect(Player player) {
        float excitement = FurryExcitementHandler.getExcitement(player);
        float g = excitement / 1000f;
        g = 1.0f - g;
        g = Mth.clamp(g, 0.0f, 1.0f);
        PurrfectPacketHandler.sendToTracking(player.level(), player.blockPosition(), new FurryExcitedEffectPacket(player.getUUID(), 1.0f, g, 0));
    }

    public static void playExcitedSound(Player player) {
        setStandardExcitedSounds();
        SoundEvent soundEvent = standardExcitedSounds.get(random.nextInt(0, standardExcitedSounds.size()));
        player.level().playSound(null, player.getX(), player.getY() + player.getEyeHeight(), player.getZ(), soundEvent, SoundSource.PLAYERS, 1.0f, 1.0f);
    }

    public static void setStandardExcitedSounds() {
        if (standardExcitedSounds.isEmpty()) {
            standardExcitedSounds.add(SoundEvents.CAT_BEG_FOR_FOOD);
            standardExcitedSounds.add(SoundEvents.CAT_PURR);
            standardExcitedSounds.add(SoundEvents.CAT_PURREOW);
            standardExcitedSounds.add(SoundEvents.WOLF_PANT);
            standardExcitedSounds.add(SoundEvents.WOLF_WHINE);
            standardExcitedSounds.add(SoundEvents.FOX_SLEEP);
            standardExcitedSounds.add(SoundEvents.FOX_SNIFF);
        }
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

            PurrfectPacketHandler.sendTo(player, new FurryPlayerUpdatePacket(player));
            for (ServerPlayer serverPlayer : player.getServer().getPlayerList().getPlayers()) {
                PurrfectPacketHandler.sendTo(serverPlayer, new FurryPlayerUpdatePacket(player));
            }
        });
    }

    public static void removeExcitement(Player player, float excitement) {
        player.getCapability(IFurryPlayer.INSTANCE, null).ifPresent((s) -> {
            s.removeExcitement(excitement);

            PurrfectPacketHandler.sendTo(player, new FurryPlayerUpdatePacket(player));
            for (ServerPlayer serverPlayer : player.getServer().getPlayerList().getPlayers()) {
                PurrfectPacketHandler.sendTo(serverPlayer, new FurryPlayerUpdatePacket(player));
            }
        });
    }

    public static void setExcitement(Player player, float excitement) {
        player.getCapability(IFurryPlayer.INSTANCE, null).ifPresent((s) -> {
            s.setExcitement(excitement);

            PurrfectPacketHandler.sendTo(player, new FurryPlayerUpdatePacket(player));
            for (ServerPlayer serverPlayer : player.getServer().getPlayerList().getPlayers()) {
                PurrfectPacketHandler.sendTo(serverPlayer, new FurryPlayerUpdatePacket(player));
            }
        });
    }

    public static float getExcitement(Player player) {
        AtomicReference<Float> excitement = new AtomicReference<>((float) 0);
        player.getCapability(IFurryPlayer.INSTANCE, null).ifPresent((s) -> {
            excitement.set(s.getExcitement());
        });
        return excitement.get();
    }

    public static boolean isExcitedCooldown(Player player) {
        AtomicBoolean isExcitedCooldown = new AtomicBoolean(false);
        player.getCapability(IFurryPlayer.INSTANCE, null).ifPresent((s) -> {
            isExcitedCooldown.set(s.isExcitedCooldown());
        });
        return isExcitedCooldown.get();
    }

    public static void addExcitementCooldown(Player player, float cooldown) {
        player.getCapability(IFurryPlayer.INSTANCE, null).ifPresent((s) -> {
            s.addExcitementCooldown(cooldown);

            PurrfectPacketHandler.sendTo(player, new FurryPlayerUpdatePacket(player));
            for (ServerPlayer serverPlayer : player.getServer().getPlayerList().getPlayers()) {
                PurrfectPacketHandler.sendTo(serverPlayer, new FurryPlayerUpdatePacket(player));
            }
        });
    }

    public static void removeExcitementCooldown(Player player, float cooldown) {
        player.getCapability(IFurryPlayer.INSTANCE, null).ifPresent((s) -> {
            s.removeExcitementCooldown(cooldown);

            PurrfectPacketHandler.sendTo(player, new FurryPlayerUpdatePacket(player));
            for (ServerPlayer serverPlayer : player.getServer().getPlayerList().getPlayers()) {
                PurrfectPacketHandler.sendTo(serverPlayer, new FurryPlayerUpdatePacket(player));
            }
        });
    }

    public static void setExcitementCooldown(Player player, float cooldown) {
        player.getCapability(IFurryPlayer.INSTANCE, null).ifPresent((s) -> {
            s.setExcitementCooldown(cooldown);

            PurrfectPacketHandler.sendTo(player, new FurryPlayerUpdatePacket(player));
            for (ServerPlayer serverPlayer : player.getServer().getPlayerList().getPlayers()) {
                PurrfectPacketHandler.sendTo(serverPlayer, new FurryPlayerUpdatePacket(player));
            }
        });
    }

    public static float getExcitementCooldown(Player player) {
        AtomicReference<Float> excitementCooldown = new AtomicReference<>((float) 0);
        player.getCapability(IFurryPlayer.INSTANCE, null).ifPresent((s) -> {
            excitementCooldown.set(s.getExcitementCooldown());
        });
        return excitementCooldown.get();
    }
}
