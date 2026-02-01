package net.daolu.gui;

import net.daolu.Main;
import net.daolu.function.SdlFunctions;
import net.daolu.function.ThanhToanFunction;
import net.daolu.object.LinhDong;
import net.daolu.utils.Msg;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.*;

public class LinhDongGUI implements Listener {
    private static final Map<UUID, LinhDong> editMode = new HashMap<>();

    public void moMenu(Player p) {
        Inventory inv = Bukkit.createInventory(null, 27, Msg.get("gui-title-list"));
        int s = 10;
        for (LinhDong c : SdlFunctions.getListCon(p)) {
            String col = c.gioiTinh.equals("Nam") ? "<blue>" : "<light_purple>";
            inv.setItem(s++, make(Material.PLAYER_HEAD, col + c.ten, "<gray>Lv." + c.capDo));
        }
        p.openInventory(inv);
    }

    public void moChamSoc(Player p, LinhDong c) {
        Inventory inv = Bukkit.createInventory(p, 27, Msg.get("gui-title-care", "name", c.ten));
        inv.setItem(4, make(Material.PLAYER_HEAD, "<gold>" + c.ten, "<gray>Tuổi: " + c.tuoiTho));
        inv.setItem(8, make(Material.NAME_TAG, "<green>Đổi Tên", "<gray>Click để đổi"));
        inv.setItem(16, make(Material.GOLDEN_APPLE, "<green>Diên Thọ", "<gray>Hồi tuổi thọ"));
        // Thêm các nút Ăn/Chơi/Tu Luyện...
        p.openInventory(inv);
    }

    @EventHandler
    public void onClick(InventoryClickEvent e) {
        if (!(e.getWhoClicked() instanceof Player p)) return;
        String t = e.getView().getTitle();
        if (!t.contains("GIA PHẢ") && !t.contains("CHĂM SÓC")) return;
        e.setCancelled(true);
        if (e.getCurrentItem() == null) return;
        
        // Logic tìm con
        if (t.contains("GIA PHẢ")) {
            String n = MiniMessage.miniMessage().serialize(e.getCurrentItem().getItemMeta().displayName()).replaceAll("\\[.*?\\]", "").trim();
            // (Cách tìm tên đơn giản, nên dùng NBT lưu index để chuẩn hơn trong bản update sau)
            for(LinhDong c : SdlFunctions.getListCon(p)) if(n.contains(c.ten)) { moChamSoc(p, c); return; }
        }

        if (t.contains("CHĂM SÓC")) {
            // Lấy con từ title (Code mobile thì dùng cách này cho nhanh)
            LinhDong con = null; 
            for(LinhDong c : SdlFunctions.getListCon(p)) if(t.contains(c.ten)) con = c;
            if(con == null) return;

            ItemStack it = e.getCurrentItem();
            
            // Đổi tên
            if(it.getType() == Material.NAME_TAG) {
                p.closeInventory();
                editMode.put(p.getUniqueId(), con);
                p.sendMessage("Nhập tên mới:");
            }
            
            // Diên Thọ (Quét Config)
            if(it.getType() == Material.GOLDEN_APPLE) {
                ConfigurationSection sec = Main.getInstance().getConfig().getConfigurationSection("dientho");
                boolean found = false;
                if (sec != null) {
                    for(String k : sec.getKeys(false)) {
                        String type = sec.getString(k+".type", "ITEM");
                        int years = sec.getInt(k+".years");
                        
                        // Tận dụng logic check MI/Item của ThanhToan
                        if (type.equals("MMOITEMS")) {
                            if(ThanhToanFunction.checkTruMI(p, sec.getString(k+".mi-type"), sec.getString(k+".mi-id"), 1)) {
                                con.tuoiTho += years; found = true;
                            }
                        } else {
                            // Vanilla
                            if(ThanhToanFunction.xuLy(p, "dientho."+k)) { con.tuoiTho += years; found = true; }
                        }
                        if(found) break;
                    }
                }
                if(found) { p.playSound(p.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 1, 1); moChamSoc(p, con); }
                else Msg.send(p, "not-enough-resource", "amount", "1", "unit", "Thuốc");
            }
        }
    }

    @EventHandler
    public void onChat(AsyncPlayerChatEvent e) {
        Player p = e.getPlayer();
        if (editMode.containsKey(p.getUniqueId())) {
            e.setCancelled(true);
            String n = e.getMessage();
            if (n.equals("huy")) { editMode.remove(p.getUniqueId()); return; }
            
            if (ThanhToanFunction.xuLy(p, "chiphi.doiten")) {
                LinhDong c = editMode.remove(p.getUniqueId());
                c.ten = n;
                Bukkit.getScheduler().runTask(Main.getInstance(), () -> moChamSoc(p, c));
            }
        }
    }

    private ItemStack make(Material m, String n, String... l) {
        ItemStack i = new ItemStack(m); ItemMeta mt = i.getItemMeta();
        mt.displayName(MiniMessage.miniMessage().deserialize(n));
        // (Add Lore Code)
        i.setItemMeta(mt); return i;
    }
}
