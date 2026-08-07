package dev.cerus.searchr.mixin;

import dev.cerus.searchr.Searchr;
import dev.cerus.searchr.config.ModConfig;
import net.minecraft.client.gui.components.ChatComponent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

/**
 * Modify chat history
 */
@Mixin(ChatComponent.class)
public class ChatComponentMixin {

    @ModifyConstant(method = "addRecentChat(Ljava/lang/String;)V", constant = @Constant(intValue = 100))
    public int maxMessages(final int original) {
        final ModConfig config = Searchr.getConfig();
        return config == null || !config.history.extendMaxHistory
                ? original : Math.max(original, config.history.maxHistory);
    }

}
