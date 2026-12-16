package com.vladiscrafter.createidlx.mixin.create.nixie;

import com.llamalad7.mixinextras.sugar.Local;
import com.simibubi.create.content.redstone.nixieTube.NixieTubeBlockEntity;
import com.simibubi.create.foundation.utility.DynamicComponent;
import com.vladiscrafter.createidlx.util.bridge.NixieTubeBlockEntityInternalCustomTextHolder;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Optional;

@Mixin(NixieTubeBlockEntity.class)
public class NixieTubeBlockEntityMixin implements NixieTubeBlockEntityInternalCustomTextHolder {
    @SuppressWarnings("OptionalUsedAsFieldOrParameterType")
    @Unique private Optional<String> createidlx$internalCustomText = Optional.empty(); // TODO: move to Optional<DynamicComponent>

    @Inject(method = "write", at = @At("TAIL"))
    private void createidlx$writeInternalCustomText(CompoundTag nbt, HolderLookup.Provider registries, boolean clientPacket, CallbackInfo ci) {
        createidlx$internalCustomText.ifPresent(s -> nbt.putString("InternalCustomText", s));
    }

    @Inject(method = "read", at = @At("TAIL"))
    private void createidlx$readInternalCustomText(CompoundTag nbt, HolderLookup.Provider registries, boolean clientPacket, CallbackInfo ci) {
        if (nbt.contains("InternalCustomText")) {
            createidlx$internalCustomText = Optional.of(nbt.getString("InternalCustomText"));
        }
    }

    @Inject(method = {"displayEmptyText", "clearCustomText"}, at = @At("TAIL"))
    private void createidlx$clearInternalCustomText(CallbackInfo ci) {
        createidlx$internalCustomText = Optional.empty();
    }

    @Override
    public String createidlx$getInternalCustomText() {
        return createidlx$internalCustomText.orElse("");
    }

    @Override
    public void createidlx$setInternalCustomText(String text) {
        createidlx$internalCustomText = !text.isEmpty() ? Optional.of(text) : Optional.empty();
    }
}
