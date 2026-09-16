package dev.cerus.searchr.config;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;

/**
 * Key bind utility
 */
public final class KeyBinds {

    public static final SearchrKeyBind ACTIVATE = new SearchrKeyBind("activate", InputConstants.KEY_R)
            .requiresCtrl(true);

    private KeyBinds() {
    }

    public static void update(final ModConfig config) {
        ACTIVATE.requiresCtrl(config.keys.activationRequiresCtrl);
    }

    public static void register() {
        KeyMappingHelper.registerKeyMapping(ACTIVATE);
    }

}
