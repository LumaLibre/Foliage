package dev.lumas.foliage;

import dev.lumas.foliage.commands.FoliageCommandBrigadier;
import dev.lumas.foliage.manager.BiomeManager;
import io.papermc.paper.plugin.lifecycle.event.types.LifecycleEvents;
import lombok.Getter;
import lombok.experimental.Accessors;
import dev.wyck.renderer.packet.PacketHandler;
import org.bukkit.plugin.java.JavaPlugin;

@Getter
@Accessors(fluent = true)
public final class Foliage extends JavaPlugin {

    @Getter
    private static Foliage instance;
    private PacketHandler packetHandler;
    private BiomeManager biomeManager;

    @Override
    public void onLoad() {
        instance = this;
        packetHandler = PacketHandler.of(this, PacketHandler.Injector.PROTOCOLLIB, PacketHandler.Priority.NORMAL);
        biomeManager = new BiomeManager(getDataPath(), packetHandler, getLogger());
        biomeManager.load();
    }

    @Override
    public void onEnable() {
        packetHandler.register();

        this.getLifecycleManager().registerEventHandler(LifecycleEvents.COMMANDS.newHandler(event -> {
            FoliageCommandBrigadier.register(event.registrar());
        }));
    }

    @Override
    public void onDisable() {
        packetHandler.unregister();
    }
}
