package studio.veyl.vskits.command;

import org.bukkit.command.*;
import org.bukkit.entity.Player;
import studio.veyl.vskits.VSKitsPlugin;
import studio.veyl.vskits.gui.SettingsMenu;
import studio.veyl.vskits.service.KitService;
import studio.veyl.vskits.util.Text;
import java.util.*;

public final class KitCommand implements CommandExecutor,TabCompleter {
    private final VSKitsPlugin plugin; private final KitService kits; private final SettingsMenu menu;
    public KitCommand(VSKitsPlugin plugin,KitService kits,SettingsMenu menu){this.plugin=plugin;this.kits=kits;this.menu=menu;}
    @Override public boolean onCommand(CommandSender sender,Command command,String label,String[] args){
        if(!(sender instanceof Player p)){sender.sendMessage("This command can only be used in-game.");return true;}
        if(!p.hasPermission("vskits.use")){kits.send(p,"no-permission");return true;}
        if(args.length==0){help(p);return true;}
        switch(args[0].toLowerCase(Locale.ROOT)){
            case "list" -> {
                p.sendMessage(Text.component(kits.prefix()+kits.message("kit-list")));
                if(kits.kits().isEmpty())kits.send(p,"no-kits");else kits.kits().forEach(k->p.sendMessage(Text.component("&8- &f"+k)));
                kits.sound(p,"UI_BUTTON_CLICK",1,1);
            }
            case "load" -> {if(args.length<2)usage(p);else kits.load(p,args[1]);}
            case "save","delete","settings","reload" -> {
                if(!kits.isAdmin(p)){kits.send(p,"no-permission");return true;}
                switch(args[0].toLowerCase(Locale.ROOT)){
                    case "save" -> {if(args.length<2)usage(p);else kits.save(p,args[1]);}
                    case "delete" -> {if(args.length<2)usage(p);else kits.delete(p,args[1]);}
                    case "settings" -> menu.open(p);
                    case "reload" -> {plugin.reloadVSKits();kits.send(p,"settings-reloaded");}
                }
            }
            default -> kits.send(p,"unknown-command");
        }
        return true;
    }
    private void help(Player p){
        p.sendMessage(Text.component(kits.prefix()+"&#71C9FF&lKITS COMMANDS"));
        p.sendMessage(Text.component("&8- &f/kit load <name> &7Load a kit."));
        p.sendMessage(Text.component("&8- &f/kit list &7View all kits."));
        if(kits.isAdmin(p)){
            p.sendMessage(Text.component("&8- &f/kit save <name> &7Save your inventory."));
            p.sendMessage(Text.component("&8- &f/kit delete <name> &7Delete a kit."));
            p.sendMessage(Text.component("&8- &f/kit settings &7Open settings."));
            p.sendMessage(Text.component("&8- &f/kit reload &7Reload configuration."));
        }
        kits.sound(p,"UI_BUTTON_CLICK",1,1);
    }
    private void usage(Player p){p.sendMessage(Text.component(kits.prefix()+kits.message("usage")));}
    @Override public List<String> onTabComplete(CommandSender sender,Command command,String alias,String[] args){
        if(!(sender instanceof Player p))return List.of();
        if(args.length==1){
            List<String> options=new ArrayList<>(List.of("load","list"));
            if(kits.isAdmin(p))options.addAll(List.of("save","delete","settings","reload"));
            return options.stream().filter(s->s.startsWith(args[0].toLowerCase(Locale.ROOT))).toList();
        }
        if(args.length==2&&(args[0].equalsIgnoreCase("load")||(kits.isAdmin(p)&&args[0].equalsIgnoreCase("delete"))))
            return kits.kits().stream().filter(k->k.startsWith(args[1].toLowerCase(Locale.ROOT))).toList();
        return List.of();
    }
}