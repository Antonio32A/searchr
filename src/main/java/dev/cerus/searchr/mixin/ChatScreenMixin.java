package dev.cerus.searchr.mixin;

import com.mojang.blaze3d.platform.InputConstants;
import dev.cerus.searchr.Searchr;
import dev.cerus.searchr.config.KeyBinds;
import dev.cerus.searchr.config.ModConfig;
import dev.cerus.searchr.interfaces.Configurable;
import dev.cerus.searchr.interfaces.Searchable;
import dev.cerus.searchr.search.HistorySearch;
import dev.cerus.searchr.search.SimpleHistorySearch;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.CommandSuggestions;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Implements search functionality
 */
@Mixin(ChatScreen.class)
public class ChatScreenMixin extends Screen implements Searchable {

    @Shadow protected EditBox input;
    @Shadow private CommandSuggestions commandSuggestions;

    private ModConfig config;
    private HistorySearch historySearch;
    private boolean searchEnabled;
    private String latestSuggestion;
    private int offset;

    protected ChatScreenMixin(final Component title) {
        super(title);
    }

    @Inject(method = "init()V", at = @At("TAIL"))
    private void injectInit(final CallbackInfo ci) {
        this.config = Searchr.getConfig();
        this.historySearch = new SimpleHistorySearch(Minecraft.getInstance()); // TODO: Make configurable
        ((Configurable) this.input).setConfig(this.config);
    }

    @Inject(method = "keyPressed(Lnet/minecraft/client/input/KeyEvent;)Z", at = @At("HEAD"), cancellable = true)
    public void injectOnKeyPress(final KeyEvent keyEvent, final CallbackInfoReturnable<Boolean> ci) {
        int keyCode = keyEvent.key();
        if (KeyBinds.ACTIVATE.wasPressed(keyEvent)) {
            if (!this.isSearchEnabled()) {
                this.enableSearch();
            } else {
                // Activation key has been pressed while already enabled, cycle to the next result
                this.offset += 1;
                this.updateSuggestion(this.input.getValue());
            }
            ci.setReturnValue(true);
        } else if (this.shouldExit(keyEvent) && this.isSearchEnabled()) {
            // Exit search without keeping any text
            this.disableSearch();
            this.input.setValue("");
            ci.setReturnValue(true);
        } else if ((keyCode == InputConstants.KEY_TAB || keyCode == InputConstants.KEY_RETURN) && this.isSearchEnabled()) {
            // Exist search and keep suggestion or entered search
            this.disableSearch();
            if (this.latestSuggestion != null) {
                this.input.setValue(this.latestSuggestion);
            }
            this.input.moveCursorToEnd(false);
            ci.setReturnValue(true);
        }
    }

    private boolean shouldExit(final KeyEvent keyEvent) {
        final int keyCode = keyEvent.key();
        final boolean ctrlC = this.config.keys.allowCtrlC && keyCode == InputConstants.KEY_C && keyEvent.hasControlDown();
        final boolean normalExit = keyCode == InputConstants.KEY_ESCAPE;
        return normalExit || ctrlC;
    }

    @Inject(method = "removed()V", at = @At("HEAD"))
    public void injectOnRemove(final CallbackInfo ci) {
        this.disableSearch();
    }

    @Inject(method = "onEdited(Ljava/lang/String;)V", at = @At("HEAD"))
    private void injectOnEdited(final String chatText, final CallbackInfo ci) {
        this.offset = 0;
        this.updateSuggestion(chatText);
    }

    private void updateSuggestion(final String txt) {
        if (this.isSearchEnabled() && this.historySearch != null) {
            this.latestSuggestion = this.historySearch.searchHistory(txt, this.offset);
            this.setSearchSuggestion(this.latestSuggestion);
        }
    }

    @Override
    public void setSearchSuggestion(final String suggestion) {
        ((Searchable) this.input).setSearchSuggestion(suggestion);
    }

    @Override
    public void enableSearch() {
        this.searchEnabled = true;
        this.input.setValue("");
        this.offset = 0;
        ((Searchable) this.input).enableSearch();
        ((Searchable) this.commandSuggestions).enableSearch();
        this.latestSuggestion = null;
    }

    @Override
    public void disableSearch() {
        this.searchEnabled = false;
        ((Searchable) this.input).disableSearch();
        ((Searchable) this.commandSuggestions).disableSearch();
    }

    @Override
    public boolean isSearchEnabled() {
        return this.searchEnabled;
    }

}
