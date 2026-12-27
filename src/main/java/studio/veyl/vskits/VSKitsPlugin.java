package studio.veyl.vskits;

import org.bukkit.plugin.java.JavaPlugin;
import studio.veyl.vskits.command.KitCommand;
import studio.veyl.vskits.data.KitRepository;
import studio.veyl.vskits.gui.SettingsMenu;
import studio.veyl.vskits.listener.SettingsListener;
import studio.veyl.vskits.service.KitService;

public final class VSKitsPlugin extends JavaPlugin {
    private KitRepository repository;
    private KitService service;

    @Override public void onEnable() {
        saveDefaultConfig();
        repository = new KitRepository(this);
        repository.load();
        service = new KitService(this, repository);
        SettingsMenu menu = new SettingsMenu(this, service);
        KitCommand command = new KitCommand(this, service, menu);
        getCommand("kit").setExecutor(command);
        getCommand("kit").setTabCompleter(command);
        getServer().getPluginManager().registerEvents(new SettingsListener(menu, service), this);
        getLogger().info("VSKits enabled.");
    }
    @Override public void onDisable() { if (repository != null) repository.saveAll(); }
    public void reloadVSKits() { reloadConfig(); repository.load(); }
}