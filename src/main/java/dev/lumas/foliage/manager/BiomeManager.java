package dev.lumas.foliage.manager;

import dev.lumas.foliage.configurate.serdes.FoliageColorSerializer;
import dev.lumas.foliage.configurate.serdes.SeasonBiomeSerializer;
import dev.lumas.foliage.configurate.serdes.SeasonColorsSerializer;
import dev.lumas.foliage.configurate.serdes.SeasonPaletteSerializer;
import dev.lumas.foliage.configurate.serdes.SeasonToggleSerializer;
import dev.lumas.foliage.constants.Season;
import dev.lumas.foliage.objects.SeasonBiome;
import dev.lumas.foliage.objects.SeasonPalette;
import dev.lumas.foliage.objects.data.SeasonProperties;
import dev.lumas.foliage.objects.data.SeasonToggle;
import dev.wyck.biome.CustomBiome;
import dev.wyck.keys.KeyChains;
import dev.wyck.keys.ResourceKey;
import dev.wyck.renderer.packet.PacketHandler;
import io.papermc.paper.registry.RegistryAccess;
import io.papermc.paper.registry.RegistryKey;
import net.kyori.adventure.key.Key;
import org.bukkit.Bukkit;
import org.bukkit.block.Biome;
import org.spongepowered.configurate.ConfigurationNode;
import org.spongepowered.configurate.ConfigurateException;
import org.spongepowered.configurate.serialize.TypeSerializerCollection;
import org.spongepowered.configurate.yaml.YamlConfigurationLoader;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.stream.Stream;


public final class BiomeManager {

    private static final String BIOMES_DIRECTORY = "biomes";

    private static final TypeSerializerCollection SERIALIZERS = TypeSerializerCollection.builder()
        .register(new FoliageColorSerializer())
        .register(SeasonPalette.class, new SeasonPaletteSerializer())
        .register(SeasonProperties.class, new SeasonColorsSerializer())
        .register(SeasonToggle.class, new SeasonToggleSerializer())
        .register(SeasonBiome.class, new SeasonBiomeSerializer())
        .registerAll(TypeSerializerCollection.defaults())
        .build();

    private final Path biomesDirectory;
    private final PacketHandler packetHandler;
    private final Logger logger;

    /** Loaded overrides, keyed by the vanilla biome key (e.g. {@code minecraft:plains}). */
    private final Map<Key, SeasonBiome> biomes = new LinkedHashMap<>();

    public BiomeManager(Path dataDirectory, PacketHandler packetHandler, Logger logger) {
        this.biomesDirectory = dataDirectory.resolve(BIOMES_DIRECTORY);
        this.packetHandler = packetHandler;
        this.logger = logger;
    }


    public void load() {
        this.createDefaults(List.of(Key.MINECRAFT_NAMESPACE));
        this.loadFromDisk();
        applyAll();
        logger.info("Registered " + biomes.size() + " season biome override(s).");
    }

    public void reload() {
        loadFromDisk();
        applyAll();
        logger.info("Reloaded " + biomes.size() + " season biome override(s).");
    }

    private void applyAll() {
        for (SeasonBiome biome : biomes.values()) {
            for (Season season : Season.values()) {
                try {
                    applySeason(biome, season);
                } catch (Exception e) {
                    logger.log(Level.SEVERE, "Failed to apply " + season.id() + " for biome " + biome.key().asString(), e);
                }
            }
        }
    }



    public void createDefaults(List<String> namespaces) {
        try {
            Files.createDirectories(biomesDirectory);
        } catch (IOException e) {
            logger.log(Level.SEVERE, "Could not create biomes directory: " + biomesDirectory, e);
            return;
        }

        int copied = 0;
        int generated = 0;
        for (Biome biome : RegistryAccess.registryAccess().getRegistry(RegistryKey.BIOME)) {
            Key biomeKey = biome.key();
            if (!namespaces.contains(biomeKey.namespace())) {
                continue;
            }

            Path file = fileFor(biomeKey);
            if (Files.exists(file)) {
                continue;
            }

            try {
                Files.createDirectories(file.getParent());
                if (copyBundled(biomeKey, file)) {
                    copied++;
                } else {
                    Files.writeString(file, defaultContents(biomeKey));
                    generated++;
                }
            } catch (IOException e) {
                logger.log(Level.SEVERE, "Could not write default biome file: " + file, e);
            }
        }

        int total = copied + generated;
        if (total > 0) {
            logger.info("Created " + total + " biome file(s): " + copied + " bundled, " + generated + " generated.");
        }
    }


    public SeasonBiome reload(Key biomeKey) {
        Path file = fileFor(biomeKey);
        if (!Files.isRegularFile(file)) {
            biomes.remove(biomeKey);
            return null;
        }

        SeasonBiome biome = read(file);
        if (biome == null) {
            return null;
        }

        biomes.put(biome.key(), biome);
        for (Season season : Season.values()) {
            applySeason(biome, season);
        }
        return biome;
    }


    public CustomBiome getRegistered(SeasonBiome biome, Season season) {
        ResourceKey resourceKey = biome.resourceKey(season);
        return KeyChains.biomes().get(resourceKey) instanceof CustomBiome registered ? registered : null;
    }

    /**
     * Registers (or updates) one season of one biome and points the packet handler at it.
     *
     * <p>Safe to call against a server that already has these biomes: a fresh class loader after a
     * reload sees an empty key chain even though the underlying registry still holds the biomes, so
     * this leans on the registry itself rather than on whether we remember registering them. The
     * virtual biome is dropped before being re-added because the collector rejects duplicate keys.
     */
    private void applySeason(SeasonBiome biome, Season season) {
        if (!biome.configured(season)) {
            return;
        }

        ResourceKey resourceKey = biome.resourceKey(season);
        if (!canRegister(resourceKey)) {
            logger.warning("Skipping " + resourceKey.asString() + ": new biomes can only be added at startup. "
                + "Restart the server to apply it.");
            return;
        }

        CustomBiome customBiome = biome.build(season);

        if (KeyChains.biomes().isRegistered(resourceKey)) {
            customBiome.modify();
        } else {
            customBiome.register();
        }

        packetHandler.removeBiome(resourceKey);
        packetHandler.appendBiome(biome.virtual(season));
    }

    /**
     * Whether this biome may be registered right now without growing the biome registry under
     * worlds that already exist.
     *
     * <p>A world sizes its global biome palette from the registry size when it is created. Adding
     * entries afterwards can make the registry need another bit, which the world never picks up
     * but joining clients do, so chunk sections on the global palette stop decoding. Biomes that
     * are already in the server registry, as after a plugin reload, are always fine.
     */
    private static boolean canRegister(ResourceKey resourceKey) {
        if (KeyChains.biomes().isRegistered(resourceKey) || Bukkit.getWorlds().isEmpty()) {
            return true;
        }
        return RegistryAccess.registryAccess().getRegistry(RegistryKey.BIOME).get(resourceKey) != null;
    }

    private void loadFromDisk() {
        biomes.clear();

        try {
            Files.createDirectories(biomesDirectory);
        } catch (IOException e) {
            logger.log(Level.SEVERE, "Could not create biomes directory: " + biomesDirectory, e);
            return;
        }

        try (Stream<Path> files = Files.walk(biomesDirectory)) {
            files.filter(BiomeManager::isYaml)
                .sorted()
                .forEach(file -> {
                    SeasonBiome biome = read(file);
                    if (biome != null) {
                        biomes.put(biome.key(), biome);
                    }
                });
        } catch (IOException e) {
            logger.log(Level.SEVERE, "Could not scan biomes directory: " + biomesDirectory, e);
        }
    }

    private SeasonBiome read(Path file) {
        YamlConfigurationLoader loader = YamlConfigurationLoader.builder()
            .path(file)
            .defaultOptions(options -> options.serializers(SERIALIZERS))
            .build();

        try {
            ConfigurationNode root = loader.load();
            root.hint(SeasonBiomeSerializer.SOURCE_PATH, file);
            return root.get(SeasonBiome.class);
        } catch (ConfigurateException e) {
            logger.log(Level.SEVERE, "Failed to load season biome file: " + file, e);
            return null;
        }
    }

    /**
     * Copies the bundled override for the given biome out of the jar (under
     * {@code biomes/<namespace>/<value>.yml}) into place on disk.
     *
     * @return {@code true} if a bundled resource existed and was copied, {@code false}
     *         when none is bundled so the caller should fall back to a generated template
     */
    private boolean copyBundled(Key biomeKey, Path file) throws IOException {
        String resource = resourcePathFor(biomeKey);
        try (InputStream in = BiomeManager.class.getClassLoader().getResourceAsStream(resource)) {
            if (in == null) {
                return false;
            }
            Files.copy(in, file);
            return true;
        }
    }

    /** A default, no-op override file: every color is NONE and no snow is forced. */
    private static String defaultContents(Key biomeKey) {
        StringBuilder out = new StringBuilder();
        out.append("# Seasonal colors for ").append(biomeKey.asString()).append(".\n");

        out.append("\nsettings:\n");
        for (Season season : Season.values()) {
            out.append("  ").append(season.id()).append(":\n");
            out.append("    snow: false\n");
            out.append("    sky-color: NONE\n");
            out.append("    water-color: NONE\n");
            out.append("    water-fog-color: NONE\n");
            out.append("    grass-color: NONE\n");
            out.append("    tree-color: NONE\n");
            out.append("    fog-color: NONE\n");
        }

        return out.toString();
    }

    /** The file backing a given vanilla biome key: {@code biomes/<namespace>/<value>.yml}. */
    private Path fileFor(Key biomeKey) {
        return biomesDirectory.resolve(biomeKey.namespace()).resolve(biomeKey.value() + ".yml");
    }

    /** The bundled resource path for a biome key: {@code biomes/<namespace>/<value>.yml}. */
    private static String resourcePathFor(Key biomeKey) {
        return BIOMES_DIRECTORY + "/" + biomeKey.namespace() + "/" + biomeKey.value() + ".yml";
    }

    private static boolean isYaml(Path path) {
        if (!Files.isRegularFile(path)) {
            return false;
        }
        String name = path.getFileName().toString();
        return name.endsWith(".yml") || name.endsWith(".yaml");
    }
}