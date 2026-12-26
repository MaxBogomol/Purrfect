package mod.maxbogomol.purrfect.common.mobeffect;

import mod.maxbogomol.fluffy_fur.client.particle.ParticleBuilder;
import mod.maxbogomol.fluffy_fur.client.particle.data.ColorParticleData;
import mod.maxbogomol.fluffy_fur.client.particle.data.GenericParticleData;
import mod.maxbogomol.fluffy_fur.client.particle.data.SpinParticleData;
import mod.maxbogomol.fluffy_fur.common.easing.Easing;
import mod.maxbogomol.fluffy_fur.registry.client.FluffyFurRenderTypes;
import mod.maxbogomol.purrfect.common.furry.FurryExcitementHandler;
import mod.maxbogomol.purrfect.registry.client.PurrfectParticles;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;

import java.awt.*;
import java.util.Random;

public class OverwhelmedMobEffect extends MobEffect {
    public static final Random random = new Random();

    public OverwhelmedMobEffect() {
        super(MobEffectCategory.BENEFICIAL, 0xfcfadd);
        addAttributeModifier(Attributes.MOVEMENT_SPEED, "5749BE66-48D3-4B96-A0BF-7C45D75C2B93", -0.5f, AttributeModifier.Operation.MULTIPLY_TOTAL);
        addAttributeModifier(Attributes.ATTACK_SPEED, "47BBF163-FD3F-409C-B44E-5C3B35845203", -0.5f, AttributeModifier.Operation.MULTIPLY_TOTAL);
    }

    @Override
    public void applyEffectTick(LivingEntity livingEntity, int amplifier) {
        if (livingEntity.level().isClientSide()) {
            if (random.nextFloat() < 0.08f) {
                ParticleBuilder.create(PurrfectParticles.OVERWHELMED)
                        .setRenderType(random.nextBoolean() ? FluffyFurRenderTypes.TRANSLUCENT_PARTICLE : FluffyFurRenderTypes.ADDITIVE_PARTICLE)
                        .setColorData(ColorParticleData.create(new Color(DyeColor.PURPLE.getMapColor().col)).build())
                        .setTransparencyData(GenericParticleData.create(0.1f, 0.4f, 0).setEasing(Easing.QUINTIC_IN_OUT).build())
                        .setScaleData(GenericParticleData.create(0.1f, 0.3f, 0).setEasing(Easing.QUINTIC_IN_OUT).build())
                        .setSpinData(SpinParticleData.create().randomOffset().randomSpin(0.25f).build())
                        .setLifetime(35, 40)
                        .randomVelocity(0.05f)
                        .flatRandomOffset(livingEntity.getBbWidth(), livingEntity.getBbWidth(), livingEntity.getBbWidth())
                        .spawn(livingEntity.level(), livingEntity.getX(), livingEntity.getY() + livingEntity.getEyeHeight(), livingEntity.getZ());
            }
        } else {
            if (livingEntity instanceof Player player) {
                if (random.nextFloat() < 0.2f) {
                    int interval = 10;
                    if (livingEntity.level().getGameTime() % interval == 0) {
                        FurryExcitementHandler.showExcitedEffect(player);
                        FurryExcitementHandler.playExcitedSound(player);
                    }
                }
            }
        }
    }

    @Override
    public boolean isDurationEffectTick(int duration, int amplifier) {
        return true;
    }
}
