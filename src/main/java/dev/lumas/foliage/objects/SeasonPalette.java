package dev.lumas.foliage.objects;

import dev.lumas.foliage.objects.data.FoliageColor;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;
import org.spongepowered.configurate.objectmapping.ConfigSerializable;

@Getter
@ConfigSerializable
@Accessors(fluent = true)
@NoArgsConstructor
@AllArgsConstructor
public final class SeasonPalette {
    private FoliageColor skyColor;
    private FoliageColor waterColor;
    private FoliageColor waterFogColor;
    private FoliageColor grassColor;
    private FoliageColor treeColor;
    private FoliageColor fogColor;
    private Boolean snowInsteadOfRain;

    public boolean isEmpty() {
        return skyColor == null
                && waterColor == null
                && waterFogColor == null
                && grassColor == null
                && treeColor == null
                && fogColor == null
                && snowInsteadOfRain == null;
    }
}