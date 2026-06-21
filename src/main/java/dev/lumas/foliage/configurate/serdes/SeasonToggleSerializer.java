package dev.lumas.foliage.configurate.serdes;

import dev.lumas.foliage.constants.Season;
import dev.lumas.foliage.objects.data.SeasonToggle;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;
import org.spongepowered.configurate.ConfigurationNode;
import org.spongepowered.configurate.serialize.SerializationException;
import org.spongepowered.configurate.serialize.TypeSerializer;

import java.lang.reflect.Type;

/**
 * Explicit serializer for {@link SeasonToggle}. Reads each season's boolean by hand
 * because the reflection-based object mapper does not populate fields on JDK 25.
 */
@NullMarked
public final class SeasonToggleSerializer implements TypeSerializer<SeasonToggle> {

    @Override
    public SeasonToggle deserialize(Type type, ConfigurationNode node) {
        SeasonToggle toggle = new SeasonToggle();
        toggle.spring = node.node(Season.SPRING.id()).getBoolean(false);
        toggle.summer = node.node(Season.SUMMER.id()).getBoolean(false);
        toggle.fall = node.node(Season.FALL.id()).getBoolean(false);
        toggle.winter = node.node(Season.WINTER.id()).getBoolean(false);
        return toggle;
    }

    @Override
    public void serialize(Type type, @Nullable SeasonToggle toggle, ConfigurationNode node) throws SerializationException {
        if (toggle == null) {
            node.raw(null);
            return;
        }
        for (Season season : Season.values()) {
            node.node(season.id()).set(toggle.season(season));
        }
    }
}
