package mod.maxbogomol.purrfect.common.item.equipment;

import mod.maxbogomol.purrfect.common.furry.FurryExcitementHandler;
import mod.maxbogomol.purrfect.registry.common.PurrfectSounds;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class ClickerItem extends Item {
    public ClickerItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);

        if (!level.isClientSide) {
            SoundEvent soundEvent = PurrfectSounds.CLICKER_CLICK_PRESS.get();
            level.playSound(null, player.getX(), player.getY() + (player.getBbHeight() / 2f), player.getZ(), soundEvent, SoundSource.PLAYERS, 1.0f, 1.0f);

            if (FurryExcitementHandler.canAddExcitement(player)) {
                FurryExcitementHandler.showExcitedEffect(player);
                FurryExcitementHandler.addExcitement(player, 50);
                FurryExcitementHandler.setExcitementCooldown(player);
            }
        }

        player.startUsingItem(hand);
        return InteractionResultHolder.pass(stack);
    }

    @Override
    public void releaseUsing(ItemStack stack, Level level, LivingEntity livingEntity, int timeLeft) {
        if (!level.isClientSide) {
            if (livingEntity instanceof Player player) {
                if (livingEntity.getUseItem().getUseDuration() - livingEntity.getUseItemRemainingTicks() <= 200) {
                    SoundEvent soundEvent = PurrfectSounds.CLICKER_CLICK_RELEASE.get();
                    level.playSound(null, player.getX(), player.getY() + (player.getBbHeight() / 2f), player.getZ(), soundEvent, SoundSource.PLAYERS, 1.0f, 1.0f);

                    if (FurryExcitementHandler.canAddExcitement(player)) {
                        FurryExcitementHandler.playExcitedSound(player);
                        FurryExcitementHandler.addExcitement(player, 50);
                        FurryExcitementHandler.setExcitementCooldown(player);
                    }
                }
            }
        }
    }

    @Override
    public int getUseDuration(ItemStack stack) {
        return 72000;
    }

    @OnlyIn(Dist.CLIENT)
    public static boolean isActive(ItemStack stack, LivingEntity livingEntity) {
        if (livingEntity != null && livingEntity.getUseItem().equals(stack)) {
            return livingEntity.getUseItem().getUseDuration() - livingEntity.getUseItemRemainingTicks() > 0;
        }
        return false;
    }
}
