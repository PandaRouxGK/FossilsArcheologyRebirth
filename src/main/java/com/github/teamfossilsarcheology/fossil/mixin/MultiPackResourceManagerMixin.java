package com.github.teamfossilsarcheology.fossil.mixin;

import com.github.teamfossilsarcheology.fossil.FantasyContent;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.resources.MultiPackResourceManager;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Predicate;

/** Hides optional fantasy data files (dimensions, structures, recipes, loot) when disabled. */
@Mixin(MultiPackResourceManager.class)
abstract class MultiPackResourceManagerMixin {
    @Unique private PackType fossil$packType;

    @Inject(method = "<init>", at = @At("RETURN"))
    private void fossil$capturePackType(PackType type, List<PackResources> packs, CallbackInfo ci) {
        fossil$packType = type;
    }

    @Unique private boolean fossil$hidden(Identifier id) {
        return fossil$packType == PackType.SERVER_DATA && !FantasyContent.enabled() && FantasyContent.isHiddenData(id);
    }

    @Inject(method = "getResource", at = @At("HEAD"), cancellable = true)
    private void fossil$hideResource(Identifier id, CallbackInfoReturnable<Optional<Resource>> cir) {
        if (fossil$hidden(id)) cir.setReturnValue(Optional.empty());
    }

    @Inject(method = "getResourceStack", at = @At("HEAD"), cancellable = true)
    private void fossil$hideResourceStack(Identifier id, CallbackInfoReturnable<List<Resource>> cir) {
        if (fossil$hidden(id)) cir.setReturnValue(List.of());
    }

    @Inject(method = "listResources", at = @At("RETURN"), cancellable = true)
    private void fossil$filterResources(String path, ResourceManager.Selector selector,
            CallbackInfoReturnable<Map<Identifier, Resource>> cir) {
        if (fossil$packType != PackType.SERVER_DATA || FantasyContent.enabled()) return;
        Map<Identifier, Resource> filtered = new LinkedHashMap<>();
        for (var entry : cir.getReturnValue().entrySet()) {
            if (!FantasyContent.isHiddenData(entry.getKey())) filtered.put(entry.getKey(), entry.getValue());
        }
        cir.setReturnValue(filtered);
    }

    @Inject(method = "listResourceStacks", at = @At("RETURN"), cancellable = true)
    private void fossil$filterResourceStacks(String path, Predicate<Identifier> filter,
            CallbackInfoReturnable<Map<Identifier, List<Resource>>> cir) {
        if (fossil$packType != PackType.SERVER_DATA || FantasyContent.enabled()) return;
        Map<Identifier, List<Resource>> filtered = new LinkedHashMap<>();
        for (var entry : cir.getReturnValue().entrySet()) {
            if (!FantasyContent.isHiddenData(entry.getKey())) filtered.put(entry.getKey(), entry.getValue());
        }
        cir.setReturnValue(filtered);
    }
}
