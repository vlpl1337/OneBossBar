package ua.darkphantom1337.onebossbar;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.UUID;

import org.bukkit.Bukkit;
import org.bukkit.boss.BossBar;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scoreboard.Scoreboard;
import org.bukkit.scoreboard.Team;

public class Main extends JavaPlugin {

	public ConfigFile cfg;
	public DataFile data;
	public List<UUID> in_protect_players = new ArrayList<UUID>();
	public HashMap<UUID, Integer> in_welcome_players = new HashMap<UUID, Integer>();
	public HashMap<UUID, Integer> in_automsg_players = new HashMap<UUID, Integer>();
	public HashMap<UUID, Double> msg_time_players = new HashMap<UUID, Double>();
	public HashMap<UUID, Boolean> is_next_msg = new HashMap<UUID, Boolean>();
	public HashMap<UUID, BossBar> protect_bar = new HashMap<UUID, BossBar>();
	public HashMap<UUID, BossBar> welcome_bar = new HashMap<UUID, BossBar>();
	public HashMap<UUID, BossBar> message_bar = new HashMap<UUID, BossBar>();
	public Scoreboard sc = null;

	public void onEnable() {
		try {
			cfg = new ConfigFile(this);
			data = new DataFile(this);
			Bukkit.getPluginManager().registerEvents(new Events(this), this);
			getCommand("protect").setExecutor(new ProtectCMD(this));
			startPvPProtectHandler();
			startWelcomeHandler();
			startMessageHandler();
			sc = this.getServer().getScoreboardManager().getMainScoreboard();
			Boolean isset = false;
			for (Team t : sc.getTeams()) {
				if (t.getName().equals("inpvp")) {
					isset = true;
					break;
				}
			}
			if (isset = false)
				sc.registerNewTeam("inpvp");
			try {
				sc.getTeam("inpvp").setPrefix("§c");
				;
			} catch (Exception e) {
				sc.registerNewTeam("inpvp");
				sc.getTeam("inpvp").setPrefix("§c");
				;

			}
			this.getLogger().info("Plugin succesfully enabled! // by DarkPhantom1337, 2020");
		} catch (Exception e) {
			e.printStackTrace();
			this.getLogger().fine("Error in enabling plugin! Plugin disabled.");
			this.setEnabled(false);
		}
	}

	public void onDisable() {
		this.getLogger().info("Plugin succesfully disabled! // by DarkPhantom1337, 2020");
	}

	public void startPvPProtectHandler() {
		new BukkitRunnable() {

			@Override
			public void run() {
				for (UUID id : in_protect_players) {
					Player p = Bukkit.getPlayer(id);
					if (p != null && p.isOnline()) {
						if (protect_bar.containsKey(id)) {
							if (protect_bar.get(id).getProgress()
									- ((double) 1.0 / data.getI(id + ".ProtectTime")) > 0) {
								// Double pr = (double) ((data.getD(id + ".ProtectTime") / 100));
								protect_bar.get(id).setProgress(protect_bar.get(id).getProgress()
										- ((double) 1.0 / data.getI(id + ".ProtectTime")));
								data.setProtectTime(id, data.getI(id + ".ProtectTime") - 1);
								return;
							} else {
								data.offProtect(id);
								protect_bar.get(id).removeAll();
								protect_bar.get(id).setVisible(false);
								protect_bar.remove(id);
								in_protect_players.remove(id);
								return;
							}
						} else {
							BossBar bar = Bukkit.getServer().createBossBar(cfg.get("ProtectBossBarTitle"),
									cfg.getBarColor("ProtectBossBarColor"), cfg.getBarStyle("ProtectBossBarSegments"));
							bar.addPlayer(Bukkit.getPlayer(id));
							bar.setProgress(1.0);
							protect_bar.put(id, bar);
						}
					} else {
						in_protect_players.remove(id);
					}
				}
			}
		}.runTaskTimer(this, 30, 20 * 60);
	}

	public void startWelcomeHandler() {
		new BukkitRunnable() {

			@Override
			public void run() {
				for (UUID id : in_welcome_players.keySet()) {
					Player p = Bukkit.getPlayer(id);
					if (p != null && p.isOnline()) {
						Integer time = in_welcome_players.get(id);
						if (welcome_bar.containsKey(id)) {
							if (time > 0) {
								in_welcome_players.put(id, time - 1);
								welcome_bar.get(id).setProgress((double) time / 10);
								return;
							} else {
								welcome_bar.get(id).removeAll();
								welcome_bar.get(id).setVisible(false);
								welcome_bar.remove(id);
								in_welcome_players.remove(id);
								return;
							}
						} else {
							BossBar bar = Bukkit.getServer().createBossBar(
									cfg.get("WelcomeBossBarTitle").replaceAll("%player%",
											Bukkit.getPlayer(id).getName()),
									cfg.getBarColor("WelcomeBossBarColor"), cfg.getBarStyle("WelcomeBossBarSegments"));
							bar.addPlayer(Bukkit.getPlayer(id));
							bar.setProgress(1.0);
							welcome_bar.put(id, bar);
						}
					} else {
						in_welcome_players.remove(id);
					}
				}
			}
		}.runTaskTimer(this, 30, 20);
	}

	public void startMessageHandler() {
		new BukkitRunnable() {

			@Override
			public void run() {
				for (UUID id : in_automsg_players.keySet()) {
					Player p = Bukkit.getPlayer(id);
					if (p != null && p.isOnline()) {
						if (is_next_msg.containsKey(id) && is_next_msg.get(id)) {
							String msgname = cfg.getL("EnabledMessages").get(in_automsg_players.get(id));
							message_bar.get(id).setTitle(cfg.get("Messages." + msgname + ".Title"));
							message_bar.get(id).setColor(cfg.getBarColor("Messages." + msgname + ".Color"));
							message_bar.get(id).setStyle(cfg.getBarStyle("Messages." + msgname + ".Segments"));
							message_bar.get(id).setProgress(1.0);
							is_next_msg.put(id, false);
							msg_time_players.put(id, ((double) cfg.getI("Messages." + msgname + ".Time")));
							new BukkitRunnable() {

								@Override
								public void run() {
									if (message_bar.get(id).getProgress()
											- ((double) 1.0 / msg_time_players.get(id)) > 0)
										message_bar.get(id).setProgress(message_bar.get(id).getProgress()
												- ((double) 1.0 / msg_time_players.get(id)));
									else {
										in_automsg_players.put(id,
												(in_automsg_players.get(id) < cfg.getL("EnabledMessages").size() - 1
														? in_automsg_players.get(id) + 1
														: 0));
										is_next_msg.put(id, true);
										this.cancel();
									}
								}

							}.runTaskTimer(Main.this, 20, 20);
						}
					} else {
						in_automsg_players.remove(id);
					}
				}
			}
		}.runTaskTimer(this, 30, 20);
	}

}
