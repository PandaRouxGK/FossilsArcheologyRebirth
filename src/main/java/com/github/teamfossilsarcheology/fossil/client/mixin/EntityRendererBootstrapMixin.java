package com.github.teamfossilsarcheology.fossil.client.mixin;

import com.github.teamfossilsarcheology.fossil.client.FossilClient;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.core.WritableRegistry;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** 26.4 builds entity renderers from a client registry, so the mod adds its renderers to that registry. */
@Mixin(EntityRenderers.class)
abstract class EntityRendererBootstrapMixin {
    @Inject(method = "bootstrap", at = @At("TAIL"))
    private static void fossil$registerRenderers(WritableRegistry<EntityRendererProvider<?>> registry, CallbackInfo ci) {
        FossilClient.bootstrapEntityRenderers(registry);
    }
}
