package mod.maxbogomol.purrfect.common.item.equipment;

import com.mojang.authlib.GameProfile;
import mod.maxbogomol.purrfect.common.furry.FurryExcitementHandler;
import mod.maxbogomol.purrfect.registry.common.PurrfectSounds;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;

import java.util.List;
import java.util.UUID;

public class ClickerItem extends Item {
    public ClickerItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);

        if (!level.isClientSide) {
            if (player.isShiftKeyDown() && isBounded(stack)) {
                CompoundTag nbt = stack.getOrCreateTag();
                nbt.putBoolean("bounded", false);
                level.playSound(null, player.position().x(), player.position().y(), player.position().z(), SoundEvents.LEASH_KNOT_BREAK, SoundSource.PLAYERS, 1f, 1.5f);
            }

            SoundEvent soundEvent = PurrfectSounds.CLICKER_CLICK_PRESS.get();
            level.playSound(null, player.getX(), player.getY() + (player.getBbHeight() / 2f), player.getZ(), soundEvent, SoundSource.PLAYERS, 1.0f, 1.0f);

            Player target = player;
            boolean effect = true;
            if (isBounded(stack)) {
                Player pet = getPet(stack, level);
                if (pet != null) {
                    if (Math.sqrt(pet.distanceToSqr(player)) <= 10f) {
                        target = pet;
                    } else {
                        effect = false;
                    }
                }
            }

            if (FurryExcitementHandler.canAddExcitement(target) && effect) {
                FurryExcitementHandler.showExcitedEffect(target);
                FurryExcitementHandler.addExcitement(target, 50);
                FurryExcitementHandler.setExcitementCooldown(target);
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

                    Player target = player;
                    boolean effect = true;
                    if (isBounded(stack)) {
                        Player pet = getPet(stack, level);
                        if (pet != null) {
                            if (Math.sqrt(pet.distanceToSqr(player)) <= 10f) {
                                target = pet;
                            } else {
                                effect = false;
                            }
                        }
                    }

                    if (FurryExcitementHandler.canAddExcitement(target) && effect) {
                        FurryExcitementHandler.playExcitedSound(target);
                        FurryExcitementHandler.addExcitement(target, 50);
                        FurryExcitementHandler.setExcitementCooldown(target);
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

    @Override
    @OnlyIn(Dist.CLIENT)
    public void appendHoverText(ItemStack stack, Level level, List<Component> list, TooltipFlag flags) {
        CompoundTag nbt = stack.getOrCreateTag();
        if (isBounded(stack)) {
            if (nbt.contains("pet")) {
                UUID uuid = nbt.getUUID("pet");
                Component name = getPlayerName(level, uuid);
                list.add(Component.translatable("lore.purrfect.clicker.bound", name).withStyle(ChatFormatting.GRAY));
            }
        }
    }

    public static void onEntityInteract(PlayerInteractEvent.EntityInteract event) {
        Player player = event.getEntity();
        ItemStack stack = event.getItemStack();

        if (stack.getItem() instanceof ClickerItem && event.getTarget() instanceof Player target) {
            if (player.isShiftKeyDown()) {
                if (!event.getLevel().isClientSide) {
                    CompoundTag nbt = stack.getOrCreateTag();
                    nbt.putBoolean("bounded", true);
                    nbt.putUUID("pet", target.getUUID());
                    player.level().playSound(null, target.position().x(), target.position().y(), target.position().z(), SoundEvents.LEASH_KNOT_PLACE, SoundSource.PLAYERS, 1f, 1.5f);
                }
                event.setCanceled(true);
                event.setCancellationResult(InteractionResult.SUCCESS);
            }
        }
    }

    public static boolean isBounded(ItemStack stack) {
        CompoundTag nbt = stack.getOrCreateTag();
        if (nbt.contains("bounded")) {
            return nbt.getBoolean("bounded");
        }
        return false;
    }

    public static Player getPet(ItemStack stack, Level level) {
        CompoundTag nbt = stack.getOrCreateTag();
        if (nbt.contains("pet")) {
            return level.getPlayerByUUID(nbt.getUUID("pet"));
        }
        return null;
    }

    public static Component getPlayerName(Level level, UUID uuid) {
        Component name = Component.translatable("lore.purrfect.clicker.unknown");
        Player player = level.getPlayerByUUID(uuid);
        if (player != null) {
            name = player.getName();
        } else {
            GameProfile gameProfile = Minecraft.getInstance().getMinecraftSessionService().fillProfileProperties(new GameProfile(uuid, null), false);
            if (gameProfile.getName() != null) name = Component.literal(gameProfile.getName());
        }
        return name;
    }
}
