package net.daolu.events;

import net.daolu.Main;
import net.daolu.utils.Msg;
import net.daolu.function.CheckTinVat;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.inventory.EquipmentSlot;

public class DaoluKetNap implements Listener {

    @EventHandler
    public void onInteract(PlayerInteractEntityEvent e) {
        // Chỉ xử lý tay chính (tránh bị double event)
        if (e.getHand() != EquipmentSlot.HAND) return;
        
        // Chỉ xử lý khi click vào Player
        if (!(e.getRightClicked() instanceof Player target)) return;
        
        Player p = e.getPlayer();

        // Điều kiện: Phải Ngồi (Shift)
        if (p.isSneaking()) {
            
            // 1. Check xem có cầm tín vật không (Nếu config yêu cầu Item)
            if (!CheckTinVat.laTinVat(p.getInventory().getItemInMainHand())) {
                // Nếu config yêu cầu item mà không cầm -> Không làm gì cả (để tránh spam chat)
                // Hoặc Huynh có thể thêm Msg.send(p, "missing-wedding-ring");
                return;
            }

            // 2. Hiệu ứng tỏ tình
            p.getWorld().spawnParticle(Particle.HEART, target.getEyeLocation(), 5, 0.5, 0.5, 0.5);
            p.playSound(p.getLocation(), Sound.BLOCK_AMETHYST_BLOCK_CHIME, 1, 1);
            
            // 3. Gửi tin nhắn (Lấy từ Config Msg.java)
            Msg.send(p, "marry-sent", "target", target.getName());
            Msg.send(target, "marry-received", "player", p.getName());
            
            // (Lưu ý: Huynh cần thêm logic lưu lời mời vào Map tạm trong LoiNgoFunctions để lệnh /daolu dongy hoạt động nhé)
            net.daolu.function.LoiNgoFunctions.taoLoiMoi(p, target);
        }
    }
}
