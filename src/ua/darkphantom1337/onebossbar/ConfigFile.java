package ua.darkphantom1337.onebossbar;

import java.io.File;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;

import org.bukkit.boss.BarColor;
import org.bukkit.boss.BarStyle;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

public class ConfigFile {

	private FileConfiguration filecfg;
	private Main plugin;
	private File file;

	public ConfigFile(Main plugin) {
		this.plugin = plugin;
		setupCfgFile();
		if (getCfgFile().isSet("OneBossBar"))
			saveCfgFile();
		else
			firstFill();
	}

	private void setupCfgFile() {
		if (!plugin.getDataFolder().exists()) {
			plugin.getDataFolder().mkdir();
		}
		file = new File(plugin.getDataFolder(), "config.yml");
		if (!file.exists()) {
			try {
				file.createNewFile();
			} catch (IOException localIOException) {
			}
		}
		new YamlConfiguration();
		filecfg = YamlConfiguration.loadConfiguration(file);
	}

	private FileConfiguration getCfgFile() {
		return filecfg;
	}

	public void saveCfgFile() {
		try {
			filecfg.save(file);
		} catch (IOException localIOException) {
		}
	}

	public void reloadCfgFile() {
		new YamlConfiguration();
		filecfg = YamlConfiguration.loadConfiguration(file);
	}

	private void firstFill() {
		getCfgFile().set("OneBossBar", " File: config.yml || Author: DarkPhantom1337");
		getCfgFile().set("ProtectEnabled", true);
		getCfgFile().set("#0", "Время указывается в минутах");
		getCfgFile().set("ProtectTime", 60);
		getCfgFile().set("ProtectBossBarTitle", "&bВключена защита PvP на 1 час. Выключить /protect off");
		getCfgFile().set("#1", "Возможные цвета босс бара: BLUE/GREEN/PINK/PURPLE/RED/WHITE/YELLOW");
		getCfgFile().set("ProtectBossBarColor", "blue");
		getCfgFile().set("#2", "Возможное количество сегментов босс бара: 0/6/10/12/20");
		getCfgFile().set("ProtectBossBarSegments", 6);
		getCfgFile().set("ProtectPlayerMsg",
				"§cВы не можете драться с кем-то т.к установлена защита от пвп с игроками. Для выключения напиши &c/protect off");
		getCfgFile().set("AttackingPlayerMsg",
				"§cУ игрока включена защита PvP в течение 1 часа. Просим его не беспокоить");
		getCfgFile().set("WelcomeBossBarEnabled", true);
		getCfgFile().set("WelcomeBossBarTitle", "&eС возвращением, &6%player%");
		getCfgFile().set("WelcomeBossBarColor", "blue");
		getCfgFile().set("WelcomeBossBarSegments", 6);
		getCfgFile().set("AutoMessageEnabled", true);
		getCfgFile().set("MessageTimerBossbar", 300);
		getCfgFile().set("EnabledMessages", Arrays.asList("vkmsg", "site"));
		getCfgFile().set("Messages.vkmsg.Title", "&aНаша группа ВК - &bvk.com/id1");
		getCfgFile().set("Messages.vkmsg.Color", "blue");
		getCfgFile().set("Messages.vkmsg.Segments", 0);
		getCfgFile().set("Messages.vkmsg.Time", 60);
		getCfgFile().set("Messages.site.Title", "&aНаш сайт - &bsite.com");
		getCfgFile().set("Messages.site.Color", "blue");
		getCfgFile().set("Messages.site.Segments", 0);
		getCfgFile().set("Messages.site.Time", 60);
		saveCfgFile();
	}

	public BarStyle getBarStyle(String path) {
		if (getCfgFile().getInt(path) == 0)
			return BarStyle.SOLID;
		if (getCfgFile().getInt(path) == 6)
			return BarStyle.SEGMENTED_6;
		if (getCfgFile().getInt(path) == 10)
			return BarStyle.SEGMENTED_10;
		if (getCfgFile().getInt(path) == 12)
			return BarStyle.SEGMENTED_12;
		if (getCfgFile().getInt(path) == 20)
			return BarStyle.SEGMENTED_20;
		return BarStyle.SOLID;
	}
 
	public Integer getFixTime() {
		return (int) Math.round(getfix(getD("ProtectTime")));
	}
	public Double getMFixTime(String msgname) {
		return getfix(getD("Messages." + msgname + ".Time"));
	}
	
	public Double getfix(Double pt) {
		if (pt < 100) {
			return 100 - pt;
		} else if (pt > 100) {
			return pt - 100;
		} else
		return 0.0;
	}

	public BarColor getBarColor(String path) {
		return BarColor.valueOf(getCfgFile().getString(path).toUpperCase());
	}

	public List<String> getL(String path) {
		return getCfgFile().getStringList(path);
	}

	public Integer getI(String path) {
		return getCfgFile().getInt(path);
	}

	public Boolean protectIsEnabled() {
		return getCfgFile().getBoolean("ProtectEnabled");
	}
	
	public Boolean welcomeIsEnabled() {
		return getCfgFile().getBoolean("WelcomeBossBarEnabled");
	}
	
	public Boolean amesIsEnabled() {
		return getCfgFile().getBoolean("AutoMessageEnabled");
	}

	public String get(String path) {
		return getCfgFile().getString(path).replaceAll("&", "§");
	}

	public Double getD(String path) {
		return getCfgFile().getDouble(path);
	}
}
