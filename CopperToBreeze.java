package me.copperbreeze;

import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Registry;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabExecutor;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.ShapelessRecipe;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public class CopperToBreeze extends JavaPlugin implements TabExecutor {

    private static final int MAX_ENCHANT_LEVEL = 10;
    private final Set<UUID> enabled = new HashSet<>();
    private NamespacedKey key;

    @Override
    public void onEnable() {
        key = new NamespacedKey(this, "copper_to_breeze_rod");
        ShapelessRecipe recipe = new ShapelessRecipe(key, new ItemStack(Material.BREEZE_ROD, 1));
        recipe.addIngredient(Material.COPPER_INGOT);
        getServer().addRecipe(recipe);

        getCommand("ex").setExecutor(this);
        getCommand("xp").setExecutor(this);
        getCommand("enchant").setExecutor(this);
    }

    @Override
    public void onDisable() {
        getServer().removeRecipe(key);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (!(sender instanceof Player player)) return true;
        String name = cmd.getName().toLowerCase();

        if (name.equals("ex")) {
            if (args.length != 1) {
                player.sendMessage("§cUse: /ex enable  ba  /ex disable");
            } else if (args[0].equalsIgnoreCase("enable")) {
                enabled.add(player.getUniqueId());
                player.sendMessage("§aEnabled! Ekhon /xp ar /enchant use korte paro.");
            } else if (args[0].equalsIgnoreCase("disable")) {
                enabled.remove(player.getUniqueId());
                player.sendMessage("§eDisabled.");
            } else {
                player.sendMessage("§cUse: /ex enable  ba  /ex disable");
            }
            return true;
        }

        if (!enabled.contains(player.getUniqueId())) {
            player.sendMessage("§cAge /ex enable dao.");
            return true;
        }

        if (name.equals("xp")) {
            if (args.length != 1) {
                player.sendMessage("§cUse: /xp <level>");
                return true;
            }
            try {
                int levels = Integer.parseInt(args[0]);
                player.giveExpLevels(levels);
                player.sendMessage("§a" + levels + " level peyecho!");
            } catch (NumberFormatException e) {
                player.sendMessage("§cEkta songkha dao.");
            }
            return true;
        }

        if (name.equals("enchant")) {
            if (args.length != 2) {
                player.sendMessage("§cUse: /enchant <enchantment> <level 1-" + MAX_ENCHANT_LEVEL + ">");
                return true;
            }
            Enchantment ench = Registry.ENCHANTMENT.get(NamespacedKey.minecraft(args[0].toLowerCase()));
            if (ench == null) {
                player.sendMessage("§cEi enchantment nai: " + args[0]);
                return true;
            }
            int level;
            try {
                level = Integer.parseInt(args[1]);
            } catch (NumberFormatException e) {
                player.sendMessage("§cLevel ekta songkha hote hobe.");
                return true;
            }
            if (level < 1 || level > MAX_ENCHANT_LEVEL) {
                player.sendMessage("§cLevel 1 theke " + MAX_ENCHANT_LEVEL + " er moddhe dao.");
                return true;
            }
            ItemStack item = player.getInventory().getItemInMainHand();
            if (item.getType() == Material.AIR) {
                player.sendMessage("§cHate ekta item nao.");
                return true;
            }
            item.addUnsafeEnchantment(ench, level);
            player.sendMessage("§a" + args[0] + " " + level + " add hoyeche!");
            return true;
        }
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command cmd, String label, String[] args) {
        List<String> out = new ArrayList<>();
        String name = cmd.getName().toLowerCase();
        if (name.equals("ex") && args.length == 1) {
            out.add("enable");
            out.add("disable");
        } else if (name.equals("enchant")) {
            if (args.length == 1) {
                Registry.ENCHANTMENT.stream().forEach(e -> {
                    String n = e.getKey().getKey();
                    if (n.startsWith(args[0].toLowerCase())) out.add(n);
                });
            } else if (args.length == 2) {
                for (int i = 1; i <= MAX_ENCHANT_LEVEL; i++) out.add(String.valueOf(i));
            }
        }
        return out;
    }
}
