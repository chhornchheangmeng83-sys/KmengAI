package com.kmengai.spearcraftblock;

import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.plugin.java.JavaPlugin;

public class SpearCraftBlockPlugin extends JavaPlugin {

    private CraftListener craftListener;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        craftListener = new CraftListener(this);
        getServer().getPluginManager().registerEvents(craftListener, this);
        getLogger().info("SpearCraftBlock enabled. Players cannot craft spears.");
    }

    @Override
    public void onDisable() {
        getLogger().info("SpearCraftBlock disabled.");
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!command.getName().equalsIgnoreCase("spearcraftblock")) return false;
        if (args.length == 1 && args[0].equalsIgnoreCase("reload")) {
            if (!sender.hasPermission("spearcraftblock.admin")) {
                sender.sendMessage(colorize("&cYou don't have permission to do that."));
                return true;
            }
            reloadConfig();
            sender.sendMessage(colorize("&aSpearCraftBlock config reloaded."));
            return true;
        }
        sender.sendMessage(colorize("&eUsage: /spearcraftblock reload"));
        return true;
    }

    /** Translates '&' color codes. */
    public static String colorize(String text) {
        return text.replace('&', '§');
    }
}
