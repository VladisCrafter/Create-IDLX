package com.vladiscrafter.createidlx.mixin.create.displayLink;

import com.simibubi.create.api.behaviour.display.DisplayTarget;
import com.simibubi.create.content.redstone.displayLink.DisplayLinkBlockEntity;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.vladiscrafter.createidlx.config.CIDLXConfigs;
import com.vladiscrafter.createidlx.content.displayLink.DisplayLinkBehaviour;
import com.vladiscrafter.createidlx.util.bridge.DisplayLinkVisualizationConfigHolder;
import com.vladiscrafter.createidlx.util.visualization.VisualizationSettingsSupportChecker;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(DisplayLinkBlockEntity.class)
public abstract class DisplayLinkBlockEntityMixin implements DisplayLinkVisualizationConfigHolder {

    @Shadow
    public abstract BlockPos getSourcePosition();

    @Inject(method = "addBehaviours", at = @At("TAIL"))
    private void createidlx$addClipboardBehaviour(List<BlockEntityBehaviour> behaviours, CallbackInfo ci) {
        SmartBlockEntity self = (SmartBlockEntity) (Object) this;

        if (self.getBehaviour(DisplayLinkBehaviour.TYPE) == null) {
            behaviours.add(new DisplayLinkBehaviour(self));
        }
    }

    @Unique private CompoundTag createidlx$visualizationConfig = new CompoundTag();

    @Override
    public CompoundTag createidlx$getVisualizationConfig() {
        return createidlx$visualizationConfig;
    }

    @Override
    public void createidlx$setVisualizationConfig(CompoundTag tag) {
        createidlx$visualizationConfig = (tag == null) ? new CompoundTag() : tag.copy();
    }

    @Inject(method = "tickSource", at = @At("HEAD"), cancellable = true)
    private void createidlx$accountForUpdateSuppression(CallbackInfo ci) {
        if (CIDLXConfigs.server.suppressPassiveDisplayLinkUpdates.get()) ci.cancel();
    }

    @SuppressWarnings("ConstantValue")
    @Inject(method = "read", at = @At("RETURN"))
    private void createidlx$readVisualizationConfig(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket, CallbackInfo ci) {
        DisplayTarget target = ((DisplayLinkBlockEntity) (Object) this).activeTarget;
        if (tag.contains("Visualization", Tag.TAG_COMPOUND) && (target == null || VisualizationSettingsSupportChecker.supportsVisualization(target)))
            createidlx$visualizationConfig = tag.getCompound("Visualization").copy();
        else
            createidlx$visualizationConfig = new CompoundTag();
    }

    @SuppressWarnings("ConstantValue")
    @Inject(method = "writeGatheredData", at = @At("TAIL"))
    private void createidlx$writeVisualizationConfig(CompoundTag tag, CallbackInfo ci) {
        DisplayTarget target = ((DisplayLinkBlockEntity) (Object) this).activeTarget;
        if (!createidlx$visualizationConfig.isEmpty() && (target == null || VisualizationSettingsSupportChecker.supportsVisualization(target)))
            tag.put("Visualization", createidlx$visualizationConfig.copy());
        else
            tag.remove("Visualization");
    }
}