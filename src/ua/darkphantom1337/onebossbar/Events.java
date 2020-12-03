package ua.darkphantom1337.onebossbar;

import java.util.Date;
import java.util.HashMap;
import java.util.UUID;

import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.boss.BossBar;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.scheduler.BukkitRunnable;

public class Events implements Listener {

	private Main plugin;

	public Events(Main plugin) {
		this.plugin = plugin;
	}

	HashMap<UUID, Date> ispvp = new HashMap<UUID, Date>();

	@EventHandler
	public void onPlayerJoin(PlayerJoinEvent e) {
		Player p = e.getPlayer();
		UUID id = p.getUniqueId();
		if (plugin.cfg.protectIsEnabled()) {
			if (p.hasPlayedBefore() == false) {
				if (plugin.data.isProtect(id) == false) {
					plugin.data.startProtect(id, Integer.parseInt("" + plugin.cfg.getFixTime()));
					plugin.in_protect_players.add(id);
					BossBar bar = Bukkit.getServer().createBossBar(plugin.cfg.get("ProtectBossBarTitle"),
							plugin.cfg.getBarColor("ProtectBossBarColor"),
							plugin.cfg.getBarStyle("ProtectBossBarSegments"));
					bar.addPlayer(Bukkit.getPlayer(id));
					bar.setProgress(1.0);
					plugin.protect_bar.put(id, bar);
				} else {
					plugin.in_protect_players.add(id);
					BossBar bar = Bukkit.getServer().createBossBar(plugin.cfg.get("ProtectBossBarTitle"),
							plugin.cfg.getBarColor("ProtectBossBarColor"),
							plugin.cfg.getBarStyle("ProtectBossBarSegments"));
					bar.addPlayer(Bukkit.getPlayer(id));
					plugin.protect_bar.put(id, bar);
				}
			} else {
				if (plugin.data.isProtect(id)) {
					plugin.in_protect_players.add(id);
					BossBar bar = Bukkit.getServer().createBossBar(plugin.cfg.get("ProtectBossBarTitle"),
							plugin.cfg.getBarColor("ProtectBossBarColor"),
							plugin.cfg.getBarStyle("ProtectBossBarSegments"));
					bar.addPlayer(Bukkit.getPlayer(id));
					// Double pr = (double) (plugin.data.getD(id + ".ProtectTime") / 100)
					// + (plugin.cfg.getFixTime() / 100);
					bar.setProgress(1.0);
					plugin.protect_bar.put(id, bar);
				}
			}
		}
		if (plugin.cfg.welcomeIsEnabled()) {
			plugin.in_welcome_players.put(id, 10);
		}
		if (plugin.cfg.amesIsEnabled()) {
			new BukkitRunnable() {

				@Override
				public void run() {
					if (p.isOnline() == false) {
						this.cancel();
					}
					plugin.in_automsg_players.put(id, 0);
					String msgname = plugin.cfg.getL("EnabledMessages").get(0);
					BossBar bar = Bukkit.getServer().createBossBar(plugin.cfg.get("Messages." + msgname + ".Title"),
							plugin.cfg.getBarColor("Messages." + msgname + ".Color"),
							plugin.cfg.getBarStyle("Messages." + msgname + ".Segments"));
					bar.addPlayer(Bukkit.getPlayer(id));
					bar.setProgress(1.0);
					plugin.message_bar.put(id, bar);
					plugin.is_next_msg.put(id, false);
					plugin.msg_time_players.put(id,
							 ((double)plugin.cfg.getI("Messages." + msgname + ".Time")));
					new BukkitRunnable() {

						@Override
						public void run() {
							if (p.isOnline() == false) {
								this.cancel();
							}
							if (plugin.message_bar.get(id).getProgress()- ((double) 1.0/plugin.msg_time_players.get(id)) > 0) {
								//plugin.msg_time_players.put(id, plugin.msg_time_players.get(id) - 1);
								plugin.message_bar.get(id).setProgress(plugin.message_bar.get(id).getProgress() - ((double) 1.0/plugin.msg_time_players.get(id)));
							} else {
								plugin.in_automsg_players.put(id, 1);
								plugin.is_next_msg.put(id, true);
								this.cancel();
							} 
						}
					}.runTaskTimer(plugin, 20, 20);
					this.cancel();
				}
			}.runTaskLater(plugin, 20 * plugin.cfg.getI("MessageTimerBossbar"));
		}
	}

	@EventHandler
	public void onPlayerQuit(PlayerQuitEvent e) {
		plugin.in_protect_players.remove(e.getPlayer().getUniqueId());
		plugin.in_automsg_players.remove(e.getPlayer().getUniqueId());
		plugin.in_welcome_players.remove(e.getPlayer().getUniqueId());
	}

	@SuppressWarnings("deprecation")
	@EventHandler
	public void onDamage(EntityDamageByEntityEvent e) {
		if (e.getDamager() instanceof Player && e.getEntity() instanceof Player) {
			Date d = new Date();
			ispvp.put(e.getEntity().getUniqueId(), d);
			e.getEntity().setGlowing(true);
			if (plugin.sc.getTeam("inpvp").hasPlayer((OfflinePlayer) e.getEntity()) == false)
				plugin.sc.getTeam("inpvp").addPlayer((OfflinePlayer) e.getEntity());
			new BukkitRunnable() {

				@Override
				public void run() {
					Date d1 = new Date();
					if ((d1.getTime() - ispvp.get(e.getEntity().getUniqueId()).getTime()) / 1000 >= 5) {
						e.getEntity().setGlowing(false);
						plugin.sc.getTeam("inpvp").removePlayer((OfflinePlayer) e.getEntity());
					}
					this.cancel();
				}
			}.runTaskLater(plugin, 20 * 5);
			if (plugin.in_protect_players.contains(e.getDamager().getUniqueId())) {
				e.setCancelled(true);
				e.getDamager().sendMessage(plugin.cfg.get("ProtectPlayerMsg"));
				return;
			}
			if (plugin.in_protect_players.contains(e.getEntity().getUniqueId())) {
				e.setCancelled(true);
				e.getDamager().sendMessage(plugin.cfg.get("AttackingPlayerMsg"));
				return;
			}
		}
	}

	public Long min(Long s1, Long s2) {
		return s1 - s2;
	}
}
