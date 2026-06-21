package dev.lumas.foliage.configurate.serdes;

import dev.lumas.foliage.objects.SeasonPalette;
import dev.lumas.foliage.objects.data.FoliageColor;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;
import org.spongepowered.configurate.ConfigurationNode;
import org.spongepowered.configurate.serialize.SerializationException;
import org.spongepowered.configurate.serialize.TypeSerializer;

import java.lang.reflect.Type;

/**
 * Explicit serializer for {@link SeasonPalette}. Configurate's reflection-based object
 * mapper silently fails to populate fields on JDK 25, so each color is read/written by
 * hand through the scalar {@link FoliageColorSerializer}, which works on every JDK.
 */
@NullMarked
public final class SeasonPaletteSerializer implements TypeSerializer<SeasonPalette> {

    private static final String NONE = "NONE";

    @Override
    public SeasonPalette deserialize(Type type, ConfigurationNode node) throws SerializationException {
        return new SeasonPalette(
            node.node("sky-color").get(FoliageColor.class),
            node.node("water-color").get(FoliageColor.class),
            node.node("water-fog-color").get(FoliageColor.class),
            node.node("grass-color").get(FoliageColor.class),
            node.node("tree-color").get(FoliageColor.class),
            node.node("fog-color").get(FoliageColor.class),
            node.node("snow").getBoolean(false)
        );
    }

    @Override
    public void serialize(Type type, @Nullable SeasonPalette palette, ConfigurationNode node) throws SerializationException {
        if (palette == null) {
            node.raw(null);
            return;
        }
        write(node.node("sky-color"), palette.skyColor());
        write(node.node("water-color"), palette.waterColor());
        write(node.node("water-fog-color"), palette.waterFogColor());
        write(node.node("grass-color"), palette.grassColor());
        write(node.node("tree-color"), palette.treeColor());
        write(node.node("fog-color"), palette.fogColor());
        write(node.node("snow"), palette.snowInsteadOfRain());
    }


    private void write(ConfigurationNode node, @Nullable FoliageColor color) throws SerializationException {
        if (color == null) {
            node.set(NONE);
        } else {
            node.set(FoliageColor.class, color);
        }
    }

    private void write(ConfigurationNode node, @Nullable Object value) throws SerializationException {
        if (value != null) {
            node.set(value);
        }
    }
}
