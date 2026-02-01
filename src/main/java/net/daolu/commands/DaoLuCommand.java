package net.daolu.commands;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.*;
import net.daolu.Main;
import net.daolu.function.*;
import net.daolu.utils.Msg;
import net.daolu.object.LinhDong;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import net.kyori.adventure.text.minimessage.MiniMessage;

import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import java.util.*;

@CommandAlias("daolu|dl")
public class DaoLuCommand extends BaseCommand {

    @Subcommand("cuoi")
    public void onCuoi(Player p, String t) {
        Player target = Bukkit.getPlayer(t);
        if (target == null) { Msg.send(p, "player-offline", "target", t); return; }
        
        // (Check loi ngo)
        
        if (!ThanhToanFunction.xuLy(p, "chiphi.cuoi")) return;

        SdlFunctions.setSdl(p, 999); SdlFunctions.setSdl(target, 999);
        SdlFunctions.setTenDaoLu(p, target.getName()); SdlFunctions.setTenDaoLu(target, p.getName());
        
        Msg.broadcast("marry-broadcast", "player", p.getName(), "target", target.getName());
    }

    @Subcommand("songtu")
    public void onSongTu(Player p) {
        if (SdlFunctions.getSdl(p) != 999) { Msg.send(p, "songtu-fail-single"); return; }
        Player vo = Bukkit.getPlayer(SdlFunctions.getTenDaoLu(p));
        if (vo == null) return;
        
        if (p.getLocation().distance(vo.getLocation()) > 3) { Msg.send(p, "songtu-distance"); return; }

        boolean pNam = p.hasPermission("daolu.gender.nam");
        boolean vNu = vo.hasPermission("daolu.gender.nu");

        if ((pNam && vNu) || (p.hasPermission("daolu.gender.nu") && vo.hasPermission("daolu.gender.nam"))) {
            Player me = p.hasPermission("daolu.gender.nu") ? p : vo;
            Player cha = (me == p) ? vo : p;

            if (SdlFunctions.getListCon(me).size() >= 10) { Msg.send(p, "family-max", "max", "10"); return; }

            if (Math.random() < 0.2) {
                ItemStack item = new ItemStack(Material.PAPER);
                ItemMeta meta = item.getItemMeta();
                meta.displayName(Msg.get("item-pregnant-name"));
                
                // Set Lore from Config
                List<net.kyori.adventure.text.Component> l = new ArrayList<>();
                for(String s : Main.getInstance().getConfig().getStringList("messages.item-pregnant-lore")) {
                     l.add(MiniMessage.miniMessage().deserialize(s.replace("{father}", cha.getName()).replace("{mother}", me.getName()).replace("{time}", "600")));
                }
                meta.lore(l);
                
                var pdc = meta.getPersistentDataContainer();
                pdc.set(new NamespacedKey(Main.getInstance(), "thai_ky"), PersistentDataType.INTEGER, 600);
                pdc.set(new NamespacedKey(Main.getInstance(), "ten_cha"), PersistentDataType.STRING, cha.getName());
                item.setItemMeta(meta);

                if (me.getInventory().firstEmpty() != -1) me.getInventory().addItem(item);
                Msg.broadcast("songtu-pregnant", "mother", me.getName(), "father", cha.getName());
            } else Msg.send(p, "songtu-fail");
        } else {
            Msg.send(p, "songtu-lgbt");
        }
    }

    @Subcommand("sinhcon")
    public void onSinh(Player p, String ten, String gt) {
        if (SdlFunctions.getListCon(p).size() >= 10) return;
        ItemStack h = p.getInventory().getItemInMainHand();
        var pdc = h.getItemMeta().getPersistentDataContainer();
        NamespacedKey k = new NamespacedKey(Main.getInstance(), "thai_ky");
        if (!h.hasItemMeta() || !pdc.has(k, PersistentDataType.INTEGER)) { Msg.send(p, "birth-item-error"); return; }

        int t = pdc.get(k, PersistentDataType.INTEGER);
        if (t > 0) { Msg.send(p, "birth-time-error", "time", ""+t); return; }

        if (!ThanhToanFunction.xuLy(p, "chiphi.sinhcon")) return;

        h.setAmount(h.getAmount() - 1);
        String g = gt.equalsIgnoreCase("nam") ? "Nam" : "Nữ";
        SdlFunctions.themCon(p, new LinhDong(ten, g));
        
        Msg.broadcast("birth-broadcast", "family", p.getName(), "baby", ten, "gender", g, "color", g.equals("Nam")?"<blue>":"<light_purple>");
    }

    @Subcommand("menu")
    public void onMenu(Player p) { new net.daolu.gui.LinhDongGUI().moMenu(p); }
}
