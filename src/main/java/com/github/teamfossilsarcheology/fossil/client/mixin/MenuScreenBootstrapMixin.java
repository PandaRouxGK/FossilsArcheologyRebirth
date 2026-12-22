package com.github.teamfossilsarcheology.fossil.client.mixin;

import com.github.teamfossilsarcheology.fossil.client.FossilClient;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.core.WritableRegistry;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** 26.4 builds menu screens from a client registry, so the mod adds its screens to that registry. */
@Mixin(MenuScreens.class)
abstract class MenuScreenBootstrapMixin {
    @Inject(method = "bootstrap", at = @At("TAIL"))
    private static void fossil$registerScreens(WritableRegistry<MenuScreens.ScreenConstructor<?, ?>> registry, CallbackInfo ci) {
        FossilClient.bootstrapMenuScreens(registry);
    }
}
