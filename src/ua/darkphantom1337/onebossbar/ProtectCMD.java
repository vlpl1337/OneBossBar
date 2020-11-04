package ua.darkphantom1337.onebossbar;

import java.util.UUID;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class ProtectCMD implements CommandExecutor {

	private Main plugin;

	public ProtectCMD(Main plugin) {
		this.plugin = plugin;
	}

	@Override
	public boolean onCommand(CommandSender sender, Command arg1, String arg2, String[] args) {
		if (sender instanceof Player && plugin.in_protect_players.contains(((Player) sender).getUniqueId())) {			
			if (args.length == 1 && args[0].equals("off")) {
				UUID id = ((Player) sender).getUniqueId();
				plugin.in_protect_players.remove(id);
				plugin.data.offProtect(id);
				plugin.protect_bar.get(id).removeAll();
				plugin.protect_bar.get(id).setVisible(false);
				plugin.protect_bar.remove(id);
				sender.sendMessage("§aВы выключили защиту от PvP! Будьте осторожны, теперь другие игроки могут нанести вам урон!");
				return true;
			}
			sender.sendMessage("§cИспользуйте §e/protect off §cчтобы отключить защиту от PvP!");
			return false;
		} else {
			sender.sendMessage("§cУ вас нет защиты от PvP!");
			return false;
		}
	}

}
