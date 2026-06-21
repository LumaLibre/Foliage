package dev.lumas.foliage.objects.data;

import lombok.Getter;
import lombok.experimental.Accessors;

@Getter
@Accessors(fluent = true)
public final class FoliageColor {

    private final int rgb;

    public FoliageColor(int rgb) {
        // Mask to 24 bits so an accidental alpha byte can't leak in.
        this.rgb = rgb & 0xFFFFFF;
    }

    public int red() {
        return (this.rgb >> 16) & 0xFF;
    }

    public int green() {
        return (this.rgb >> 8) & 0xFF;
    }

    public int blue() {
        return this.rgb & 0xFF;
    }

    public String toHex() {
        return String.format("#%06X", this.rgb);
    }

    @Override
    public String toString() {
        return this.toHex();
    }
}