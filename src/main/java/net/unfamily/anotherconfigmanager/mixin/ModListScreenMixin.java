package net.unfamily.anotherconfigmanager.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.unfamily.anotherconfigmanager.AcmConfig;
import net.unfamily.anotherconfigmanager.config.ConfigModBrowserScreen;
import net.unfamily.anotherconfigmanager.config.ConfigOpenerScreen;
import net.neoforged.neoforge.client.gui.modlist.ModListScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * When {@link AcmConfig#REPLACE_MODS_BUTTON} is enabled, the title/pause Mods button
 * opens the Library mod browser instead of NeoForge {@link ModListScreen}.
 *
 * <p>Primary redirect also runs on {@code ScreenEvent.Opening} (see
 * {@link net.unfamily.anotherconfigmanager.config.MezzConfigGuiBrowserBypass}); this mixin
 * remains as a belt-and-suspenders cancel if {@code ModListScreen} still reaches {@code init}.
 */
@Mixin(value = ModListScreen.class, remap = false)
public class ModListScreenMixin {

    @Shadow
    private Screen lastScreen;

    @Inject(method = "init", at = @At("HEAD"), cancellable = true, remap = false)
    private void acm$redirectModsButtonToBrowser(CallbackInfo ci) {
        if (!AcmConfig.REPLACE_MODS_BUTTON.get()) {
            return;
        }
        // Opened from ACM screens intentionally: keep the native NeoForge list.
        if (lastScreen instanceof ConfigModBrowserScreen
                || lastScreen instanceof ConfigOpenerScreen) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft == null) {
            return;
        }
        minecraft.gui.setScreen(new ConfigModBrowserScreen(lastScreen));
        ci.cancel();
    }
}
