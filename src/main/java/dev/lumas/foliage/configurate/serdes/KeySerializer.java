package dev.lumas.foliage.configurate.serdes;

import net.kyori.adventure.key.InvalidKeyException;
import net.kyori.adventure.key.Key;
import org.jspecify.annotations.NullMarked;
import org.spongepowered.configurate.serialize.ScalarSerializer;
import org.spongepowered.configurate.serialize.SerializationException;

import java.lang.reflect.Type;
import java.util.function.Predicate;

@NullMarked
@SuppressWarnings("PatternValidation")
public final class KeySerializer extends ScalarSerializer<Key> {

    public KeySerializer() {
        super(Key.class);
    }

    @Override
    public Key deserialize(Type type, Object obj) throws SerializationException {
        String value = obj.toString();
        try {
            return Key.key(value);
        } catch (InvalidKeyException e) {
            throw new SerializationException(type, "invalid key " + value, e);
        }
    }

    @Override
    public Object serialize(Key item, Predicate<Class<?>> typeSupported) {
        return item.asString();
    }
}