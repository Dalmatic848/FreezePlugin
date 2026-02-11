package dalmatic;
import java.io.File;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import org.bukkit.Bukkit;

import org.bukkit.configuration.file.YamlConfiguration;

import org.bukkit.plugin.java.JavaPlugin;

import dalmatic.Commands.FreezeCommand;
import dalmatic.Commands.UnfreezeCommand;
import dalmatic.Listeners.FreezeListener;
import net.md_5.bungee.api.ChatColor;




public class FreezePlugin extends JavaPlugin {
    private Set<UUID> frozenPlayers = ConcurrentHashMap.newKeySet();
    private YamlConfiguration messages;
    private static FreezePlugin instance;

    @Override
    public void onEnable() {
        instance = this;
        saveResource("messages.yml", false);
        reloadMessages();
        getCommand("unfreeze").setExecutor(new UnfreezeCommand(frozenPlayers));
        getCommand("freeze").setExecutor(new FreezeCommand(frozenPlayers));
        getCommand("freezereload").setExecutor((sender, cmd, label, args) -> {
            if (!sender.hasPermission("FreezePlugin.reload")) return true;
            reloadMessages();
            sender.sendMessage(ChatColor.GREEN + "Messages reloaded!");
            return true;
        });
        
        Bukkit.getPluginManager().registerEvents(new FreezeListener(frozenPlayers), this);
    }
    public static FreezePlugin getInstance() {
        return instance;
    }
    public void reloadMessages() {
        File file = new File(getDataFolder(), "messages.yml");
        this.messages = YamlConfiguration.loadConfiguration(file);
    }
    
    public String getMessage(String key, String... replacements) {
        String msg = messages.getString(key, "&c[Missing message: " + key + "]");
        if (msg == null || msg.isEmpty()) return "";


        String prefix = messages.getString("prefix", "");
        msg = msg.replace("%prefix%", prefix);

       
        for (int i = 0; i < replacements.length; i += 2) {
            msg = msg.replace(replacements[i], replacements[i + 1]);
        }

        return ChatColor.translateAlternateColorCodes('&', msg);
    }
    
}