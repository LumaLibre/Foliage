package dev.lumas.foliage.objects.data;

import dev.lumas.foliage.constants.Season;
import org.spongepowered.configurate.objectmapping.ConfigSerializable;

@ConfigSerializable
public final class SeasonToggle {
    public boolean spring = false;
    public boolean summer = false;
    public boolean fall = false;
    public boolean winter = false;

    public boolean isNone() {
        return !spring && !summer && !fall && !winter;
    }

    public boolean season(Season season) {
        return switch (season) {
            case SPRING -> spring;
            case SUMMER -> summer;
            case FALL -> fall;
            case WINTER -> winter;
        };
    }
}