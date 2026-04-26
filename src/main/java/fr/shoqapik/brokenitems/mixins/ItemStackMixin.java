package fr.shoqapik.brokenitems.mixins;

import fr.shoqapik.brokenitems.BrokenItemsEvents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;

import javax.annotation.Nullable;
import java.util.function.Consumer;

@Mixin(ItemStack.class)
public abstract class ItemStackMixin {

    @Shadow public abstract Item getItem();
    @Shadow @Nullable public abstract CompoundTag getTag();
    @Shadow public abstract void setTag(@org.jetbrains.annotations.Nullable CompoundTag tag);

    /**
     * @author Shoqapik
     * @reason Prevent items from being destroyed — 1.20.1 port
     */
    @Overwrite
    public <T extends LivingEntity> void hurtAndBreak(int amount, T entity, Consumer<T> onBroken) {
        ItemStack stack = (ItemStack)(Object) this;

        if (!entity.level().isClientSide && (!(entity instanceof Player player) || !player.getAbilities().instabuild)) {
            if (stack.isDamageableItem()) {
                amount = this.getItem().damageItem(stack, amount, entity, onBroken);
                if (stack.hurt(amount, entity.getRandom(), entity instanceof ServerPlayer sp ? sp : null)) {
                    if (stack.isDamageableItem() && BrokenItemsEvents.isItemBroken(stack)) {
                        // Clamp at max-1 instead of destroying — enchantments stay
                        stack.setDamageValue(stack.getMaxDamage() - 1);
                    } else {
                        onBroken.accept(entity);
                        Item item = this.getItem();
                        stack.shrink(1);
                        if (entity instanceof Player p) {
                            p.awardStat(Stats.ITEM_BROKEN.get(item));
                        }
                        stack.setDamageValue(0);
                    }
                }
            }
        }
    }
    // getEnchantmentTags() NO se sobreescribe — los encantamientos deben seguir visibles
    // y presentes en el item aunque esté roto. El bloqueo de uso ya lo gestiona handleEvent.
}
