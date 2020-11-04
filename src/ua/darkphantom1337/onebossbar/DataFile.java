package ua.darkphantom1337.onebossbar;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.UUID;

import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

public class DataFile {
	
	private FileConfiguration filecfg;
	private Main plugin;
	private File file;
	
	public DataFile(Main plugin) {
		this.plugin = plugin;
		setupDataFile();
		if (getDataFile().isSet("OneBossBar"))
			saveDataFile();
		else
			firstFill();
	}

	private void setupDataFile() {
		if (!plugin.getDataFolder().exists()) {
			plugin.getDataFolder().mkdir();
		}
		file = new File(plugin.getDataFolder(), "player-data.yml");
		if (!file.exists()) {
			try {
				file.createNewFile();
			} catch (IOException e) {
				e.printStackTrace();
			}
		}
		new YamlConfiguration();
		filecfg = YamlConfiguration.loadConfiguration(file);
	}

	private FileConfiguration getDataFile() {
		return filecfg;
	}

	public void saveDataFile() {
		try {
			filecfg.save(file);
		} catch (IOException r) {
			r.printStackTrace();
		}
	}

	public void reloadDataFile() {
		new YamlConfiguration();
		filecfg = YamlConfiguration.loadConfiguration(file);
	}

	private void firstFill() {
		getDataFile().set("OneBossBar", " File: config.yml || Author: DarkPhantom1337");
		saveDataFile();
	}

	public Boolean isProtect(UUID id) {
		if (getDataFile().isSet(id + ".StartProtect")) {
			return getDataFile().getBoolean(id + ".StartProtect");
		} else 
			return false;
	}
	
	public void startProtect(UUID id, Integer add) {
		getDataFile().set(id + ".StartProtect", true);
		getDataFile().set(id + ".ProtectTime", plugin.cfg.getI("ProtectTime") + add);
		saveDataFile();
	}
	
	public void setProtectTime(UUID id, Integer time) {
		getDataFile().set(id + ".ProtectTime", time);
		saveDataFile();
	}
	
	public void offProtect(UUID id) {
		getDataFile().set("" + id, null);
		saveDataFile();
	}

	public List<String> getL(String path) {
		return getDataFile().getStringList(path);
	}
	
	public String getMsg(String path) {
		return getDataFile().getString(path);
	}

	public Integer getI(String path) {
		return getDataFile().getInt(path);
	}
	
	public Double getD(String path) {
		return getDataFile().getDouble(path);
	}
}
