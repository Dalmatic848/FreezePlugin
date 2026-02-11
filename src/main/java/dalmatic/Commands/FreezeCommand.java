package dalmatic.Commands;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import dalmatic.FreezePlugin;

public class FreezeCommand implements CommandExecutor, TabCompleter {
    private final Set<UUID> frozenPlayers;
    
    public FreezeCommand(Set<UUID> frozenPlayers) {
        this.frozenPlayers = frozenPlayers;
    }
    @Override
    public boolean onCommand(@NotNull CommandSender arg0, @NotNull Command arg1, @NotNull String arg2, @NotNull String[] arg3) {
        if (!(arg0 instanceof Player)) {
            arg0.sendMessage(FreezePlugin.getInstance().getMessage("only-player"));
            return true;
        }
        if (!arg0.hasPermission("FreezePlugin.freeze")) {
            arg0.sendMessage(FreezePlugin.getInstance().getMessage("no-permission"));
            return true;
        }
        if (arg3.length != 1) {
            arg0.sendMessage(FreezePlugin.getInstance().getMessage("invalid-freeze-usage"));
            return true;
        }
        
        Player target = Bukkit.getPlayer(arg3[0]);
        if (target == null || !target.isOnline()) {
            arg0.sendMessage(FreezePlugin.getInstance().getMessage("player-not-found"));
            return true;
        }
        UUID targetUuid = target.getUniqueId();
        if (!(frozenPlayers.contains(targetUuid))) {
            frozenPlayers.add(targetUuid);
            target.sendMessage(FreezePlugin.getInstance().getMessage("frozen-target"));
            arg0.sendMessage(FreezePlugin.getInstance().getMessage("frozen-sender", "%player%", target.getName()));
        }

        return true;
    }

    @Override
    public @Nullable List<String> onTabComplete(@NotNull CommandSender arg0, @NotNull Command arg1, @NotNull String arg2, @NotNull String @NotNull [] arg3) {

        List<String> tab = new ArrayList<>();
        if (arg3.length == 1) {
            for (Player player : Bukkit.getOnlinePlayers()) {
                tab.add(player.getName());
            }
        }

        return tab;
    }
    
}
