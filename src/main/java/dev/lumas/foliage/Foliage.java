package dev.lumas.foliage;

import dev.lumas.foliage.commands.FoliageCommandBrigadier;
import dev.lumas.foliage.manager.BiomeManager;
import io.papermc.paper.plugin.lifecycle.event.types.LifecycleEvents;
import lombok.Getter;
import lombok.experimental.Accessors;
import me.outspending.biomesapi.renderer.packet.PacketHandler;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.List;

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
        packetHandler = PacketHandler.of(this);
    }

    @Override
    public void onEnable() {
        biomeManager = new BiomeManager(getDataPath(), packetHandler, getLogger());
        biomeManager.load();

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
