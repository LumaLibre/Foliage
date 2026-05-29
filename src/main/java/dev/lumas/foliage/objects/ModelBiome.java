package dev.lumas.foliage.objects;

import dev.lumas.foliage.constants.Season;
import dev.lumas.foliage.objects.data.SeasonColors;
import dev.lumas.foliage.objects.data.SeasonToggle;
import lombok.Getter;
import lombok.experimental.Accessors;
import me.outspending.biomesapi.biome.CustomBiome;
import me.outspending.biomesapi.registry.BiomeResourceKey;
import me.outspending.biomesapi.renderer.packet.data.PhonyCustomBiome;
import me.outspending.biomesapi.wrapper.BiomeSettings;
import me.outspending.biomesapi.wrapper.environment.BiomeTempModifier;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.key.Keyed;
import org.spongepowered.configurate.objectmapping.ConfigSerializable;

import java.nio.file.Path;

@Getter
@ConfigSerializable
@Accessors(fluent = true)
public class ModelBiome implements Keyed {

    private final Key key;
    private final Path path;

    private final SeasonToggle showSnowInsteadOfRain;
    private final SeasonColors colors;

    // Used by ModelBiomeSerializer.
    public ModelBiome(Key key, Path path, SeasonToggle showSnowInsteadOfRain, SeasonColors colors) {
        this.key = key;
        this.path = path;
        this.showSnowInsteadOfRain = showSnowInsteadOfRain;
        this.colors = colors;
    }


    public PhonyCustomBiome createCustomBiome(Season season) {
        SeasonPalette palette = colors.season(season);
        BiomeTempModifier snowfall = showSnowInsteadOfRain.season(season) ? BiomeTempModifier.FROZEN : BiomeTempModifier.NONE;
        Key key = key(season);

        return CustomBiome.builder()
                .resourceKey(BiomeResourceKey.fromString(key.asString()))
                .settings(BiomeSettings.builder().modifier(snowfall).build())
                .skyColor(palette.skyColor().toHex())
                .waterColor(palette.waterColor().toHex())
                .waterFogColor(palette.waterFogColor().toHex())
                .grassColor(palette.grassColor().toHex())
                .foliageColor(palette.treeColor().toHex())
                .fogColor(palette.fogColor().toHex())
                .build()
                .asPhony()
                .setBiomeCondition((_, snapshot) ->
                        snapshot.centerBiome().key().equals(key)
                )
                .build();
    }

    public Key key(Season season) {
        return Key.key("foliage", season.name() + "/" + key.value());
    }
}

//    public boolean modifyPlants = false;
//    public boolean freezeInWinter = false;
//    public int temperatureDifference = 15; -> TODO: Remove