package fr.shoqapik.brokenitems.mixins;

import fr.shoqapik.brokenitems.BrokenItemsEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public abstract class LocalPlayerMixin {

    @Inject(method = "startUseItem", at = @At("HEAD"), cancellable = true)
    private void onStartUseItem(CallbackInfo ci) {
        Minecraft mc = (Minecraft)(Object) this;
        if (mc.player == null) return;

        ItemStack stack = mc.player.getMainHandItem();
        if (!stack.isEmpty() && stack.isDamageableItem() && BrokenItemsEvents.isItemBroken(stack)) {
            ci.cancel();
            mc.player.displayClientMessage(
                Component.literal(ChatFormatting.RED + "⚠ " + ChatFormatting.YELLOW
                    + "Your tool is broken! Repair it before using it."),
                true
            );
            return;
        }

        ItemStack offhand = mc.player.getOffhandItem();
        if (!offhand.isEmpty() && offhand.isDamageableItem() && BrokenItemsEvents.isItemBroken(offhand)) {
            ci.cancel();
            mc.player.displayClientMessage(
                Component.literal(ChatFormatting.RED + "⚠ " + ChatFormatting.YELLOW
                    + "Your tool is broken! Repair it before using it."),
                true
            );
        }
    }
}
