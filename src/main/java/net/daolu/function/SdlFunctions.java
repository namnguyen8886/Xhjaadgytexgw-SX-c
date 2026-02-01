package net.daolu.function;

import org.bukkit.entity.Player;
import net.daolu.object.LinhDong;
import java.util.*;

public class SdlFunctions {
    // Cache dữ liệu trong RAM (Nhanh hơn đọc file liên tục)
    public static final HashMap<UUID, Integer> soLuong = new HashMap<>();
    public static final HashMap<UUID, String> tenDaoLu = new HashMap<>();
    public static final HashMap<UUID, List<LinhDong>> khoLinhDong = new HashMap<>();

    // --- XỬ LÝ ĐẠO LỮ (VỢ/CHỒNG) ---
    public static int getSdl(Player p) { 
        return soLuong.getOrDefault(p.getUniqueId(), 0); 
    }
    
    public static void setSdl(Player p, int sl) { 
        soLuong.put(p.getUniqueId(), sl); 
    }
    
    public static String getTenDaoLu(Player p) { 
        return tenDaoLu.getOrDefault(p.getUniqueId(), ""); 
    }
    
    public static void setTenDaoLu(Player p, String ten) { 
        tenDaoLu.put(p.getUniqueId(), ten); 
    }
    
    public static void xoaDaoLu(Player p) {
        soLuong.put(p.getUniqueId(), 0);
        tenDaoLu.remove(p.getUniqueId());
    }

    // --- XỬ LÝ CON CÁI (GIA PHẢ) ---
    public static List<LinhDong> getListCon(Player p) {
        return khoLinhDong.getOrDefault(p.getUniqueId(), new ArrayList<>());
    }

    public static void themCon(Player p, LinhDong con) {
        List<LinhDong> list = getListCon(p);
        list.add(con);
        khoLinhDong.put(p.getUniqueId(), list);
    }
}
