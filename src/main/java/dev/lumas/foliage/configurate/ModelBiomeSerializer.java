package dev.lumas.foliage.configurate;

import dev.lumas.foliage.objects.ModelBiome;
import dev.lumas.foliage.objects.data.SeasonColors;
import dev.lumas.foliage.objects.data.SeasonToggle;
import net.kyori.adventure.key.InvalidKeyException;
import net.kyori.adventure.key.Key;
import org.spongepowered.configurate.ConfigurationNode;
import org.spongepowered.configurate.RepresentationHint;
import org.spongepowered.configurate.serialize.SerializationException;
import org.spongepowered.configurate.serialize.TypeSerializer;

import java.lang.reflect.Type;
import java.nio.file.Path;

public final class ModelBiomeSerializer implements TypeSerializer<ModelBiome> {

    // Attach the source file to the root node before calling get()/set().
    // The serializer reads it back out here.
    public static final RepresentationHint<Path> SOURCE_PATH =
            RepresentationHint.of("foliage-source-path", Path.class);

    private static final String KEY_NODE = "key";
    private static final String SNOW_NODE = "show-snow-instead-of-rain";
    private static final String COLORS_NODE = "colors";

    @Override
    public ModelBiome deserialize(Type type, ConfigurationNode node) throws SerializationException {
        Path path = node.hint(SOURCE_PATH);
        if (path == null) {
            throw new SerializationException(
                    node,
                    type,
                    "No source path hint was set on the node before deserializing ModelBiome."
            );
        }

        Key key = readKey(node, path);

        SeasonToggle showSnow = node.node(SNOW_NODE).get(SeasonToggle.class);
        if (showSnow == null) {
            showSnow = new SeasonToggle();
        }

        SeasonColors colors = node.node(COLORS_NODE).get(SeasonColors.class);
        if (colors == null) {
            colors = new SeasonColors();
        }

        return new ModelBiome(key, path, showSnow, colors);
    }

    @Override
    public void serialize(Type type, ModelBiome biome, ConfigurationNode node) throws SerializationException {
        if (biome == null) {
            node.raw(null);
            return;
        }

        // key as "namespace:value", e.g. "minecraft:plains"
        node.node(KEY_NODE).set(biome.key().asString());

        // Delegates to SeasonToggle's / SeasonColors' registered serializers.
        node.node(SNOW_NODE).set(SeasonToggle.class, biome.showSnowInsteadOfRain());
        node.node(COLORS_NODE).set(SeasonColors.class, biome.colors());

        // path and customBiome are intentionally never written.
    }

    private Key readKey(ConfigurationNode node, Path path) throws SerializationException {
        String raw = node.node(KEY_NODE).getString();

        if (raw != null && !raw.isBlank()) {
            try {
                return Key.key(raw.trim());
            } catch (InvalidKeyException e) {
                throw new SerializationException(node, Key.class, "Invalid key in file: " + raw, e);
            }
        }

        // Not in the file -> derive from the path, e.g. minecraft/plains.yml -> minecraft:plains
        return keyFromPath(path);
    }

    private Key keyFromPath(Path path) throws SerializationException {
        String fileName = stripExtension(path.getFileName().toString());

        Path parent = path.getParent();
        String namespace;
        if (parent != null && parent.getFileName() != null) {
            namespace = parent.getFileName().toString();
        } else {
            namespace = Key.MINECRAFT_NAMESPACE;
        }

        try {
            return Key.key(namespace, fileName);
        } catch (InvalidKeyException e) {
            throw new SerializationException(Key.class, "Could not derive a key from path: " + path, e);
        }
    }

    private String stripExtension(String name) {
        if (name.endsWith(".yml")) {
            return name.substring(0, name.length() - ".yml".length());
        }
        if (name.endsWith(".yaml")) {
            return name.substring(0, name.length() - ".yaml".length());
        }
        return name;
    }
}