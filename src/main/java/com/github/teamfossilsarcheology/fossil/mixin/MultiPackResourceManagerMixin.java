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

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Hides and filters optional fantasy data files (dimensions, structures, recipes, loot, tags) when disabled. */
@Mixin(MultiPackResourceManager.class)
abstract class MultiPackResourceManagerMixin {
    @Unique private PackType fossil$packType;

    @Inject(method = "<init>", at = @At("RETURN"))
    private void fossil$capturePackType(PackType type, List<PackResources> packs, CallbackInfo ci) {
        fossil$packType = type;
    }

    @Unique private boolean fossil$active() {
        return fossil$packType == PackType.SERVER_DATA && !FantasyContent.enabled();
    }

    @Unique private Resource fossil$filter(Identifier id, Resource original) {
        if (!fossil$active() || !FantasyContent.isFilteredData(id)) return original;
        try {
            String filtered = FantasyContent.filterJson(id, original.readAllAsString());
            if (filtered == null) return original;
            byte[] bytes = filtered.getBytes(StandardCharsets.UTF_8);
            return new Resource(original.source(), () -> new ByteArrayInputStream(bytes));
        } catch (IOException exception) {
            return original;
        }
    }

    @Inject(method = "getResource", at = @At("RETURN"), cancellable = true)
    private void fossil$filterResource(Identifier id, CallbackInfoReturnable<Optional<Resource>> cir) {
        if (!fossil$active()) return;
        if (FantasyContent.isHiddenData(id)) {
            cir.setReturnValue(Optional.empty());
            return;
        }
        Optional<Resource> resource = cir.getReturnValue();
        if (resource.isPresent()) {
            Resource filtered = fossil$filter(id, resource.get());
            if (filtered != resource.get()) cir.setReturnValue(Optional.of(filtered));
        }
    }

    @Inject(method = "getResourceStack", at = @At("RETURN"), cancellable = true)
    private void fossil$filterResourceStack(Identifier id, CallbackInfoReturnable<List<Resource>> cir) {
        if (!fossil$active()) return;
        if (FantasyContent.isHiddenData(id)) {
            cir.setReturnValue(List.of());
            return;
        }
        if (!FantasyContent.isFilteredData(id)) return;
        List<Resource> filtered = new ArrayList<>();
        for (Resource resource : cir.getReturnValue()) filtered.add(fossil$filter(id, resource));
        cir.setReturnValue(filtered);
    }

    @Inject(method = "listResources", at = @At("RETURN"), cancellable = true)
    private void fossil$filterResources(String path, ResourceManager.Selector selector,
            CallbackInfoReturnable<Map<Identifier, Resource>> cir) {
        if (!fossil$active()) return;
        Map<Identifier, Resource> filtered = new LinkedHashMap<>();
        for (var entry : cir.getReturnValue().entrySet()) {
            if (FantasyContent.isHiddenData(entry.getKey())) continue;
            filtered.put(entry.getKey(), fossil$filter(entry.getKey(), entry.getValue()));
        }
        cir.setReturnValue(filtered);
    }

    @Inject(method = "listResourceStacks", at = @At("RETURN"), cancellable = true)
    private void fossil$filterResourceStacks(String path, ResourceManager.Selector selector,
            CallbackInfoReturnable<Map<Identifier, List<Resource>>> cir) {
        if (!fossil$active()) return;
        Map<Identifier, List<Resource>> filtered = new LinkedHashMap<>();
        for (var entry : cir.getReturnValue().entrySet()) {
            if (FantasyContent.isHiddenData(entry.getKey())) continue;
            if (!FantasyContent.isFilteredData(entry.getKey())) {
                filtered.put(entry.getKey(), entry.getValue());
                continue;
            }
            List<Resource> resources = new ArrayList<>();
            for (Resource resource : entry.getValue()) resources.add(fossil$filter(entry.getKey(), resource));
            filtered.put(entry.getKey(), resources);
        }
        cir.setReturnValue(filtered);
    }
}
