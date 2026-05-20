package fr.shoqapik.brokenitems;

import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.event.ItemAttributeModifierEvent;
import net.minecraftforge.event.entity.living.LivingEntityUseItemEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.*;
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

    // -------------------------------------------------------------------------
    // Escudo roto: impedir inicio y continuación del uso (bloqueo)
    // LivingEntityUseItemEvent es el nombre correcto en Forge 1.19.2-43.x
    // -------------------------------------------------------------------------

    @SubscribeEvent(priority = EventPriority.HIGH)
    public void onUseItemStart(LivingEntityUseItemEvent.Start event) {
        if (!(event.getEntity() instanceof Player player)) return;
        ItemStack item = event.getItem();
        if (!item.isEmpty() && item.isDamageableItem() && isItemBroken(item)) {
            event.setCanceled(true);
            sendBrokenToolMessage(player);
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public void onUseItemTick(LivingEntityUseItemEvent.Tick event) {
        if (!(event.getEntity() instanceof Player player)) return;
        ItemStack item = event.getItem();
        if (!item.isEmpty() && item.isDamageableItem() && isItemBroken(item)) {
            event.setCanceled(true);
            // Forzar al jugador a dejar de usar el ítem si de algún modo ya empezó
            player.stopUsingItem();
        }
    }

    // -------------------------------------------------------------------------
    // Armadura rota: avisar cuando el jugador recibe un golpe
    // -------------------------------------------------------------------------

    @SubscribeEvent
    public void onLivingHurt(LivingHurtEvent event) {
        if (!(event.getEntity() instanceof Player player)) return;
        // El mensaje se muestra solo en el cliente
        if (!player.level.isClientSide) return;
        if (hasBrokenArmor(player)) {
            sendBrokenArmorMessage(player);
        }
    }

    // -------------------------------------------------------------------------
    // Tooltip
    // -------------------------------------------------------------------------

    @OnlyIn(Dist.CLIENT)
    @SubscribeEvent(priority = EventPriority.LOW)
    public void onItemTooltip(ItemTooltipEvent event) {
        ItemStack tool = event.getItemStack();
        if (!tool.isEmpty() && tool.isDamageableItem() && isItemBroken(tool)) {
            event.getToolTip().add(Component.literal(ChatFormatting.RED + "Broken item"));
        }
    }

    // -------------------------------------------------------------------------
    // Atributos de armadura rota: eliminar bonificaciones
    // -------------------------------------------------------------------------

    @SubscribeEvent
    public void onAttributeModifierApplied(ItemAttributeModifierEvent event) {
        ItemStack stack = event.getItemStack();
        if (isItemBroken(stack) && isArmor(stack)) {
            event.clearModifiers();
        }
    }

    @SubscribeEvent
    public void onAnvilRepair(AnvilRepairEvent event) {
        ItemStack left = event.getLeft();
        if (isItemBroken(left) && left.getTag() != null) {
            if (!left.getTag().contains("Enchantments", 9)) {
                left.getTag().put("Enchantments", new ListTag());
            }
            event.getRight().getEnchantmentTags().add(left.getTag().getList("Enchantments", 10));
        }
    }

    // -------------------------------------------------------------------------
    // Utilidades
    // -------------------------------------------------------------------------

    private boolean isArmor(ItemStack stack) {
        return stack.getItem() instanceof ArmorItem;
    }

    public void handleEvent(Player player, ItemStack tool, Event event) {
        if (!tool.isEmpty() && tool.isDamageableItem() && isItemBroken(tool)) {
            event.setCanceled(true);
            sendBrokenToolMessage(player);
        }
    }

    private void sendBrokenToolMessage(Player player) {
        // Solo en cliente; action bar (sobre hotbar), no spamea el chat
        if (player.level.isClientSide) {
            player.displayClientMessage(
                Component.literal(ChatFormatting.RED + "⚠ " + ChatFormatting.YELLOW
                    + "Your tool is broken! Repair it before using it."),
                true
            );
        }
    }

    private void sendBrokenArmorMessage(Player player) {
        player.displayClientMessage(
            Component.literal(ChatFormatting.RED + "⚠ " + ChatFormatting.YELLOW
                + "Your armor is broken! You are not protected."),
            true
        );
    }

    private boolean hasBrokenArmor(Player player) {
        for (EquipmentSlot slot : new EquipmentSlot[]{
                EquipmentSlot.HEAD, EquipmentSlot.CHEST,
                EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
            ItemStack piece = player.getItemBySlot(slot);
            if (!piece.isEmpty() && piece.isDamageableItem() && isItemBroken(piece)) {
                return true;
            }
        }
        return false;
    }

    public static boolean isItemBroken(ItemStack stack) {
        return stack.getMaxDamage() > 1 && stack.getDamageValue() >= stack.getMaxDamage() - 1;
    }
}
