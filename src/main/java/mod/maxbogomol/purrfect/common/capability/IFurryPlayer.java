package mod.maxbogomol.purrfect.common.capability;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.CapabilityManager;
import net.minecraftforge.common.capabilities.CapabilityToken;

import java.util.Map;
import java.util.UUID;

public interface IFurryPlayer {
    Capability<IFurryPlayer> INSTANCE = CapabilityManager.get(new CapabilityToken<>() {});

    boolean isExcited();
    void addExcitement(float excitement);
    void removeExcitement(float excitement);
    void setExcitement(float excitement);
    float getExcitement();

    boolean isExcitedCooldown();
    void addExcitementCooldown(float cooldown);
    void removeExcitementCooldown(float cooldown);
    void setExcitementCooldown(float cooldown);
    float getExcitementCooldown();

    void setLeashedPlayer(int i, Player player);
    Player getLeashedPlayer(int i);

    void clearLeashedPlayers();
    Map<Integer, Player> getLeashedPlayers();

    void setLeashedPlayerUUID(int i, UUID uuid);
    UUID getLeashedPlayerUUID(int i);

    void clearLeashedPlayersUUID();
    Map<Integer, UUID> getLeashedPlayersUUID();

    void setLeash(int i, ItemStack itemStack);
    ItemStack getLeash(int i);

    void clearLeashes();
    Map<Integer, ItemStack> getLeashes();
}
