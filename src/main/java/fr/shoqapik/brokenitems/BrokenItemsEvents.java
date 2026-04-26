package fr.shoqapik.brokenitems;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.event.AnvilUpdateEvent;
import net.minecraftforge.event.ItemAttributeModifierEvent;
import net.minecraftforge.event.entity.player.AnvilRepairEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public class BrokenItemsEvents {

    @SubscribeEvent(priority = EventPriority.HIGH)
    public void onBreakingBlock(PlayerEvent.BreakSpeed event) {
        Player player = event.getEntity();
        handleEvent(player, player.getMainHandItem(), event);
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public void onAttackEntity(AttackEntityEvent event) {
        Player player = event.getEntity();
        handleEvent(player, player.getMainHandItem(), event);
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public void onRightClickItem(PlayerInteractEvent.RightClickItem event) {
        Player player = event.getEntity();
        handleEvent(player, player.getMainHandItem(), event);
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        Player player = event.getEntity();
        handleEvent(player, player.getMainHandItem(), event);
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public void onEntityInteract(PlayerInteractEvent.EntityInteract event) {
        Player player = event.getEntity();
        handleEvent(player, player.getMainHandItem(), event);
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
        if (isItemBroken(stack) && isArmor(stack)) {
            event.clearModifiers();
        }
    }

    @SubscribeEvent
    public void onAnvilRepair(AnvilRepairEvent event) {
        // Los encantamientos ya no se eliminan al romperse el item,
        // así que no necesitamos lógica especial aquí.
    }

    private boolean isArmor(ItemStack stack) {
        return stack.getItem() instanceof ArmorItem;
    }

    public void handleEvent(Player player, ItemStack tool, Event event) {
        if (!tool.isEmpty() && tool.isDamageableItem() && isItemBroken(tool)) {
            event.setCanceled(true);
        }
    }

    public static boolean isItemBroken(ItemStack stack) {
        return stack.getMaxDamage() > 1 && stack.getDamageValue() >= stack.getMaxDamage() - 1;
    }
}
