package dev.cerus.searchr.mixin;

import dev.cerus.searchr.Searchr;
import dev.cerus.searchr.config.ModConfig;
import net.minecraft.client.CommandHistory;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

/**
 * Modify command history
 */
@Mixin(CommandHistory.class)
public class CommandHistoryMixin {

    @ModifyConstant(method = "addCommand(Ljava/lang/String;)V", constant = @Constant(intValue = 50))
    public int maxCommands(final int original) {
        final ModConfig config = Searchr.getConfig();
        return config == null || !config.history.extendMaxHistory
                ? original : Math.max(original, config.history.maxHistory);
    }

}
