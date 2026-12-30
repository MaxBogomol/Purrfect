package mod.maxbogomol.purrfect.common.furry;

import mod.maxbogomol.fluffy_fur.common.block.plush.PlushBlock;
import mod.maxbogomol.purrfect.common.capability.IFurryPlayer;
import mod.maxbogomol.purrfect.common.network.PurrfectPacketHandler;
import mod.maxbogomol.purrfect.common.network.furry.FurryExcitedEffectPacket;
import mod.maxbogomol.purrfect.common.network.furry.FurryOverwhelmedEffectPacket;
import mod.maxbogomol.purrfect.common.network.furry.FurryPlayerUpdatePacket;
import mod.maxbogomol.purrfect.registry.common.PurrfectMobEffects;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

public class FurryExcitementHandler {
    public static int MIN_OVERWHELMED = 2500;
    public static int MAX_OVERWHELMED = 3000;
    public static int STANDARD_EXCITEMENT_COOLDOWN = 100;
    public static int OVERWHELMED_EXCITEMENT_COOLDOWN = 1100;
    public static int EXCITED_EFFECT_STEP = 100;

    public static Color overwhelmedColor = new Color(163, 82, 163);

    public static final Random random = new Random();

    public static List<SoundEvent> standardExcitedSounds = new ArrayList<>();

    public static void levelTick(TickEvent.LevelTickEvent event) {
        Level level = event.level;
        if (!level.isClientSide()) {
            for (Player player : level.players()) {
                if (getExcitement(player) >= MIN_OVERWHELMED) {
                    if (!player.hasEffect(PurrfectMobEffects.OVERWHELMED.get())) {
                        player.addEffect(new MobEffectInstance(PurrfectMobEffects.OVERWHELMED.get(), -1, 0, false, false, true));
                        if (getExcitementCooldown(player) < OVERWHELMED_EXCITEMENT_COOLDOWN) {
                            setExcitementCooldown(player, OVERWHELMED_EXCITEMENT_COOLDOWN);
                        }
                    }
                } else {
                    if (player.hasEffect(PurrfectMobEffects.OVERWHELMED.get())) {
                        player.removeEffect(PurrfectMobEffects.OVERWHELMED.get());
                    }
                }

                if (!isExcitedCooldown(player)) {
                    if (isExcited(player)) {
                        removeExcitement(player, 2);
                    }
                } else {
                    removeExcitementCooldown(player, 1);
                }
            }
        }
    }

    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        Level level = event.getLevel();
        if (!level.isClientSide()) {
            Player player = event.getEntity();
            BlockPos pos = event.getPos();
            BlockState blockState = level.getBlockState(pos);
            if (blockState.getBlock() instanceof PlushBlock) {
                if (FurryExcitementHandler.canAddExcitement(player)) {
                    FurryExcitementHandler.addExcitementWithEffect(player, 5);
                    FurryExcitementHandler.setExcitementCooldown(player);
                }
            }
        }
    }

    public static boolean canAddExcitement(Player player) {
        return getExcitement(player) <= MAX_OVERWHELMED;
    }

    public static void addExcitementWithEffect(Player player, float excitement) {
        float firstExcitement = getExcitement(player) % EXCITED_EFFECT_STEP;
        addExcitement(player, excitement);
        if (firstExcitement + excitement >= EXCITED_EFFECT_STEP) {
            FurryExcitementHandler.showExcitedEffect(player);
            FurryExcitementHandler.playExcitedSound(player);
        }
    }

    public static void setExcitementCooldown(Player player) {
        setExcitementCooldown(player, STANDARD_EXCITEMENT_COOLDOWN);
    }

    public static void showExcitedEffect(Player player) {
        float excitement = FurryExcitementHandler.getExcitement(player);
        float g = excitement / MAX_OVERWHELMED;
        g = 1.0f - g;
        g = Mth.clamp(g, 0.0f, 1.0f);
        PurrfectPacketHandler.sendToTracking(player.level(), player.blockPosition(), new FurryExcitedEffectPacket(player.getUUID(), 1.0f, g, 0));
    }

    public static void playExcitedSound(Player player) {
        setStandardExcitedSounds();
        SoundEvent soundEvent = standardExcitedSounds.get(random.nextInt(0, standardExcitedSounds.size()));
        player.level().playSound(null, player.getX(), player.getY() + player.getEyeHeight(), player.getZ(), soundEvent, SoundSource.PLAYERS, 1.0f, 1.0f);
    }

    public static void showOverwhelmedEffect(Player player) {
        PurrfectPacketHandler.sendToTracking(player.level(), player.blockPosition(), new FurryOverwhelmedEffectPacket(player.getUUID(), overwhelmedColor));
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
