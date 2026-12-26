package me.cshop;

import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.enchantments.Enchantment;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class ShopItem {
    public final Material material;
    public final String name; // boleh null
    public final List<String> lore;
    public double buy;  // <0 = nonaktif
    public double sell; // <0 = nonaktif
    public final String currency; // boleh null = pakai currency kategori/default
    public final Map<Enchantment, Integer> enchants;
    public final Integer customModelData;
    public final boolean compareMeta;
    public final boolean stripItemMeta;
    public final ItemStack template;

    public ShopItem(Material material, String name, double buy, double sell) {
        this(material, name, buy, sell, null, List.of(), Map.of(), null, false, false);
    }

    public ShopItem(Material material, String name, double buy, double sell, String currency) {
        this(material, name, buy, sell, currency, List.of(), Map.of(), null, false, false);
    }

    public ShopItem(Material material, String name, double buy, double sell, String currency, List<String> lore) {
        this(material, name, buy, sell, currency, lore, Map.of(), null, false, false);
    }

    public ShopItem(Material material, String name, double buy, double sell, String currency, List<String> lore,
                    Map<Enchantment, Integer> enchants, Integer customModelData,
                    boolean compareMeta, boolean stripItemMeta) {
        this.material = material;
        this.name = name;
        this.buy = buy;
        this.sell = sell;
        this.currency = currency;
        this.lore = List.copyOf(lore == null ? List.of() : lore);
        this.enchants = Map.copyOf(enchants == null ? Map.of() : enchants);
        this.customModelData = customModelData;
        this.compareMeta = compareMeta;
        this.stripItemMeta = stripItemMeta;
        this.template = buildTemplate(material, name, this.lore, this.enchants, customModelData);
    }

    private static ItemStack buildTemplate(Material material, String name, List<String> lore,
                                           Map<Enchantment, Integer> enchants, Integer customModelData) {
        ItemStack stack = new ItemStack(material);
        ItemMeta meta = stack.getItemMeta();
        if (meta == null) return stack;
        if (name != null && !name.isBlank()) meta.setDisplayName(name);
        if (lore != null && !lore.isEmpty()) meta.setLore(new ArrayList<>(lore));
        for (Map.Entry<Enchantment, Integer> entry : enchants.entrySet()) {
            if (entry.getKey() == null || entry.getValue() == null || entry.getValue() <= 0) continue;
            meta.addEnchant(entry.getKey(), entry.getValue(), false);
        }
        if (customModelData != null && customModelData > 0) meta.setCustomModelData(customModelData);
        stack.setItemMeta(meta);
        return stack;
    }

    public ItemStack createStack(int amount) {
        ItemStack stack = template.clone();
        stack.setAmount(Math.max(1, amount));
        return stack;
    }

    public boolean matches(ItemStack stack) {
        if (stack == null || stack.getType() != material) return false;
        if (stripItemMeta) {
            ItemStack stripped = stack.clone();
            ItemMeta meta = stripped.getItemMeta();
            if (meta != null) {
                meta.setDisplayName(null);
                meta.setLore(null);
                meta.removeEnchantments();
                meta.setCustomModelData(null);
                meta.setItemModel(null);
            }
            return stripped.isSimilar(new ItemStack(material));
        }
        if (compareMeta) return stack.isSimilar(template);
        return true;
    }

    public String priceKey() {
        if (!compareMeta || stripItemMeta) return material.name();
        StringBuilder key = new StringBuilder(material.name()).append('\u0001');
        key.append(name == null ? "" : name);
        for (String line : lore) key.append('\u0002').append(line);
        Map<String, Integer> sorted = new java.util.TreeMap<>();
        for (Map.Entry<Enchantment, Integer> entry : enchants.entrySet()) {
            if (entry.getKey() == null || entry.getValue() == null) continue;
            sorted.put(entry.getKey().getKey().getKey(), entry.getValue());
        }
        for (Map.Entry<String, Integer> entry : sorted.entrySet()) {
            key.append('\u0003').append(entry.getKey()).append('\u0004').append(entry.getValue());
        }
        if (customModelData != null) key.append('\u0005').append(customModelData);
        return key.toString();
    }

    public boolean canBuy() { return buy >= 0; }
    public boolean canSell() { return sell >= 0; }
}