package net.daolu.function;

import org.bukkit.entity.Player;
import java.util.HashMap;
import java.util.UUID;

public class LoiNgoFunctions {
    // Map lưu: Người nhận -> Người gửi (Mỗi người chỉ nhận 1 lời mời 1 lúc)
    private static final HashMap<UUID, UUID> loiMoi = new HashMap<>();

    public static void taoLoiMoi(Player gui, Player nhan) {
        loiMoi.put(nhan.getUniqueId(), gui.getUniqueId());
        
        // Tự động xóa lời mời sau 30 giây (Tránh spam bộ nhớ)
        org.bukkit.Bukkit.getScheduler().runTaskLater(net.daolu.Main.getInstance(), () -> {
            if (loiMoi.containsKey(nhan.getUniqueId()) && loiMoi.get(nhan.getUniqueId()).equals(gui.getUniqueId())) {
                loiMoi.remove(nhan.getUniqueId());
                if (nhan.isOnline()) nhan.sendMessage("§cLời mời từ " + gui.getName() + " đã hết hạn.");
            }
        }, 600L); // 30s
    }

    public static boolean checkLoiMoi(Player nhan, Player gui) {
        if (!loiMoi.containsKey(nhan.getUniqueId())) return false;
        return loiMoi.get(nhan.getUniqueId()).equals(gui.getUniqueId());
    }

    public static void xoaLoiMoi(Player nhan) {
        loiMoi.remove(nhan.getUniqueId());
    }
}
