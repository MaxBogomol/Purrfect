package mod.maxbogomol.purrfect.common.item.equipment;

import mod.maxbogomol.purrfect.common.network.PurrfectPacketHandler;
import mod.maxbogomol.purrfect.common.network.furry.FurryExcitedEffectPacket;
import mod.maxbogomol.purrfect.registry.common.PurrfectSounds;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class ClickerItem extends Item {
    public static Random random = new Random();

    public ClickerItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);

        if (!level.isClientSide) {
            SoundEvent soundEvent = PurrfectSounds.CLICKER_CLICK_PRESS.get();
            level.playSound(null, player.getX(), player.getY() + (player.getBbHeight() / 2f), player.getZ(), soundEvent, SoundSource.PLAYERS, 1.0f, 1.0f);
            PurrfectPacketHandler.sendToTracking(level, player.blockPosition(), new FurryExcitedEffectPacket(player.getUUID(), new Color(DyeColor.YELLOW.getMapColor().col)));
        }

        player.startUsingItem(hand);
        return InteractionResultHolder.pass(stack);
    }

    @Override
    public void releaseUsing(ItemStack stack, Level level, LivingEntity livingEntity, int timeLeft) {
        if (!level.isClientSide) {
            if (livingEntity instanceof Player player) {
                SoundEvent soundEvent = PurrfectSounds.CLICKER_CLICK_RELEASE.get();
                level.playSound(null, player.getX(), player.getY() + (player.getBbHeight() / 2f), player.getZ(), soundEvent, SoundSource.PLAYERS, 1.0f, 1.0f);

                List<SoundEvent> sounds = new ArrayList<>();
                sounds.add(SoundEvents.CAT_BEG_FOR_FOOD);
                sounds.add(SoundEvents.CAT_PURR);
                sounds.add(SoundEvents.CAT_PURREOW);
                sounds.add(SoundEvents.WOLF_PANT);
                sounds.add(SoundEvents.WOLF_WHINE);
                sounds.add(SoundEvents.FOX_SLEEP);
                sounds.add(SoundEvents.FOX_SNIFF);
                level.playSound(null, player.getX(), player.getY() + player.getEyeHeight(), player.getZ(), sounds.get(random.nextInt(0, sounds.size())), SoundSource.PLAYERS, 1.0f, 1.0f);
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
            return livingEntity.getUseItem().getUseDuration() > 0;
        }
        return false;
    }
}
