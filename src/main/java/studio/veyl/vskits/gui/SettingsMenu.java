package studio.veyl.vskits.gui;

import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.*;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.event.inventory.ClickType;
import studio.veyl.vskits.service.KitService;
import studio.veyl.vskits.util.Text;
import java.util.*;

public final class SettingsMenu {
    public static final class Holder implements InventoryHolder { @Override public Inventory getInventory(){return null;} }
    private record Toggle(String path,int slot,Material on,Material off){}
    private static final List<Toggle> TOGGLES=List.of(
        new Toggle("global-kits",10,Material.EMERALD,Material.BARRIER),
        new Toggle("clear-inventory",11,Material.CHEST,Material.TRAPPED_CHEST),
        new Toggle("load-armor",12,Material.DIAMOND_CHESTPLATE,Material.LEATHER_CHESTPLATE),
        new Toggle("load-offhand",13,Material.SHIELD,Material.BARRIER),
        new Toggle("sounds",14,Material.NOTE_BLOCK,Material.JUKEBOX),
        new Toggle("particles",15,Material.FIREWORK_ROCKET,Material.GUNPOWDER),
        new Toggle("cooldown.enabled",16,Material.CLOCK,Material.REDSTONE),
        new Toggle("cooldown.admin-bypass",19,Material.NETHER_STAR,Material.GRAY_DYE),
        new Toggle("require-per-kit-permission",20,Material.NAME_TAG,Material.PAPER),
        new Toggle("announce-load",21,Material.BELL,Material.GRAY_DYE),
        new Toggle("announce-save",22,Material.WRITABLE_BOOK,Material.GRAY_DYE),
        new Toggle("allow-overwrite",23,Material.ANVIL,Material.CHIPPED_ANVIL),
        new Toggle("drop-overflow",24,Material.HOPPER,Material.BARRIER),
        new Toggle("close-gui-after-click",25,Material.OAK_DOOR,Material.IRON_DOOR),
        new Toggle("heal-on-load",30,Material.GOLDEN_APPLE,Material.APPLE),
        new Toggle("feed-on-load",31,Material.COOKED_BEEF,Material.ROTTEN_FLESH),
        new Toggle("clear-effects-on-load",32,Material.MILK_BUCKET,Material.POTION)
    );
    private final JavaPlugin plugin;private final KitService service;
    public SettingsMenu(JavaPlugin plugin,KitService service){this.plugin=plugin;this.service=service;}
    public void open(Player p){
        Inventory inv=plugin.getServer().createInventory(new Holder(),54,Text.component(plugin.getConfig().getString("gui.title","&8VSKITS SETTINGS")));
        for(Toggle t:TOGGLES)inv.setItem(t.slot(),toggleItem(t));
        inv.setItem(40,cooldownItem());
        inv.setItem(49,item(Material.BARRIER,plugin.getConfig().getString("gui.close-name","&cClose"),List.of("&7Close this menu.")));
        p.openInventory(inv);
    }
    public boolean isSettingsInventory(Inventory inv){return inv.getHolder() instanceof Holder;}
    private ItemStack toggleItem(Toggle t){
        boolean enabled=plugin.getConfig().getBoolean("settings."+t.path(),false);
        String key=t.path().equals("cooldown.enabled")?"cooldown-enabled":t.path().equals("cooldown.admin-bypass")?"admin-bypass-cooldown":t.path();
        String raw=t.path().substring(t.path().lastIndexOf('.')+1);
        String setting=Arrays.stream(raw.split("-")).map(s->s.substring(0,1).toUpperCase(Locale.ROOT)+s.substring(1)).reduce((a,b)->a+" "+b).orElse(raw);
        String name=plugin.getConfig().getString("gui."+(enabled?"enabled":"disabled"),"&a{setting}").replace("{setting}",setting);
        String state=enabled?"&aEnabled":"&cDisabled";
        String desc=plugin.getConfig().getString("gui.descriptions."+key,"Toggle this setting.");
        List<String> lore=plugin.getConfig().getStringList("gui.toggle-lore").stream().map(s->s.replace("{state}",state).replace("{description}",desc)).toList();
        return item(enabled?t.on():t.off(),name,lore);
    }
    private ItemStack cooldownItem(){
        int seconds=plugin.getConfig().getInt("settings.cooldown.seconds",60);
        List<String> lore=plugin.getConfig().getStringList("gui.cooldown-lore").stream().map(s->s.replace("{seconds}",String.valueOf(seconds))).toList();
        return item(Material.CLOCK,plugin.getConfig().getString("gui.cooldown-name","&6Cooldown Time"),lore);
    }
    private ItemStack item(Material type,String name,List<String> lore){
        ItemStack item=new ItemStack(type);ItemMeta meta=item.getItemMeta();meta.displayName(Text.component(name));
        meta.lore(lore.stream().map(Text::component).toList());item.setItemMeta(meta);return item;
    }
    public void click(Player p,int slot,ClickType click){
        Toggle toggle=TOGGLES.stream().filter(t->t.slot()==slot).findFirst().orElse(null);
        if(toggle!=null){
            String path="settings."+toggle.path();plugin.getConfig().set(path,!plugin.getConfig().getBoolean(path));plugin.saveConfig();
            service.sound(p,"UI_BUTTON_CLICK",1,1);refresh(p);return;
        }
        if(slot==40){
            int seconds=plugin.getConfig().getInt("settings.cooldown.seconds",60);
            if(click.isLeftClick())seconds+=10;else if(click.isRightClick())seconds=Math.max(0,seconds-10);
            else if(click==ClickType.DROP||click==ClickType.CONTROL_DROP)seconds=0;else return;
            plugin.getConfig().set("settings.cooldown.seconds",seconds);plugin.saveConfig();service.sound(p,"UI_BUTTON_CLICK",1,1);refresh(p);
        }else if(slot==49){p.closeInventory();service.sound(p,"UI_BUTTON_CLICK",1,1);}
    }
    private void refresh(Player p){if(plugin.getConfig().getBoolean("settings.close-gui-after-click"))p.closeInventory();else open(p);}
}