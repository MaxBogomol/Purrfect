package mod.maxbogomol.purrfect.common.item.equipment;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class ClickerItem extends Item {
    public ClickerItem(Properties properties) {
        super(properties);
    }

    @OnlyIn(Dist.CLIENT)
    public static boolean isActive(ItemStack stack) {
        return false;
    }
}
