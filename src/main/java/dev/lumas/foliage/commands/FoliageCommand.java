package dev.lumas.foliage.commands;

import dev.lumas.foliage.Foliage;
import dev.lumas.foliage.constants.Season;
import net.strokkur.commands.Command;
import net.strokkur.commands.Executes;
import net.strokkur.commands.Literal;
import org.bukkit.command.CommandSender;

@Command("foliage")
class FoliageCommand {

    @Executes("reload")
    void reload(CommandSender sender) {
        Foliage.instance().biomeManager().reload();
        sender.sendMessage("Reloaded");
    }

    @Executes("transient")
    void season(
        CommandSender sender,
        @Literal({"spring", "summer", "fall", "winter"}) String season
    ) {
        Season.CURRENT = Season.valueOf(season.toUpperCase());
        sender.sendMessage("Season set to " + Season.CURRENT);
    }
}
