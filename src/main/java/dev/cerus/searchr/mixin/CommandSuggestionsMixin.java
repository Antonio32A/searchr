package dev.cerus.searchr.mixin;

import dev.cerus.searchr.interfaces.Searchable;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.CommandSuggestions;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Disable suggestions while searching
 */
@Mixin(CommandSuggestions.class)
public class CommandSuggestionsMixin implements Searchable {

    private boolean searchEnabled;

    @Inject(method = "updateCommandInfo()V", at = @At("HEAD"), cancellable = true)
    public void injectUpdateCommandInfo(final CallbackInfo ci) {
        if (this.isSearchEnabled()) {
            ci.cancel();
        }
    }

    @Inject(method = "extractRenderState(Lnet/minecraft/client/gui/GuiGraphicsExtractor;II)V", at = @At("HEAD"), cancellable = true)
    public void injectExtractRenderState(final GuiGraphicsExtractor graphics, final int mouseX, final int mouseY, final CallbackInfo ci) {
        if (this.isSearchEnabled()) {
            ci.cancel();
        }
    }

    @Override
    public void setSearchSuggestion(final String suggestion) {
    }

    @Override
    public void enableSearch() {
        this.searchEnabled = true;
    }

    @Override
    public void disableSearch() {
        this.searchEnabled = false;
    }

    @Override
    public boolean isSearchEnabled() {
        return this.searchEnabled;
    }

}
