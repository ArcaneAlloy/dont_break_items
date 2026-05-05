package fr.shoqapik.brokenitems;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.event.ItemAttributeModifierEvent;
import net.neoforged.neoforge.event.entity.player.AnvilRepairEvent;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;

public class BrokenItemsEvents {

    @SubscribeEvent(priority = EventPriority.HIGH)
    public void onBreakingBlock(PlayerEvent.BreakSpeed event) {
        Player player = event.getEntity();
        if (isBrokenInHand(player)) event.setCanceled(true);
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public void onAttackEntity(AttackEntityEvent event) {
        Player player = event.getEntity();
        if (isBrokenInHand(player)) event.setCanceled(true);
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public void onRightClickItem(PlayerInteractEvent.RightClickItem event) {
        Player player = event.getEntity();
        if (isBrokenInHand(player)) event.setCanceled(true);
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        Player player = event.getEntity();
        if (isBrokenInHand(player)) event.setCanceled(true);
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public void onEntityInteract(PlayerInteractEvent.EntityInteract event) {
        Player player = event.getEntity();
        if (isBrokenInHand(player)) event.setCanceled(true);
    }

    @OnlyIn(Dist.CLIENT)
    @SubscribeEvent(priority = EventPriority.LOW)
    public void onItemTooltip(ItemTooltipEvent event) {
        ItemStack tool = event.getItemStack();
        if (!tool.isEmpty() && tool.isDamageableItem() && isItemBroken(tool)) {
            event.getToolTip().add(Component.literal(ChatFormatting.RED + "Broken item"));
        }
    }

    @SubscribeEvent
    public void onAttributeModifierApplied(ItemAttributeModifierEvent event) {
        ItemStack stack = event.getItemStack();
        if (isItemBroken(stack) && stack.getItem() instanceof ArmorItem) {
            event.clearModifiers();
        }
    }

    @SubscribeEvent
    public void onAnvilRepair(AnvilRepairEvent event) {
        // Encantamientos no se eliminan al romperse, no hace falta lógica especial
    }

    private boolean isBrokenInHand(Player player) {
        ItemStack tool = player.getMainHandItem();
        return !tool.isEmpty() && tool.isDamageableItem() && isItemBroken(tool);
    }

    public static boolean isItemBroken(ItemStack stack) {
        return stack.getMaxDamage() > 1 && stack.getDamageValue() >= stack.getMaxDamage() - 1;
    }
}
