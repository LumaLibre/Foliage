package dev.lumas.foliage.objects;

import dev.lumas.foliage.configurate.FoliageConfig;
import dev.lumas.foliage.constants.Season;
import dev.lumas.foliage.objects.data.FoliageColor;
import dev.lumas.foliage.objects.data.SeasonProperties;
import dev.lumas.foliage.objects.data.SeasonalBlockReplacement;
import lombok.Getter;
import lombok.experimental.Accessors;
import dev.wyck.biome.ClimateSettings;
import dev.wyck.biome.CustomBiome;
import dev.wyck.biome.TemperatureModifier;
import dev.wyck.keys.ResourceKey;
import dev.wyck.renderer.packet.data.VirtualBiome;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.key.Keyed;
import org.spongepowered.configurate.objectmapping.ConfigSerializable;

import java.nio.file.Path;
import java.util.function.Consumer;


@Getter
@ConfigSerializable
@Accessors(fluent = true)
public class SeasonBiome implements Keyed {

    private static final FoliageConfig CONFIG = FoliageConfig.instance();

    /** Key of the vanilla biome being overridden, e.g. {@code minecraft:plains}. */
    private final Key key;
    private final Path path;

    private final SeasonProperties settings;

    public SeasonBiome(Key key, Path path, SeasonProperties settings) {
        this.key = key;
        this.path = path;
        this.settings = settings;
    }

    public ResourceKey resourceKey(Season season) {
        return ResourceKey.fromString(key(season).asString());
    }

    @SuppressWarnings("PatternValidation")
    public Key key(Season season) {
        return Key.key("foliage", season.id() + "/" + key.value());
    }


    public boolean configured(Season season) {
        return !settings.season(season).isEmpty();
    }


    public CustomBiome build(Season season) {
        SeasonPalette palette = settings.season(season);
        ClimateSettings.Builder climate = ClimateSettings.builder();

        if (palette.snowInsteadOfRain()) {
            climate.temperatureModifier(TemperatureModifier.FROZEN);
            climate.temperature(0.14f);
        }

        CustomBiome.Builder builder = CustomBiome.builder()
                .resourceKey(resourceKey(season))
                .climateSettings(climate.build());

        applyColor(palette.waterColor(), builder::waterColor);
        applyColor(palette.skyColor(), builder::skyColor);
        applyColor(palette.waterFogColor(), builder::waterFogColor);
        applyColor(palette.grassColor(), builder::grassColor);
        applyColor(palette.treeColor(), builder::foliageColor);
        applyColor(palette.fogColor(), builder::fogColor);

        for (SeasonalBlockReplacement replacement : CONFIG.blockReplacements()) {
            if (replacement.isApplicable(season)) {
                builder.replace(replacement.original(), replacement.replacement());
            }
        }

        return builder.build();
    }


    public VirtualBiome virtual(Season season) {
        return VirtualBiome.builder()
                .biome(resourceKey(season))
                // Block update packets only evaluate this spatial gate, never biomeCondition, so the
                // season and world checks must live here or block updates apply off-season replacements.
                .conditional((player, chunkLocation) -> Season.CURRENT == season
                        && FoliageConfig.instance().enabledWorlds().contains(player.getWorld().key()))
                .biomeCondition((player, snapshot) -> this.key.equals(snapshot.biomeAt(7, 200, 7).key()))
                .build();
    }

    private void applyColor(FoliageColor color, Consumer<String> setter) {
        if (color != null) {
            setter.accept(color.toHex());
        }
    }
}
