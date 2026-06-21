package dev.lumas.foliage.configurate.serdes;

import dev.lumas.foliage.Foliage;
import dev.lumas.foliage.objects.SeasonBiome;
import dev.lumas.foliage.objects.data.SeasonProperties;
import net.kyori.adventure.key.InvalidKeyException;
import net.kyori.adventure.key.Key;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;
import org.spongepowered.configurate.ConfigurationNode;
import org.spongepowered.configurate.RepresentationHint;
import org.spongepowered.configurate.serialize.SerializationException;
import org.spongepowered.configurate.serialize.TypeSerializer;

import java.lang.reflect.Type;
import java.nio.file.Path;

@NullMarked
@SuppressWarnings("PatternValidation")
public final class SeasonBiomeSerializer implements TypeSerializer<SeasonBiome> {

    public static final RepresentationHint<Path> SOURCE_PATH = RepresentationHint.of(Foliage.instance().getDataPath().toString(), Path.class);

    private static final String KEY_NODE = "key";
    private static final String SETTINGS_NODE = "settings";

    @Override
    public SeasonBiome deserialize(Type type, ConfigurationNode node) throws SerializationException {
        Path path = node.hint(SOURCE_PATH);
        if (path == null) {
            throw new SerializationException(
                    node,
                    type,
                    "No source path hint was set on the node before deserializing ModelBiome."
            );
        }

        Key key = readKey(node, path);

        SeasonProperties settings = node.node(SETTINGS_NODE).get(SeasonProperties.class);
        if (settings == null) {
            settings = new SeasonProperties();
        }

        return new SeasonBiome(key, path, settings);
    }

    @Override
    public void serialize(Type type, @Nullable SeasonBiome biome, ConfigurationNode node) throws SerializationException {
        if (biome == null) {
            node.raw(null);
            return;
        }

        node.node(KEY_NODE).set(biome.key().asString());
        node.node(SETTINGS_NODE).set(SeasonProperties.class, biome.settings());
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