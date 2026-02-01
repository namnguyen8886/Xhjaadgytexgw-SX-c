package net.daolu.function;

import net.daolu.Main;
import net.daolu.utils.Msg;
import net.milkbowl.vault.economy.Economy;
import org.black_ixx.playerpoints.PlayerPoints;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.RegisteredServiceProvider;

public class ThanhToanFunction {
    private static Economy econ = null;

    public static boolean xuLy(Player p, String path) {
        FileConfiguration cfg = Main.getInstance().getConfig();
        if (!cfg.contains(path)) return true;

        String type = cfg.getString(path + ".type", "ITEM").toUpperCase();
        int amount = cfg.getInt(path + ".amount", 0);
        String unit = "";
        boolean success = false;

        if (amount <= 0) return true;

        // 1. Vault
        if (type.equals("VAULT") && setupEco()) {
            unit = "$";
            if (econ.getBalance(p) >= amount) { econ.withdrawPlayer(p, amount); success = true; }
        }
        // 2. Points
        else if (type.equals("POINTS") && Bukkit.getPluginManager().isPluginEnabled("PlayerPoints")) {
            unit = "Points";
            var api = PlayerPoints.getInstance().getAPI();
            if (api.look(p.getUniqueId()) >= amount) { api.take(p.getUniqueId(), amount); success = true; }
        }
        // 3. MMOItems
        else if (type.equals("MMOITEMS")) {
            String miType = cfg.getString(path + ".mi-type");
            String miId = cfg.getString(path + ".mi-id");
            unit = miId;
            if (checkTruMI(p, miType, miId, amount)) success = true;
        }
        // 4. Vanilla
        else {
            String matName = cfg.getString(path + ".material", "STONE");
            unit = matName;
            Material mat = Material.matchMaterial(matName);
            if (mat != null && p.getInventory().contains(mat, amount)) {
                p.getInventory().removeItem(new ItemStack(mat, amount));
                success = true;
            }
        }

        if (success) Msg.send(p, "payment-success", "amount", ""+amount, "unit", unit);
        else Msg.send(p, "not-enough-resource", "amount", ""+amount, "unit", unit);
        return success;
    }

    public static boolean checkTruMI(Player p, String type, String id, int amount) {
        int count = 0;
        for (ItemStack i : p.getInventory().getContents()) {
            if (isMI(i, type, id)) count += i.getAmount();
        }
        if (count < amount) return false;

        int remain = amount;
        for (ItemStack i : p.getInventory().getContents()) {
            if (isMI(i, type, id)) {
                if (i.getAmount() > remain) { i.setAmount(i.getAmount() - remain); remain = 0; }
                else { remain -= i.getAmount(); i.setAmount(0); }
                if (remain <= 0) break;
            }
        }
        return true;
    }

    private static boolean isMI(ItemStack i, String type, String id) {
        if (i == null || !i.hasItemMeta()) return false;
        var pdc = i.getItemMeta().getPersistentDataContainer();
        String iId = pdc.get(new NamespacedKey("mmoitems", "id"), PersistentDataType.STRING);
        return iId != null && iId.equalsIgnoreCase(id);
    }

    private static boolean setupEco() {
        if (econ != null) return true;
        if (Bukkit.getPluginManager().getPlugin("Vault") == null) return false;
        var rsp = Bukkit.getServicesManager().getRegistration(Economy.class);
        if (rsp == null) return false;
        econ = rsp.getProvider();
        return econ != null;
    }
}
