package dev.lumas.foliage.objects.data;

import dev.lumas.foliage.constants.Season;
import dev.lumas.foliage.objects.SeasonPalette;
import org.spongepowered.configurate.objectmapping.ConfigSerializable;

@ConfigSerializable
public final class SeasonProperties {
    public SeasonPalette spring = new SeasonPalette();
    public SeasonPalette summer = new SeasonPalette();
    public SeasonPalette fall = new SeasonPalette();
    public SeasonPalette winter = new SeasonPalette();

    public SeasonPalette season(Season season) {
        return switch (season) {
            case SPRING -> spring;
            case SUMMER -> summer;
            case FALL -> fall;
            case WINTER -> winter;
        };
    }
}