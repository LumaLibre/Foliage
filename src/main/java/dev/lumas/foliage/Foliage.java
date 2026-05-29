package dev.lumas.foliage;

import lombok.Getter;
import lombok.experimental.Accessors;
import me.outspending.biomesapi.renderer.packet.PacketHandler;
import org.bukkit.plugin.java.JavaPlugin;

@Accessors(fluent = true)
public final class Foliage extends JavaPlugin {

    @Getter
    private static Foliage instance;
    private static PacketHandler packetHandler;

    @Override
    public void onLoad() {
        instance = this;
        packetHandler = PacketHandler.of(this);
    }

    @Override
    public void onEnable() {
        packetHandler.register();
    }

    @Override
    public void onDisable() {
        packetHandler.unregister();
    }
}
