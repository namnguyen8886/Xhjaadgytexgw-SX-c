package net.daolu.function;

import net.daolu.Main;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.NamespacedKey;
import org.bukkit.persistence.PersistentDataType;

public class CheckTinVat {

    // Hàm check xem item trên tay có phải là Tín Vật (theo Config) không
    public static boolean laTinVat(ItemStack item) {
        if (item == null || item.getType() == Material.AIR) return false;

        // Lấy config
        String type = Main.getInstance().getConfig().getString("chiphi.cuoi.type", "VAULT");
        
        // Nếu config là VAULT hoặc POINTS thì không cần check item trên tay (trả về true luôn để code chạy tiếp đoạn thanh toán)
        if (type.equals("VAULT") || type.equals("POINTS")) return true;

        // Nếu config là ITEM hoặc MMOITEMS
        if (type.equals("ITEM")) {
            String matName = Main.getInstance().getConfig().getString("chiphi.cuoi.material", "DIAMOND");
            return item.getType() == Material.matchMaterial(matName);
        }
        
        if (type.equals("MMOITEMS")) {
            if (!item.hasItemMeta()) return false;
            String reqId = Main.getInstance().getConfig().getString("chiphi.cuoi.mi-id");
            var pdc = item.getItemMeta().getPersistentDataContainer();
            String iId = pdc.get(new NamespacedKey("mmoitems", "id"), PersistentDataType.STRING);
            return iId != null && iId.equalsIgnoreCase(reqId);
        }

        return false;
    }
}
