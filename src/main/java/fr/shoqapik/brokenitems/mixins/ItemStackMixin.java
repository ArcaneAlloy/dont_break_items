package fr.shoqapik.brokenitems.mixins;

import fr.shoqapik.brokenitems.BrokenItemsEvents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.advancements.CriteriaTriggers;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;

import javax.annotation.Nullable;
import java.util.function.Consumer;

@Mixin(ItemStack.class)
public abstract class ItemStackMixin {

    @Shadow public abstract boolean isDamageableItem();
    @Shadow public abstract int getDamageValue();
    @Shadow public abstract int getMaxDamage();
    @Shadow public abstract void setDamageValue(int damage);
    @Shadow public abstract void shrink(int amount);
    @Shadow public abstract Item getItem();

    /**
     * @author Shoqapik
     * @reason Prevent items from being destroyed — NeoForge 1.21.1
     */
    @Overwrite
    public void hurtAndBreak(int amount, ServerLevel level, @Nullable LivingEntity entity, Consumer<Item> onBroken) {
        ItemStack stack = (ItemStack)(Object) this;

        if (this.isDamageableItem()) {
            amount = this.getItem().damageItem(stack, amount, entity, onBroken);
            if (entity == null || !entity.hasInfiniteMaterials()) {
                if (amount > 0) {
                    amount = EnchantmentHelper.processDurabilityChange(level, stack, amount);
                    if (amount <= 0) return;
                }
                if (entity instanceof ServerPlayer sp && amount != 0) {
                    CriteriaTriggers.ITEM_DURABILITY_CHANGED.trigger(sp, stack, this.getDamageValue() + amount);
                }
                int newDamage = this.getDamageValue() + amount;
                this.setDamageValue(newDamage);
                if (newDamage >= this.getMaxDamage()) {
                    if (BrokenItemsEvents.isItemBroken(stack)) {
                        // Clamp al máximo - 1 en vez de destruir
                        this.setDamageValue(this.getMaxDamage() - 1);
                    } else {
                        Item item = this.getItem();
                        this.shrink(1);
                        onBroken.accept(item);
                    }
                }
            }
        }
    }
}
