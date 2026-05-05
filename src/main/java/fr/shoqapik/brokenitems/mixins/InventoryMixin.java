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
     * @reason Prevent broken armor from ticking — NeoForge 1.21.1
     */
    @Overwrite
    public void tick() {
        for (NonNullList<ItemStack> list : this.compartments) {
            for (int i = 0; i < list.size(); ++i) {
                if (!list.get(i).isEmpty()) {
                    list.get(i).inventoryTick(this.player.level(), this.player, i, this.selected == i);
                }
            }
        }
        // En NeoForge 1.21.1 onArmorTick fue eliminado de ItemStack
        // El tick de armadura se hace via inventoryTick en los slots de armadura
        for (int i = 0; i < this.armor.size(); i++) {
            ItemStack stack = this.armor.get(i);
            if (!stack.isEmpty() && !(stack.isDamageableItem() && BrokenItemsEvents.isItemBroken(stack))) {
                stack.inventoryTick(this.player.level(), this.player, i, false);
            }
        }
    }
}
