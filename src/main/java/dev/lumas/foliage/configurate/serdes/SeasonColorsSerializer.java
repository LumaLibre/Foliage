package dev.lumas.foliage.configurate.serdes;

import dev.lumas.foliage.constants.Season;
import dev.lumas.foliage.objects.SeasonPalette;
import dev.lumas.foliage.objects.data.SeasonProperties;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;
import org.spongepowered.configurate.ConfigurationNode;
import org.spongepowered.configurate.serialize.SerializationException;
import org.spongepowered.configurate.serialize.TypeSerializer;

import java.lang.reflect.Type;


@NullMarked
public final class SeasonColorsSerializer implements TypeSerializer<SeasonProperties> {

    @Override
    public SeasonProperties deserialize(Type type, ConfigurationNode node) throws SerializationException {
        SeasonProperties colors = new SeasonProperties();
        colors.spring = palette(node, Season.SPRING);
        colors.summer = palette(node, Season.SUMMER);
        colors.fall = palette(node, Season.FALL);
        colors.winter = palette(node, Season.WINTER);
        return colors;
    }

    @Override
    public void serialize(Type type, @Nullable SeasonProperties colors, ConfigurationNode node) throws SerializationException {
        if (colors == null) {
            node.raw(null);
            return;
        }
        for (Season season : Season.values()) {
            node.node(season.id()).set(SeasonPalette.class, colors.season(season));
        }
    }

    private SeasonPalette palette(ConfigurationNode node, Season season) throws SerializationException {
        SeasonPalette palette = node.node(season.id()).get(SeasonPalette.class);
        return palette != null ? palette : new SeasonPalette();
    }
}
