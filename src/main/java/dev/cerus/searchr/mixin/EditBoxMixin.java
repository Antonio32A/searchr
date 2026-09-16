package dev.cerus.searchr.mixin;

import com.mojang.blaze3d.platform.InputConstants;
import dev.cerus.searchr.config.ModConfig;
import dev.cerus.searchr.interfaces.Configurable;
import dev.cerus.searchr.interfaces.Searchable;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EditBox.class)
public abstract class EditBoxMixin extends AbstractWidget implements Searchable, Configurable {

    // Used to add an alpha value of 255 to colors
    private static final int MASK = 0xFF000000;

    @Shadow @Final private Font font;
    @Shadow private String value;
    @Shadow private int textX;
    @Shadow private int textY;

    private ModConfig config;
    private boolean searchEnabled;
    private String textLower;
    private String searchSuggestion;
    private String searchSuggestionLower;

    public EditBoxMixin(final int x, final int y, final int width, final int height, final Component message) {
        super(x, y, width, height, message);
    }

    @Shadow
    public abstract void moveCursorToStart(boolean hasShiftDown);

    @Shadow
    public abstract void moveCursorToEnd(boolean hasShiftDown);

    @Shadow
    public abstract void setSuggestion(String suggestion);

    @Inject(
            method = "extractWidgetRenderState(Lnet/minecraft/client/gui/GuiGraphicsExtractor;IIF)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/util/Mth;clamp(III)I", shift = At.Shift.AFTER)
    )
    private void injectOnExtractWidgetRenderState(final GuiGraphicsExtractor graphics, final int mouseX, final int mouseY, final float delta, final CallbackInfo ci) {
        if (this.searchEnabled) {
            final int posX = this.textX;
            final int posY = this.textY;

            if (this.searchSuggestion == null) {
                if (this.value.isEmpty()) {
                    // Show placeholder
                    graphics.text(this.font, Component.translatable("text.searchr.typeToSearch"), posX, posY, this.config.colors.colorPlaceholder | MASK, true);
                } else {
                    // Show not found
                    final Component infoText = Component.empty().append(Component.translatable("text.searchr.notFound")).append(" ");
                    graphics.text(this.font, infoText, posX, posY, this.config.colors.colorNotFoundPrefix | MASK, true);
                    graphics.text(this.font, this.value, posX + 1 + this.font.width(infoText), posY, this.config.colors.colorNotFoundSuffix | MASK, true);
                }
            } else {
                // Draw search result
                graphics.text(this.font, this.searchSuggestion, posX, posY, this.config.colors.colorSearch | MASK, true);

                if (this.value != null && !this.value.isBlank()) {
                    final int start = this.searchSuggestionLower.indexOf(this.textLower);
                    if (start < 0) {
                        return;
                    }

                    // Draw highlighter
                    final int startOffset = this.font.width(this.searchSuggestion.substring(0, start)) + posX;
                    final int lineWidth = this.font.width(this.value);
                    graphics.horizontalLine(startOffset, startOffset + lineWidth, posY + this.font.lineHeight, this.config.colors.colorSearchHighlight | MASK);
                }
            }
        }
    }

    @Inject(method = "keyPressed(Lnet/minecraft/client/input/KeyEvent;)Z", at = @At("HEAD"), cancellable = true)
    public void injectOnKeyPressed(final KeyEvent keyEvent, final CallbackInfoReturnable<Boolean> ci) {
        // Block a bunch of special keys while search is enabled
        int keyCode = keyEvent.key();
        if (this.isSearchEnabled() && (keyCode == InputConstants.KEY_LEFT
                                       || keyCode == InputConstants.KEY_RIGHT
                                       || keyCode == InputConstants.KEY_HOME
                                       || keyCode == InputConstants.KEY_END
                                       || keyEvent.isSelectAll()
                                       || keyEvent.isPaste())) {
            ci.setReturnValue(true);
        }
    }

    @Inject(method = "onValueChange(Ljava/lang/String;)V", at = @At("HEAD"), cancellable = true)
    public void injectOnValueChange(final String value, final CallbackInfo ci) {
        this.textLower = value.toLowerCase();
    }

    @Redirect(
            method = "extractWidgetRenderState(Lnet/minecraft/client/gui/GuiGraphicsExtractor;IIF)V",
            at = @At(value = "INVOKE", target = "Ljava/lang/String;isEmpty()Z")
    )
    private boolean proxyStringEmpty(final String obj) {
        if (this.isSearchEnabled()) {
            // Prevents the widget from rendering text while search is enabled
            return true;
        }
        return obj.isEmpty();
    }

    @Redirect(
            method = "extractWidgetRenderState(Lnet/minecraft/client/gui/GuiGraphicsExtractor;IIF)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/components/EditBox;isFocused()Z", ordinal = 1)
    )
    private boolean proxyIsFocused(final EditBox obj) {
        // Prevents the cursor from rendering while search is enabled
        return !this.isSearchEnabled() && obj.isFocused();
    }

    @Override
    public void setSearchSuggestion(final String suggestion) {
        this.searchSuggestion = suggestion;
        this.searchSuggestionLower = suggestion == null ? null : suggestion.toLowerCase();
    }

    @Override
    public void enableSearch() {
        this.searchEnabled = true;
        this.textLower = null;
        this.setSuggestion(null);
        this.moveCursorToEnd(false);
    }

    @Override
    public void disableSearch() {
        this.searchEnabled = false;
        this.setSearchSuggestion(null);
        this.moveCursorToStart(false);
    }

    @Override
    public boolean isSearchEnabled() {
        return this.searchEnabled;
    }

    @Override
    public void setConfig(final ModConfig config) {
        this.config = config;
    }

}
