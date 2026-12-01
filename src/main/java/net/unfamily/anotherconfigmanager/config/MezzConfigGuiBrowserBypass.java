package net.unfamily.anotherconfigmanager.config;

import net.minecraft.client.gui.screens.Screen;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.unfamily.anotherconfigmanager.AcmConfig;

/**
 * When {@link AcmConfig#REPLACE_MODS_BUTTON} is enabled, prevent MezzConfig GUI's global
 * {@code ConfigScreenListScreen} ("Browse Configs" / All Mods list) from opening and keep the
 * Mods button on ACM's browser.
 *
 * <p>MezzConfig GUI claims per-mod screens by registering {@code IConfigScreenFactory} on
 * {@code FMLClientSetupEvent} (same path NeoForge Mod List Config uses). Its global list is a
 * separate screen opened via that factory registry's list factory — not a ModList mixin. We
 * counter the list the same way Mezz hooks UI: NeoForge {@link ScreenEvent.Opening} at
 * {@link EventPriority#HIGHEST}, so the list never becomes the active screen.
 *
 * <p>Single-mod Mezz config screens are left alone.
 */
public final class MezzConfigGuiBrowserBypass {
    private static final String MEZZ_CONFIG_LIST_SCREEN =
            "net.mezzdev.config.gui.screenlist.ConfigScreenListScreen";
    /** NeoForge 1.21.x / 26.1.x package. */
    private static final String MOD_LIST_SCREEN_LEGACY =
            "net.neoforged.neoforge.client.gui.ModListScreen";
    /** NeoForge 26.2+ package. */
    private static final String MOD_LIST_SCREEN_26_2 =
            "net.neoforged.neoforge.client.gui.modlist.ModListScreen";

    private static boolean registered;

    private MezzConfigGuiBrowserBypass() {}

    public static void register() {
        if (registered) {
            return;
        }
        registered = true;
        NeoForge.EVENT_BUS.addListener(EventPriority.HIGHEST, MezzConfigGuiBrowserBypass::onScreenOpening);
    }

    private static void onScreenOpening(ScreenEvent.Opening event) {
        if (!AcmConfig.REPLACE_MODS_BUTTON.get()) {
            return;
        }
        Screen next = event.getNewScreen();
        if (next == null) {
            return;
        }
        String nextName = next.getClass().getName();
        Screen current = event.getCurrentScreen();
        boolean fromAcm = current instanceof ConfigModBrowserScreen
                || current instanceof ConfigOpenerScreen;
        if (fromAcm && isModListScreen(nextName)) {
            // Intentional NeoForge list from ACM UI.
            return;
        }
        if (isModListScreen(nextName) || MEZZ_CONFIG_LIST_SCREEN.equals(nextName)) {
            event.setNewScreen(new ConfigModBrowserScreen(current));
        }
    }

    private static boolean isModListScreen(String className) {
        return MOD_LIST_SCREEN_LEGACY.equals(className) || MOD_LIST_SCREEN_26_2.equals(className);
    }
}
