package studio.veyl.vskits.service;

import org.bukkit.*;
import org.bukkit.attribute.Attribute;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.plugin.java.JavaPlugin;
import studio.veyl.vskits.data.KitRepository;
import studio.veyl.vskits.util.Text;
import java.util.*;

public final class KitService {
    private final JavaPlugin plugin;
    private final KitRepository data;
    public KitService(JavaPlugin plugin, KitRepository data) { this.plugin=plugin; this.data=data; }
    public String message(String key) { return plugin.getConfig().getString("messages."+key, "&cMissing message: "+key); }
    public String prefix() { return plugin.getConfig().getString("messages.prefix", "&#71C9FF&lVSKITS &8» &r"); }
    public void send(Player p, String key) { p.sendMessage(Text.component(prefix()+message(key))); }
    public void send(Player p, String key, Map<String,String> vars) {
        String value=message(key); for (var e:vars.entrySet()) value=value.replace("{"+e.getKey()+"}",e.getValue());
        p.sendMessage(Text.component(prefix()+value));
    }
    public boolean isAdmin(Player p) { return p.hasPermission("vskits.admin"); }
    public Set<String> kits() { return data.getKitNames(); }
    public boolean save(Player p,String input) {
        String kit=normalize(input);
        if(data.exists(kit)&&!plugin.getConfig().getBoolean("settings.allow-overwrite",true)){send(p,"exists");return false;}
        data.saveKit(kit,p.getInventory().getStorageContents(),p.getInventory().getArmorContents(),p.getInventory().getItemInOffHand());
        send(p,"saved",Map.of("kit",kit)); sound(p,"ENTITY_PLAYER_LEVELUP",1,1.25f); particles(p);
        if(plugin.getConfig().getBoolean("settings.announce-save")) announce("save-announcement",p,kit);
        return true;
    }
    public boolean load(Player p,String input) {
        String kit=normalize(input);
        if(!data.exists(kit)){send(p,"missing-kit");sound(p,"ENTITY_VILLAGER_NO",1,1);return false;}
        if(!plugin.getConfig().getBoolean("settings.global-kits",true)&&!isAdmin(p)){send(p,"global-disabled");return false;}
        if(plugin.getConfig().getBoolean("settings.require-per-kit-permission")&&!isAdmin(p)
                &&!p.hasPermission("kits.kit."+kit)&&!p.hasPermission("vskits.kit."+kit)&&!p.hasPermission("vskits.kit.*")){
            send(p,"kit-permission",Map.of("permission","kits.kit."+kit));return false;
        }
        long now=System.currentTimeMillis();
        boolean bypass=isAdmin(p)&&plugin.getConfig().getBoolean("settings.cooldown.admin-bypass",true);
        if(plugin.getConfig().getBoolean("settings.cooldown.enabled",true)&&!bypass){
            long last=data.getCooldown(p.getUniqueId().toString(),kit);
            long remaining=Math.max(0,plugin.getConfig().getLong("settings.cooldown.seconds",60))*1000L-(now-last);
            if(last>0&&remaining>0){send(p,"cooldown",Map.of("time",((remaining+999)/1000)+"s"));sound(p,"ENTITY_VILLAGER_NO",1,1);return false;}
        }
        ItemStack[] saved=data.getContents(kit);
        if(plugin.getConfig().getBoolean("settings.clear-inventory",true)){
            p.getInventory().clear(); p.getInventory().setStorageContents(saved);
        } else {
            Map<Integer,ItemStack> leftovers=p.getInventory().addItem(saved);
            for(ItemStack item:leftovers.values()) p.getWorld().dropItemNaturally(p.getLocation(),item);
        }
        if(plugin.getConfig().getBoolean("settings.load-armor",true))p.getInventory().setArmorContents(data.getArmor(kit));
        if(plugin.getConfig().getBoolean("settings.load-offhand",true))p.getInventory().setItemInOffHand(data.getOffhand(kit));
        if(plugin.getConfig().getBoolean("settings.heal-on-load")) {
            var attr=p.getAttribute(Attribute.MAX_HEALTH); p.setHealth(attr==null?20.0:attr.getValue());
        }
        if(plugin.getConfig().getBoolean("settings.feed-on-load")){p.setFoodLevel(20);p.setSaturation(20);}
        if(plugin.getConfig().getBoolean("settings.clear-effects-on-load")) for(String name:plugin.getConfig().getStringList("settings.effects-to-clear")){
            PotionEffectType type=PotionEffectType.getByName(name.toUpperCase(Locale.ROOT)); if(type!=null)p.removePotionEffect(type);
        }
        data.setCooldown(p.getUniqueId().toString(),kit,now);
        send(p,"loaded",Map.of("kit",kit));sound(p,"ITEM_ARMOR_EQUIP_DIAMOND",1,1.15f);particles(p);
        if(plugin.getConfig().getBoolean("settings.announce-load"))announce("load-announcement",p,kit);
        return true;
    }
    public boolean delete(Player p,String input) {
        String kit=normalize(input);if(!data.exists(kit)){send(p,"missing-kit");return false;}
        data.deleteKit(kit);send(p,"deleted",Map.of("kit",kit));sound(p,"ENTITY_ITEM_BREAK",1,1);return true;
    }
    private void announce(String key,Player p,String kit){Bukkit.broadcast(Text.component(prefix()+message(key).replace("{player}",p.getName()).replace("{kit}",kit)));}
    public void sound(Player p,String name,float volume,float pitch){
        if(!plugin.getConfig().getBoolean("settings.sounds",true))return;
        try{p.playSound(p.getLocation(),Sound.valueOf(name),volume,pitch);}catch(IllegalArgumentException ignored){}
    }
    private void particles(Player p){if(plugin.getConfig().getBoolean("settings.particles",true))p.getWorld().spawnParticle(Particle.HAPPY_VILLAGER,p.getLocation().add(0,1,0),8,.35,.45,.35,0);}
    public static String normalize(String value){return value.trim().toLowerCase(Locale.ROOT);}
}