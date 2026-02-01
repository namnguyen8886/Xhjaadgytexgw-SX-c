package net.daolu.object;

public class LinhDong {
    public String ten;
    public String gioiTinh;
    public int capDo = 1, exp = 0, noBung = 80, vuiVe = 50, tuoiTho = 100;

    public LinhDong(String ten, String gt) { this.ten = ten; this.gioiTinh = gt; }
    
    public LinhDong(String d, boolean l) {
        try {
            String[] p = d.split(";");
            this.ten = p[0];
            this.capDo = Integer.parseInt(p[1]);
            this.exp = Integer.parseInt(p[2]);
            this.noBung = Integer.parseInt(p[3]);
            this.vuiVe = Integer.parseInt(p[4]);
            this.tuoiTho = Integer.parseInt(p[5]);
            this.gioiTinh = (p.length>=7) ? p[6] : "Nam";
        } catch (Exception e) { this.ten = "Error"; this.gioiTinh="Nam"; }
    }

    public String toData() { return ten+";"+capDo+";"+exp+";"+noBung+";"+vuiVe+";"+tuoiTho+";"+gioiTinh; }
    public int getMaxTuoi() { return 50 + (capDo * 50); }
    public int getMaxExp() { return capDo * 100; }
    public boolean isAlive() { return tuoiTho > 0; }
}
