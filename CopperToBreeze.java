package me.copperbreeze;

import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.ShapelessRecipe;
import org.bukkit.plugin.java.JavaPlugin;

public class CopperToBreeze extends JavaPlugin {

    private NamespacedKey key;

    @Override
    public void onEnable() {
        key = new NamespacedKey(this, "copper_to_breeze_rod");

        ShapelessRecipe recipe = new ShapelessRecipe(key, new ItemStack(Material.BREEZE_ROD, 1));
        recipe.addIngredient(Material.COPPER_INGOT); // 1 copper ingot -> 1 breeze rod
        getServer().addRecipe(recipe);

        getLogger().info("Copper -> Breeze Rod recipe registered!");
    }

    @Override
    public void onDisable() {
        getServer().removeRecipe(key);
    }
}
