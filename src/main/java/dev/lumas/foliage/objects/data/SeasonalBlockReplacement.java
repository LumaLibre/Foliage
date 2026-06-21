package dev.lumas.foliage.objects.data;

import dev.lumas.foliage.constants.Season;
import org.bukkit.Material;

import java.util.List;

public record SeasonalBlockReplacement(
    Material original,
    Material replacement,
    List<Season> seasons
) {

    public boolean isApplicable(Season season) {
        return seasons.contains(season);
    }

    public static SeasonalBlockReplacement of(Material original, Material replacement, Season... seasons) {
        return new SeasonalBlockReplacement(original, replacement, List.of(seasons));
    }
}
