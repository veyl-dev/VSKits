package studio.veyl.vskits.listener;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import studio.veyl.vskits.gui.SettingsMenu;
import studio.veyl.vskits.service.KitService;

public final class SettingsListener implements Listener {
    private final SettingsMenu menu;private final KitService service;
    public SettingsListener(SettingsMenu menu,KitService service){this.menu=menu;this.service=service;}
    @EventHandler public void onClick(InventoryClickEvent event){
        if(!menu.isSettingsInventory(event.getView().getTopInventory()))return;
        event.setCancelled(true);
        if(!(event.getWhoClicked() instanceof Player p))return;
        if(!p.hasPermission("vskits.admin")){p.closeInventory();service.send(p,"no-permission");return;}
        if(event.getClickedInventory()!=event.getView().getTopInventory())return;
        menu.click(p,event.getSlot(),event.getClick());
    }
}