package dev.spearghost;

import com.google.common.collect.Multimap;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.NamespacedKey;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.EquipmentSlotGroup;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.java.JavaPlugin;

public final class SpearGhost extends JavaPlugin {

    private NamespacedKey modifierKey;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        modifierKey = new NamespacedKey(this, "ghost_speed");
        getLogger().info("SpearGhost enabled.");
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players can use this command.");
            return true;
        }

        ItemStack item = player.getInventory().getItemInMainHand();
        if (item.getType().isAir() || !item.getType().name().endsWith("_SPEAR")) {
            player.sendMessage(Component.text("Hold a spear in your main hand first.", NamedTextColor.RED));
            return true;
        }

        ItemMeta meta = item.getItemMeta();
        if (meta == null) {
            player.sendMessage(Component.text("Could not edit that item.", NamedTextColor.RED));
            return true;
        }

        // Toggle: if the ghost modifier is already there, remove it.
        if (hasGhost(meta)) {
            removeGhost(meta);
            item.setItemMeta(meta);
            player.sendMessage(Component.text("Ghost speed removed from your spear.", NamedTextColor.GRAY));
            return true;
        }

        // Adding any custom modifier replaces the item's default ones (attack damage and
        // attack speed), so copy the defaults across first if the item has no custom set yet.
        if (meta.getAttributeModifiers() == null) {
            Multimap<Attribute, AttributeModifier> defaults =
                    item.getType().getDefaultAttributeModifiers(EquipmentSlot.HAND);
            for (var entry : defaults.entries()) {
                meta.addAttributeModifier(entry.getKey(), entry.getValue());
            }
        }

        meta.addAttributeModifier(Attribute.MOVEMENT_SPEED, buildModifier());
        item.setItemMeta(meta);
        player.sendMessage(Component.text("Your spear now gives you ghost speed while held.", NamedTextColor.AQUA));
        return true;
    }

    private AttributeModifier buildModifier() {
        String mode = getConfig().getString("mode", "levels");
        double amount = getConfig().getDouble("amount", 2.0);

        if (mode.equalsIgnoreCase("flat")) {
            return new AttributeModifier(modifierKey, amount,
                    AttributeModifier.Operation.ADD_NUMBER, EquipmentSlotGroup.MAINHAND);
        }
        // "levels": each Speed effect level is +20% of base speed.
        return new AttributeModifier(modifierKey, amount * 0.2,
                AttributeModifier.Operation.ADD_SCALAR, EquipmentSlotGroup.MAINHAND);
    }

    private boolean hasGhost(ItemMeta meta) {
        var mods = meta.getAttributeModifiers(Attribute.MOVEMENT_SPEED);
        if (mods == null) return false;
        for (AttributeModifier m : mods) {
            if (m.getKey().equals(modifierKey)) return true;
        }
        return false;
    }

    private void removeGhost(ItemMeta meta) {
        var mods = meta.getAttributeModifiers(Attribute.MOVEMENT_SPEED);
        if (mods == null) return;
        for (AttributeModifier m : mods) {
            if (m.getKey().equals(modifierKey)) {
                meta.removeAttributeModifier(Attribute.MOVEMENT_SPEED, m);
            }
        }
    }
}
