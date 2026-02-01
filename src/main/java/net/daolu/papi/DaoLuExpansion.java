package net.daolu.papi;

import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import net.daolu.function.SdlFunctions;

public class DaoLuExpansion extends PlaceholderExpansion {

    @Override
    public @NotNull String getIdentifier() {
        return "daolu"; // Đây là cái đầu tố: %daolu_...%
    }

    @Override
    public @NotNull String getAuthor() {
        return "ThanhHuMon";
    }

    @Override
    public @NotNull String getVersion() {
        return "1.0";
    }

    @Override
    public boolean canRegister() {
        return true;
    }

    @Override
    public boolean persist() {
        return true;
    }

    @Override
    public String onPlaceholderRequest(Player p, @NotNull String params) {
        if (p == null) return "";

        int soLuong = SdlFunctions.getSdl(p);
        String danhSach = SdlFunctions.getTenDaoLu(p);

        // 1. %daolu_soluong% -> Trả về số hoặc trạng thái
        if (params.equals("soluong")) {
            if (soLuong == 999) return "Đã Cưới";
            return String.valueOf(soLuong);
        }

        // 2. %daolu_ten% -> Thông minh (Tự chuyển đổi Vợ/List)
        if (params.equals("ten")) {
            if (danhSach.isEmpty()) return "Độc toàn thân";
            return danhSach; // Nó tự trả về "Vợ A" hoặc "A, B, C" do lúc lưu mình đã xử lý
        }

        // 3. %daolu_vo% -> Chỉ hiện khi có vợ
        if (params.equals("vo")) {
            if (soLuong == 999) return danhSach; // Trả về tên vợ
            return "Chưa có vợ";
        }
        
        // 4. %daolu_list% -> Chỉ hiện list đạo lữ
        if (params.equals("list")) {
            if (soLuong == 999) return "Không có (Đã cưới vợ)";
            return danhSach.isEmpty() ? "Trống" : danhSach;
        }

        return null; // Placeholder không tồn tại
    }
}
