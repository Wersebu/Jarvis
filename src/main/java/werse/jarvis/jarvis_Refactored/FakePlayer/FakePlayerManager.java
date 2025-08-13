package werse.jarvis.jarvis_Refactored.FakePlayer;

import com.comphenix.protocol.PacketType;
import com.comphenix.protocol.ProtocolLibrary;
import com.comphenix.protocol.ProtocolManager;
import com.comphenix.protocol.events.PacketContainer;
import com.comphenix.protocol.wrappers.EnumWrappers;
import com.comphenix.protocol.wrappers.PlayerInfoData;
import com.comphenix.protocol.wrappers.WrappedChatComponent;
import com.comphenix.protocol.wrappers.WrappedGameProfile;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Collections;
import java.util.EnumSet;
import java.util.UUID;

public class FakePlayerManager {
    private final ProtocolManager protocolManager;
    private final JavaPlugin plugin;
    private final UUID jarvisUUID = UUID.nameUUIDFromBytes("Jarvis".getBytes());
    private final String jarvisName = "Jarvis";
    private boolean spawned = false;

    public FakePlayerManager(JavaPlugin plugin) {
        this.plugin = plugin;
        this.protocolManager = ProtocolLibrary.getProtocolManager();
    }

    public void spawnFakePlayer() {
        if (spawned) return;

        WrappedGameProfile profile = new WrappedGameProfile(jarvisUUID, jarvisName);
        String displayName = plugin.getConfig().getString("general.TAB_FakePlayer.tab_name", "§a[Helper] Jarvis");

        PlayerInfoData data = new PlayerInfoData(
                profile,
                0,
                EnumWrappers.NativeGameMode.CREATIVE,
                WrappedChatComponent.fromText(displayName)
        );

        PacketContainer packet = protocolManager.createPacket(PacketType.Play.Server.PLAYER_INFO);
        packet.getPlayerInfoActions().writeSafely(0, EnumSet.of(EnumWrappers.PlayerInfoAction.ADD_PLAYER));
        packet.getPlayerInfoDataLists().writeSafely(0, Collections.singletonList(data));


        sendPacket(packet);
        spawned = true;
    }

    public void removeFakePlayer() {
        if (!spawned) return;

        WrappedGameProfile profile = new WrappedGameProfile(jarvisUUID, jarvisName);
        String displayName = plugin.getConfig().getString("general.TAB_FakePlayer.tab_name", "§a[Helper] Jarvis");

        PlayerInfoData data = new PlayerInfoData(
                profile,
                0,
                EnumWrappers.NativeGameMode.CREATIVE,
                WrappedChatComponent.fromText(displayName)
        );

        PacketContainer packet = protocolManager.createPacket(PacketType.Play.Server.PLAYER_INFO);
        packet.getPlayerInfoActions().writeSafely(0, EnumSet.of(EnumWrappers.PlayerInfoAction.REMOVE_PLAYER));
        packet.getPlayerInfoDataLists().write(0, Collections.singletonList(data));

        sendPacket(packet);
        spawned = false;
    }

    private void sendPacket(PacketContainer packet) {
        Bukkit.getOnlinePlayers().forEach(p -> {
            try {
                protocolManager.sendServerPacket(p, packet);
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });
    }
}
