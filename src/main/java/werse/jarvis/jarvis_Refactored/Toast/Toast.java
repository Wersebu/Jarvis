package werse.jarvis.jarvis_Refactored.Toast;

import com.loohp.interactivechat.api.InteractiveChatAPI;
import com.loohp.interactivechat.nms.NMS;
import com.loohp.interactivechat.objectholders.ICPlayer;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.java.JavaPlugin;
import werse.jarvis.jarvis_Refactored.Jarvis_Refactored;
import werse.jarvis.jarvis_Refactored.logs.LogingSystem;

public class Toast {
    public void createNewToast(Player player, Material material, int customModelData, String text) {

        if (Bukkit.getPluginManager().isPluginEnabled("InteractiveChat")) {
            ICPlayer icp = InteractiveChatAPI.getICPlayer(player);
            ItemStack item = new ItemStack(material);
            ItemMeta itemMeta = item.getItemMeta();
            itemMeta.setCustomModelData(customModelData);
            item.setItemMeta(itemMeta);
            NMS.getInstance().sendToast(icp, player, text, item);
        } else {
            new LogingSystem(JavaPlugin.getPlugin(Jarvis_Refactored.class)).logToConsole("WARN", "Aby używać Toast musisz posiadać plugin InteractiveChat");
        }



    }
}
