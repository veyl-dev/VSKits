package studio.veyl.vskits.data;

import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;
import java.io.File;
import java.io.IOException;
import java.util.*;

public final class KitRepository {
    private final JavaPlugin plugin;
    private final File kitsFile, cooldownsFile;
    private YamlConfiguration kits, cooldowns;

    public KitRepository(JavaPlugin plugin) {
        this.plugin = plugin;
        kitsFile = new File(plugin.getDataFolder(), plugin.getConfig().getString("storage.kits-file", "kits.yml"));
        cooldownsFile = new File(plugin.getDataFolder(), plugin.getConfig().getString("storage.cooldowns-file", "cooldowns.yml"));
    }
    public void load() {
        if (!plugin.getDataFolder().exists()) plugin.getDataFolder().mkdirs();
        kits = YamlConfiguration.loadConfiguration(kitsFile);
        cooldowns = YamlConfiguration.loadConfiguration(cooldownsFile);
    }
    public Set<String> getKitNames() { return new TreeSet<>(kits.getKeys(false)); }
    public boolean exists(String name) { return kits.isConfigurationSection(name); }
    public void saveKit(String name, ItemStack[] contents, ItemStack[] armor, ItemStack offhand) {
        kits.set(name + ".inventory", contents);
        kits.set(name + ".armor", armor);
        kits.set(name + ".offhand", offhand);
        save(kits, kitsFile);
    }
    public ItemStack[] getContents(String name) { return readItems(name + ".inventory", 36); }
    public ItemStack[] getArmor(String name) { return readItems(name + ".armor", 4); }
    private ItemStack[] readItems(String path, int size) {
        List<?> raw = kits.getList(path, Collections.emptyList());
        ItemStack[] items = new ItemStack[size];
        for (int i=0; i<Math.min(size, raw.size()); i++) if (raw.get(i) instanceof ItemStack item) items[i] = item;
        return items;
    }
    public ItemStack getOffhand(String name) { return kits.getItemStack(name + ".offhand"); }
    public void deleteKit(String name) { kits.set(name, null); save(kits, kitsFile); }
    public long getCooldown(String uuid, String kit) { return cooldowns.getLong(uuid + "." + kit, 0L); }
    public void setCooldown(String uuid, String kit, long time) { cooldowns.set(uuid + "." + kit, time); save(cooldowns, cooldownsFile); }
    public void saveAll() { if (kits != null) save(kits, kitsFile); if (cooldowns != null) save(cooldowns, cooldownsFile); }
    private void save(YamlConfiguration yaml, File file) {
        try { yaml.save(file); }
        catch (IOException ex) { plugin.getLogger().severe("Could not save " + file.getName() + ": " + ex.getMessage()); }
    }
}