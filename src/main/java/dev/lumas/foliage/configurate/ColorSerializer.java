package dev.lumas.foliage.configurate;

import dev.lumas.foliage.objects.data.Color;
import org.jspecify.annotations.NonNull;
import org.spongepowered.configurate.serialize.ScalarSerializer;
import org.spongepowered.configurate.serialize.SerializationException;

import java.lang.reflect.Type;
import java.util.function.Predicate;

public final class ColorSerializer extends ScalarSerializer<Color> {

    public ColorSerializer() {
        super(Color.class);
    }

    @Override
    public Color deserialize(@NonNull Type type, Object obj) throws SerializationException {
        String raw = obj.toString().trim();

        if (raw.isEmpty() || raw.equalsIgnoreCase("NONE")) {
            return null;
        }

        String hex = raw;
        if (hex.startsWith("#")) {
            hex = hex.substring(1);
        }

        if (hex.length() != 6) {
            throw new SerializationException(
                    type,
                    "Expected a 6-digit hex color (optionally prefixed with '#'), got: " + raw
            );
        }

        try {
            int value = Integer.parseInt(hex, 16);
            return new Color(value);
        } catch (NumberFormatException e) {
            throw new SerializationException(type, "Invalid hex color: " + raw);
        }
    }

    @Override
    protected @NonNull Object serialize(Color item, @NonNull Predicate<Class<?>> typeSupported) {
        return item.toHex();
    }
}