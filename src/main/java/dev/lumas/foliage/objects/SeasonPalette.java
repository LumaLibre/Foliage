package dev.lumas.foliage.objects;

import dev.lumas.foliage.objects.data.Color;
import lombok.Getter;
import lombok.experimental.Accessors;
import org.spongepowered.configurate.objectmapping.ConfigSerializable;

@Getter
@ConfigSerializable
@Accessors(fluent = true)
public final class SeasonPalette {
    private Color skyColor;
    private Color waterColor;
    private Color waterFogColor;
    private Color grassColor;
    private Color treeColor;
    private Color fogColor;
}