package net.daolu.utils;

import net.daolu.Main;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import java.util.List;

public class Msg {
    private static final MiniMessage mm = MiniMessage.miniMessage();

    public static void send(CommandSender p, String path, String... args) {
        String prefix = Main.getInstance().getConfig().getString("messages.prefix", "");
        if (Main.getInstance().getConfig().isList("messages." + path)) {
            for (String s : Main.getInstance().getConfig().getStringList("messages." + path))
                p.sendMessage(mm.deserialize(prefix + parse(s, args)));
        } else {
            String s = Main.getInstance().getConfig().getString("messages." + path, path);
            p.sendMessage(mm.deserialize(prefix + parse(s, args)));
        }
    }

    public static void broadcast(String path, String... args) {
        String prefix = Main.getInstance().getConfig().getString("messages.prefix", "");
        if (Main.getInstance().getConfig().isList("messages." + path)) {
            for (String s : Main.getInstance().getConfig().getStringList("messages." + path))
                Bukkit.broadcast(mm.deserialize(prefix + parse(s, args)));
        } else {
            String s = Main.getInstance().getConfig().getString("messages." + path, path);
            Bukkit.broadcast(mm.deserialize(prefix + parse(s, args)));
        }
    }

    public static Component get(String path, String... args) {
        String s = Main.getInstance().getConfig().getString("messages." + path, path);
        return mm.deserialize(parse(s, args));
    }

    private static String parse(String s, String... args) {
        for (int i = 0; i < args.length; i += 2) {
            if (i + 1 < args.length) s = s.replace("{" + args[i] + "}", args[i + 1]);
        }
        return s;
    }
}
