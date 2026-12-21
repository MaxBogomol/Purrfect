package mod.maxbogomol.purrfect.common.network.furry;

import mod.maxbogomol.fluffy_fur.client.particle.GenericParticle;
import mod.maxbogomol.fluffy_fur.client.particle.ParticleBuilder;
import mod.maxbogomol.fluffy_fur.client.particle.behavior.ParticleBehavior;
import mod.maxbogomol.fluffy_fur.client.particle.data.ColorParticleData;
import mod.maxbogomol.fluffy_fur.client.particle.data.GenericParticleData;
import mod.maxbogomol.fluffy_fur.client.particle.data.SpinParticleData;
import mod.maxbogomol.fluffy_fur.common.easing.Easing;
import mod.maxbogomol.fluffy_fur.common.network.ClientPacket;
import mod.maxbogomol.purrfect.registry.client.PurrfectParticles;
import mod.maxbogomol.wizards_reborn.WizardsReborn;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.simple.SimpleChannel;

import java.awt.*;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.function.Supplier;

public class FurryExcitedEffectPacket extends ClientPacket {
    private final UUID uuid;
    private final float r, g, b;

    public FurryExcitedEffectPacket(UUID uuid, float r, float g, float b) {
        this.uuid = uuid;
        this.r = r;
        this.g = g;
        this.b = b;
    }

    public FurryExcitedEffectPacket(UUID uuid, Color color) {
        this.uuid = uuid;
        this.r = color.getRed() / 255f;
        this.g = color.getGreen() / 255f;
        this.b = color.getBlue() / 255f;
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void execute(Supplier<NetworkEvent.Context> context) {
        Level level = WizardsReborn.proxy.getLevel();
        Player player = level.getPlayerByUUID(uuid);
        if (player != null) {
            float offset = (player.getBbWidth() / 2f) + 0.2f;
            boolean right = random.nextBoolean();

            Player finalPlayer = player;
            final Consumer<GenericParticle> playerTarget = p -> {
                Vec3 playerPos = finalPlayer.position();
                playerPos = playerPos.add(0, player.getEyeHeight(), 0);
                p.setPosition(playerPos);
            };

            ParticleBuilder.create(PurrfectParticles.EXCITED)
                    .setBehavior(ParticleBehavior.create()
                            .setXSpinData(SpinParticleData.create().randomOffsetDegrees(-5, 5).build())
                            .setYSpinData(SpinParticleData.create().setSpinOffsetDegrees(right ? 25 : -25).randomOffsetDegrees(-15, 15).build())
                            .setZSpinData(SpinParticleData.create().setSpinOffsetDegrees(right ? 0 : 180).randomOffsetDegrees(-10, 10).randomSpin(0.01f).build())
                            .setXOffsetData(GenericParticleData.create(offset).build())
                            .enableCamera()
                            .build())
                    .setColorData(ColorParticleData.create(r, g, b).build())
                    .setTransparencyData(GenericParticleData.create(0.1f, 0.4f, 0).setEasing(Easing.QUINTIC_IN_OUT).build())
                    .setScaleData(GenericParticleData.create(0.05f, 0.3f, 0.1f).setEasing(Easing.QUINTIC_IN_OUT).build())
                    .addRenderActor(playerTarget)
                    .setLifetime(15, 5)
                    .spawn(level, player.getX(), player.getY() + player.getEyeHeight(), player.getZ());
        }
    }

    public static void register(SimpleChannel instance, int index) {
        instance.registerMessage(index, FurryExcitedEffectPacket.class, FurryExcitedEffectPacket::encode, FurryExcitedEffectPacket::decode, FurryExcitedEffectPacket::handle);
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeUUID(uuid);
        buf.writeFloat(r);
        buf.writeFloat(g);
        buf.writeFloat(b);
    }

    public static FurryExcitedEffectPacket decode(FriendlyByteBuf buf) {
        return new FurryExcitedEffectPacket(buf.readUUID(), buf.readFloat(), buf.readFloat(), buf.readFloat());
    }
}
