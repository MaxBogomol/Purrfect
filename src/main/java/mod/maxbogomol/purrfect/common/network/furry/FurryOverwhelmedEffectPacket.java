package mod.maxbogomol.purrfect.common.network.furry;

import mod.maxbogomol.fluffy_fur.client.particle.ParticleBuilder;
import mod.maxbogomol.fluffy_fur.client.particle.data.ColorParticleData;
import mod.maxbogomol.fluffy_fur.client.particle.data.GenericParticleData;
import mod.maxbogomol.fluffy_fur.client.particle.data.SpinParticleData;
import mod.maxbogomol.fluffy_fur.common.easing.Easing;
import mod.maxbogomol.fluffy_fur.common.network.ClientPacket;
import mod.maxbogomol.fluffy_fur.registry.client.FluffyFurRenderTypes;
import mod.maxbogomol.purrfect.registry.client.PurrfectParticles;
import mod.maxbogomol.wizards_reborn.WizardsReborn;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.simple.SimpleChannel;

import java.awt.*;
import java.util.UUID;
import java.util.function.Supplier;

public class FurryOverwhelmedEffectPacket extends ClientPacket {
    private final UUID uuid;
    private final float r, g, b;

    public FurryOverwhelmedEffectPacket(UUID uuid, float r, float g, float b) {
        this.uuid = uuid;
        this.r = r;
        this.g = g;
        this.b = b;
    }

    public FurryOverwhelmedEffectPacket(UUID uuid, Color color) {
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
            ParticleBuilder.create(PurrfectParticles.OVERWHELMED)
                    .setRenderType(random.nextBoolean() ? FluffyFurRenderTypes.TRANSLUCENT_PARTICLE : FluffyFurRenderTypes.ADDITIVE_PARTICLE)
                    .setColorData(ColorParticleData.create(r, g, b).build())
                    .setTransparencyData(GenericParticleData.create(0.1f, 0.4f, 0).setEasing(Easing.QUINTIC_IN_OUT).build())
                    .setScaleData(GenericParticleData.create(0.1f, 0.3f, 0).setEasing(Easing.QUINTIC_IN_OUT).build())
                    .setSpinData(SpinParticleData.create().randomOffset().randomSpin(0.25f).build())
                    .setLifetime(35, 40)
                    .randomVelocity(0.05f)
                    .flatRandomOffset(player.getBbWidth(), player.getBbWidth(), player.getBbWidth())
                    .spawn(player.level(), player.getX(), player.getY() + player.getEyeHeight(), player.getZ());
        }
    }

    public static void register(SimpleChannel instance, int index) {
        instance.registerMessage(index, FurryOverwhelmedEffectPacket.class, FurryOverwhelmedEffectPacket::encode, FurryOverwhelmedEffectPacket::decode, FurryOverwhelmedEffectPacket::handle);
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeUUID(uuid);
        buf.writeFloat(r);
        buf.writeFloat(g);
        buf.writeFloat(b);
    }

    public static FurryOverwhelmedEffectPacket decode(FriendlyByteBuf buf) {
        return new FurryOverwhelmedEffectPacket(buf.readUUID(), buf.readFloat(), buf.readFloat(), buf.readFloat());
    }
}
