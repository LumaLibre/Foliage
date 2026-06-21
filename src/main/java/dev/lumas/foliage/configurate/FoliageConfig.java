package dev.lumas.foliage.configurate;

import dev.lumas.foliage.Foliage;
import dev.lumas.foliage.configurate.serdes.KeySerializer;
import dev.lumas.foliage.configurate.serdes.SeasonalBlockReplacementSerializer;
import dev.lumas.foliage.objects.data.SeasonalBlockReplacement;
import dev.lumas.foliage.util.Lazy;
import lombok.Getter;
import lombok.experimental.Accessors;
import net.kyori.adventure.key.Key;
import org.bukkit.Material;
import org.spongepowered.configurate.CommentedConfigurationNode;
import org.spongepowered.configurate.ConfigurateException;
import org.spongepowered.configurate.objectmapping.ConfigSerializable;
import org.spongepowered.configurate.yaml.NodeStyle;
import org.spongepowered.configurate.yaml.YamlConfigurationLoader;

import java.nio.file.Path;
import java.util.List;

import static dev.lumas.foliage.constants.Season.FALL;
import static dev.lumas.foliage.constants.Season.SPRING;
import static dev.lumas.foliage.constants.Season.WINTER;

@Getter
@Accessors(fluent = true)
@ConfigSerializable
public final class FoliageConfig {

    private static final Lazy<YamlConfigurationLoader> LOADER = Lazy.of(() -> {
        Path file = Foliage.instance().getDataPath().resolve("config.yml");
        return YamlConfigurationLoader.builder()
            .path(file)
            .nodeStyle(NodeStyle.BLOCK)
            .indent(2)
            .defaultOptions(opts ->
                opts.serializers(serdes -> serdes
                    .registerExact(Key.class, new KeySerializer())
                    .registerExact(SeasonalBlockReplacement.class, new SeasonalBlockReplacementSerializer())
                )
            )
            .build();
    });

    public static final Lazy.Memorized<FoliageConfig> MEMORIZED = Lazy.memorized(() -> {
        YamlConfigurationLoader loader = LOADER.get();
        try {
            CommentedConfigurationNode root = loader.load();
            FoliageConfig loaded = root.get(FoliageConfig.class, new FoliageConfig());

            root.set(FoliageConfig.class, loaded);
            loader.save(root);
            return loaded;
        } catch (ConfigurateException e) {
            throw new RuntimeException(e);
        }
    });

    public static FoliageConfig instance() {
        return MEMORIZED.get();
    }

    private List<Key> enabledWorlds = List.of(Key.key("worlds:main_seasons"));

    private List<SeasonalBlockReplacement> blockReplacements = List.of(
        SeasonalBlockReplacement.of(Material.BIRCH_LEAVES, Material.ACACIA_LEAVES, WINTER, FALL, SPRING),
        SeasonalBlockReplacement.of(Material.SPRUCE_LEAVES, Material.ACACIA_LEAVES, WINTER, FALL, SPRING)
    );
}
