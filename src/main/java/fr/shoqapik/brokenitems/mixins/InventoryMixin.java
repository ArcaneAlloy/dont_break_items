package fr.shoqapik.brokenitems.mixins;

import fr.shoqapik.brokenitems.BrokenItemsEvents;
import net.minecraft.core.NonNullList;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;

import java.util.List;

@Mixin(Inventory.class)
public abstract class InventoryMixin {

    @Shadow @Final private List<NonNullList<ItemStack>> compartments;
    @Shadow @Final public Player player;
    @Shadow public int selected;
    @Shadow @Final public NonNullList<ItemStack> armor;

    /**
     * @author Shoqapik
     * @reason Prevent broken armor from ticking — 1.20.1 port
     */
    @Overwrite
    public void tick() {
        for (NonNullList<ItemStack> list : this.compartments) {
            for (int i = 0; i < list.size(); ++i) {
                if (!list.get(i).isEmpty()) {
                    // En 1.20.1: player.level() es método
                    list.get(i).inventoryTick(this.player.level(), this.player, i, this.selected == i);
                }
            }
        }
        armor.forEach(this::onArmorTick);
    }

    public void onArmorTick(ItemStack stack) {
        if (stack.isDamageableItem() && BrokenItemsEvents.isItemBroken(stack)) {
            // No tick for broken armor
        } else {
            stack.onArmorTick(player.level(), player);
        }
    }
}
