package mod.maxbogomol.purrfect.common.mobeffect;

import mod.maxbogomol.purrfect.common.furry.FurryExcitementHandler;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;

import java.util.Random;

public class OverwhelmedMobEffect extends MobEffect {
    public static final Random random = new Random();

    public OverwhelmedMobEffect() {
        super(MobEffectCategory.BENEFICIAL, 0xa352a3);
        addAttributeModifier(Attributes.MOVEMENT_SPEED, "5749BE66-48D3-4B96-A0BF-7C45D75C2B93", -0.5f, AttributeModifier.Operation.MULTIPLY_TOTAL);
        addAttributeModifier(Attributes.ATTACK_SPEED, "47BBF163-FD3F-409C-B44E-5C3B35845203", -0.5f, AttributeModifier.Operation.MULTIPLY_TOTAL);
    }

    @Override
    public void applyEffectTick(LivingEntity livingEntity, int amplifier) {
        if (livingEntity instanceof Player player) {
            if (!player.level().isClientSide()) {
                if (random.nextFloat() < 0.08f) {
                    FurryExcitementHandler.showOverwhelmedEffect(player);
                }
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
