package net.daolu.task;

import net.daolu.Main;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Bukkit;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.scheduler.BukkitRunnable;
import java.util.ArrayList;
import java.util.List;

public class MangThaiTask extends BukkitRunnable {
    private final Main plugin;
    private final MiniMessage mm = MiniMessage.miniMessage();

    public MangThaiTask(Main plugin) {
        this.plugin = plugin;
    }

    @Override
    public void run() {
        // Chỉ quét những người đang Online
        for (Player p : Bukkit.getOnlinePlayers()) {
            for (ItemStack item : p.getInventory().getContents()) {
                if (item == null || !item.hasItemMeta()) continue;

                ItemMeta meta = item.getItemMeta();
                var pdc = meta.getPersistentDataContainer();
                NamespacedKey kTime = new NamespacedKey(plugin, "thai_ky");

                if (pdc.has(kTime, PersistentDataType.INTEGER)) {
                    int time = pdc.get(kTime, PersistentDataType.INTEGER);
                    
                    if (time > 0) {
                        time--; // Trừ 1 giây mỗi lần quét (Online mới trừ)
                        pdc.set(kTime, PersistentDataType.INTEGER, time);
                        
                        // Cập nhật lại Lore hiển thị cho Cha Mẹ thấy
                        updateLore(meta, time, pdc);
                        item.setItemMeta(meta);
                    }
                }
            }
        }
    }

    private void updateLore(ItemMeta meta, int time, org.bukkit.persistence.PersistentDataContainer pdc) {
        List<net.kyori.adventure.text.Component> lore = new ArrayList<>();
        String father = pdc.get(new NamespacedKey(plugin, "ten_cha"), PersistentDataType.STRING);
        
        // Lấy định dạng lore từ config
        List<String> configLore = plugin.getConfig().getStringList("messages.item-pregnant-lore");
        for (String s : configLore) {
            s = s.replace("{father}", father != null ? father : "Ẩn danh")
                 .replace("{mother}", "Mẹ bầu") // Placeholder tạm
                 .replace("{time}", String.valueOf(time));
            lore.add(mm.deserialize(s));
        }
        meta.lore(lore);
    }
}
