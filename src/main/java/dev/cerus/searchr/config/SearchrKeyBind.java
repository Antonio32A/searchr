package dev.cerus.searchr.config;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

/**
 * Custom key bind class
 */
public class SearchrKeyBind extends KeyMapping {

    private static final Category CATEGORY = Category.register(Identifier.fromNamespaceAndPath("searchr", "searchr"));

    private boolean requiresCtrl;

    public SearchrKeyBind(final String translationKey, final int code) {
        super("key.searchr." + translationKey, code, CATEGORY);
    }

    public SearchrKeyBind requiresCtrl(final boolean b) {
        this.requiresCtrl = b;
        return this;
    }

    @Override
    public boolean isDown() {
        if (!this.requiresCtrl) {
            return super.isDown();
        }
        return super.isDown() && hasControlDown();
    }

    /**
     * Check if this key bind was pressed.
     * Must be called from keyPressed() method of screens / widgets.
     *
     * @param keyEvent The key event
     *
     * @return if the pressed keycode matches this key
     */
    public boolean wasPressed(final KeyEvent keyEvent) {
        return this.matches(keyEvent) && (!this.requiresCtrl || keyEvent.hasControlDown());
    }

    @Override
    public boolean consumeClick() {
        if (!this.requiresCtrl) {
            return super.consumeClick();
        }
        return super.consumeClick() && hasControlDown();
    }

    private static boolean hasControlDown() {
        return InputConstants.isKeyDown(
                Minecraft.getInstance().getWindow(),
                GLFW.GLFW_KEY_LEFT_CONTROL
        ) || InputConstants.isKeyDown(
                Minecraft.getInstance().getWindow(),
                GLFW.GLFW_KEY_RIGHT_CONTROL
        );
    }
}
