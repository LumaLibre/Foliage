package dev.lumas.foliage.util;

import com.google.common.base.Preconditions;
import org.jspecify.annotations.Nullable;

import java.util.function.Supplier;

public class Memoized<T> {

    @Nullable
    private final Supplier<T> supplier;
    @Nullable
    private T value;

    public static <T> Memoized<T> of(Supplier<T> supplier) {
        return new Memoized<>(supplier);
    }

    private Memoized(@Nullable Supplier<T> supplier) {
        this.supplier = supplier;
    }

    public T get() {
        if (this.value == null) {
            Preconditions.checkState(this.supplier != null, "Supplier cannot be null when value is null");
            this.value = this.supplier.get();
        }
        return this.value;
    }

    public T reload() {
        this.value = null;
        return get();
    }
}
