package com.zei.dailyrewards;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class ZeiDailyRewards extends JavaPlugin implements CommandExecutor {

    private File dataFile;
    private FileConfiguration data;

    @Override
    public void onEnable() {
        if (!getDataFolder().exists()) getDataFolder().mkdir();
        dataFile = new File(getDataFolder(), "data.yml");
        if (!dataFile.exists()) {
            try { dataFile.createNewFile(); } catch (IOException e) { e.printStackTrace(); }
        }
        data = YamlConfiguration.loadConfiguration(dataFile);
        getCommand("zb:daily").setExecutor(this);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) return true;
        
        Player player = (Player) sender;
        String uuid = player.getUniqueId().toString();
        LocalDate today = LocalDate.now();

        String lastClaimStr = data.getString(uuid + ".lastClaim");
        int currentStreak = data.getInt(uuid + ".streak", 0);

        if (lastClaimStr != null) {
            LocalDate lastClaim = LocalDate.parse(lastClaimStr);
            long daysBetween = ChronoUnit.DAYS.between(lastClaim, today);

            if (daysBetween == 0) {
                player.sendMessage(ChatColor.translateAlternateColorCodes('&', "&4&lKAU SUDAH CLAIM DAILY!\n&6&lNEXT DAILY REWARDS 00:00 WIB"));
                return true;
            } else if (daysBetween > 1) {
                currentStreak = 0;
            }
        }

        int reward = (currentStreak >= 1) ? 400 : 200;
        Bukkit.dispatchCommand(Bukkit.getConsoleSender(), "eco give " + player.getName() + " " + reward);
        
        data.set(uuid + ".lastClaim", today.toString());
        data.set(uuid + ".streak", currentStreak + 1);
        saveData();

        player.sendMessage(ChatColor.translateAlternateColorCodes('&', "&2&lKAU SUDAH CLAIM DAILY!\n&9&lNEXT DAILY REWARDS 00:00 WIB"));
        return true;
    }

    private void saveData() {
        try { data.save(dataFile); } catch (IOException e) { e.printStackTrace(); }
    }
}
