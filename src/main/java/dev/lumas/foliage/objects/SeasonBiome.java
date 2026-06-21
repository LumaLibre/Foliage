package dev.lumas.foliage.objects;

import dev.lumas.foliage.configurate.FoliageConfig;
import dev.lumas.foliage.constants.Season;
import dev.lumas.foliage.objects.data.FoliageColor;
import dev.lumas.foliage.objects.data.SeasonProperties;
import dev.lumas.foliage.objects.data.SeasonalBlockReplacement;
import lombok.Getter;
import lombok.experimental.Accessors;
import me.outspending.biomesapi.biome.CustomBiome;
import me.outspending.biomesapi.keys.ResourceKey;
import me.outspending.biomesapi.renderer.packet.data.PhonyCustomBiome;
import me.outspending.biomesapi.wrapper.BiomeSettings;
import me.outspending.biomesapi.wrapper.environment.BiomeTempModifier;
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
        BiomeSettings.Builder settings = BiomeSettings.builder();

        if (palette.snowInsteadOfRain() == true) {
            settings.modifier(BiomeTempModifier.FROZEN);
            settings.temperature(0.14f);
        }

        CustomBiome.Builder builder = CustomBiome.builder()
                .resourceKey(resourceKey(season))
                .settings(settings.build());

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


    public PhonyCustomBiome phony(Season season, CustomBiome customBiome) {
        return customBiome.asPhony()
                .setBiomeCondition((player, snapshot) -> {
                    Key worldKey = player.getWorld().key();
                    if (!FoliageConfig.instance().enabledWorlds().contains(worldKey)) {
                        return false;
                    }
                    return Season.CURRENT == season && this.key.equals(snapshot.biomeAt(7, 200, 7).key());
                })
                .build();
    }

    private void applyColor(FoliageColor color, Consumer<String> setter) {
        if (color != null) {
            setter.accept(color.toHex());
        }
    }
}
