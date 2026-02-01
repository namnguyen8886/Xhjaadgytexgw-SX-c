package net.daolu.events;

import net.daolu.Main;
import net.daolu.utils.Msg;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

public class ChonGioiTinh implements Listener {

    @EventHandler
    public void onJoin(PlayerJoinEvent e) {
        Player p = e.getPlayer();
        // Kiểm tra permission xem đã chọn giới tính chưa
        if (!p.hasPermission("daolu.gender.nam") && !p.hasPermission("daolu.gender.nu")) {
            // Delay 1 giây để load resource pack xong mới hiện GUI
            Bukkit.getScheduler().runTaskLater(Main.getInstance(), () -> openGui(p), 20L);
        }
    }

    private void openGui(Player p) {
        Inventory inv = Bukkit.createInventory(null, 9, MiniMessage.miniMessage().deserialize("<black><b>CHỌN GIỚI TÍNH</b>"));
        
        // Item Nam
        inv.setItem(3, makeItem(Material.BLUE_CONCRETE, "<blue><b>NAM NHÂN</b>", "<gray>Click để chọn giới tính Nam"));
        
        // Item Nữ
        inv.setItem(5, makeItem(Material.PINK_CONCRETE, "<light_purple><b>NỮ NHÂN</b>", "<gray>Click để chọn giới tính Nữ"));
        
        p.openInventory(inv);
    }

    @EventHandler
    public void onClick(InventoryClickEvent e) {
        if (e.getView().getTitle().contains("CHỌN GIỚI TÍNH")) {
            e.setCancelled(true); // Không cho lấy item
            
            if (e.getCurrentItem() == null) return;
            Player p = (Player) e.getWhoClicked();
            
            String cmd = "lp user " + p.getName() + " permission set daolu.gender.";
            
            if (e.getCurrentItem().getType() == Material.BLUE_CONCRETE) {
                cmd += "nam true";
                p.sendMessage(MiniMessage.miniMessage().deserialize(Main.getInstance().getConfig().getString("messages.prefix") + "<blue>Đã chọn giới tính Nam!"));
            } 
            else if (e.getCurrentItem().getType() == Material.PINK_CONCRETE) {
                cmd += "nu true";
                p.sendMessage(MiniMessage.miniMessage().deserialize(Main.getInstance().getConfig().getString("messages.prefix") + "<light_purple>Đã chọn giới tính Nữ!"));
            } 
            else return;

            // Chạy lệnh console để set quyền (Yêu cầu LuckPerms)
            Bukkit.dispatchCommand(Bukkit.getConsoleSender(), cmd);
            p.closeInventory();
        }
    }
    
    private ItemStack makeItem(Material m, String name, String lore) {
        ItemStack i = new ItemStack(m);
        ItemMeta meta = i.getItemMeta();
        meta.displayName(MiniMessage.miniMessage().deserialize(name));
        meta.lore(java.util.Collections.singletonList(MiniMessage.miniMessage().deserialize(lore)));
        i.setItemMeta(meta);
        return i;
    }
}
