package dev.lumas.foliage.configurate.serdes;

import dev.lumas.foliage.constants.Season;
import dev.lumas.foliage.objects.data.SeasonalBlockReplacement;
import org.bukkit.Material;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;
import org.spongepowered.configurate.ConfigurationNode;
import org.spongepowered.configurate.serialize.SerializationException;
import org.spongepowered.configurate.serialize.TypeSerializer;

import java.lang.reflect.Type;
import java.util.List;

@NullMarked
public final class SeasonalBlockReplacementSerializer implements TypeSerializer<SeasonalBlockReplacement> {

    @Override
    public SeasonalBlockReplacement deserialize(Type type, ConfigurationNode node) throws SerializationException {
        Material original = node.node("original").get(Material.class);
        if (original == null) {
            throw new SerializationException(type, "missing original material");
        }
        Material replacement = node.node("replacement").get(Material.class);
        if (replacement == null) {
            throw new SerializationException(type, "missing replacement material");
        }
        List<Season> seasons = node.node("seasons").getList(Season.class);
        if (seasons == null) {
            seasons = List.of();
        }
        return new SeasonalBlockReplacement(original, replacement, seasons);
    }

    @Override
    public void serialize(Type type, @Nullable SeasonalBlockReplacement replacement, ConfigurationNode node) throws SerializationException {
        if (replacement == null) {
            node.raw(null);
            return;
        }
        node.node("original").set(Material.class, replacement.original());
        node.node("replacement").set(Material.class, replacement.replacement());
        node.node("seasons").setList(Season.class, replacement.seasons());
    }
}