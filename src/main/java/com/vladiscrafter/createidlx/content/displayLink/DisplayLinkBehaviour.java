package com.vladiscrafter.createidlx.content.displayLink;

import com.simibubi.create.content.redstone.displayLink.DisplayLinkBlockEntity;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BehaviourType;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.vladiscrafter.createidlx.mixin.create.displayLink.DisplayLinkBlockEntityMixin;
import com.vladiscrafter.createidlx.util.bridge.DisplayLinkVisualizationConfigHolder;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.resources.ResourceLocation;

public class DisplayLinkBehaviour extends BlockEntityBehaviour {

    public static final BehaviourType<DisplayLinkBehaviour> TYPE = new BehaviourType<>();

    CompoundTag currentProperties;
    String sourceId;
    Component sourceName;
    String attachedLabel;
    CompoundTag sourceConfig;
    ResourceLocation targetDim;
    BlockPos targetPos;
    String targetBlockName;
    int targetLine;
    CompoundTag visualization;

    public DisplayLinkBehaviour(SmartBlockEntity be) {
        super(be);
    }

    public boolean copyToClipboard(CompoundTag tag, boolean includeLabel, boolean includeConfig,
                                   boolean includeTarget, boolean includeVisualization) {
        if (!includeLabel && !includeConfig && !includeTarget && !includeVisualization) return false;

        DisplayLinkBlockEntity copiableLink = (DisplayLinkBlockEntity) this.blockEntity;

        currentProperties = copiableLink.getSourceConfig().copy();
        CompoundTag savedProperties = new CompoundTag();

        sourceId = currentProperties.contains("Id") ? currentProperties.getString("Id") : "";
        if (!sourceId.isEmpty()) savedProperties.putString("SourceId", sourceId);

        sourceName = copiableLink.activeSource != null ? copiableLink.activeSource.getName() : null;
        if (sourceName != null && sourceName.getContents() instanceof TranslatableContents tc) savedProperties.putString("SourceKey", tc.getKey());

        attachedLabel = currentProperties.contains("Label") ? currentProperties.getString("Label") : "";
        if (includeLabel) savedProperties.putString("AttachedLabel", attachedLabel);

        sourceConfig = new CompoundTag();
        for (String setting : currentProperties.getAllKeys()) {
            if (!setting.equals("Id") && !setting.equals("Label")) sourceConfig.put(setting, currentProperties.get(setting).copy());
        }
        if (includeConfig && !sourceConfig.isEmpty()) savedProperties.put("SourceConfig", sourceConfig.copy());

        targetDim = copiableLink.getLevel().dimension().location();
        targetPos = copiableLink.getTargetPosition();
        targetBlockName = copiableLink.getLevel().getBlockState(targetPos).getBlock().getDescriptionId();
        targetLine = copiableLink.targetLine;
        if (includeTarget && targetDim != null && targetPos != null) {
            savedProperties.putString("TargetDim", targetDim.toString());
            savedProperties.put("TargetPos", NbtUtils.writeBlockPos(targetPos));
            savedProperties.putString("TargetBlockName", targetBlockName);
            savedProperties.putInt("TargetLine", targetLine);
        }

        visualization = ((DisplayLinkVisualizationConfigHolder) copiableLink).createidlx$getVisualizationConfig();
        if (includeVisualization && !visualization.isEmpty()) {
            savedProperties.put("Visualization", visualization.copy());
        }

        if (savedProperties.isEmpty()) return false;

        tag.put("DisplaySource", savedProperties);
        return true;
    }

    public boolean applyFromClipboard(CompoundTag savedProperties, boolean includeLabel, boolean includeConfig,
                                      boolean includeTarget, boolean includeVisualization) {
        if (!includeLabel && !includeConfig && !includeTarget && !includeVisualization) return false;
        if (savedProperties == null || savedProperties.isEmpty()) return false;

        DisplayLinkBlockEntity inheritingLink = (DisplayLinkBlockEntity) this.blockEntity;

        String clipboardSourceId = savedProperties.getString("SourceId");
        CompoundTag currentSource = inheritingLink.getSourceConfig().copy();
        String currentSourceId = currentSource.contains("Id") ? currentSource.getString("Id") : "";
        boolean sameSource = clipboardSourceId.equals(currentSourceId);

        if (includeLabel && savedProperties.contains("AttachedLabel")) {
            currentSource.putString("Label", savedProperties.getString("AttachedLabel"));
        }

        if (includeConfig && sameSource && savedProperties.contains("SourceConfig")) {
            CompoundTag clipboardConfig = savedProperties.getCompound("SourceConfig");
            for (String key : clipboardConfig.getAllKeys()) {
                if (!key.equals("Id") && !key.equals("Label")) currentSource.put(key, clipboardConfig.get(key).copy());
            }
        }

        if (includeTarget && savedProperties.contains("TargetDim")) {
            targetPos = NbtUtils.readBlockPos(savedProperties, "TargetPos").orElse(BlockPos.ZERO);
            targetBlockName = savedProperties.getString("TargetBlockName");
            targetLine = savedProperties.getInt("TargetLine");

            inheritingLink.target(targetPos);
            inheritingLink.targetLine = targetLine;
        }

        if (includeVisualization && savedProperties.contains("Visualization")) {
            visualization = savedProperties.getCompound("Visualization");
            ((DisplayLinkVisualizationConfigHolder) inheritingLink).createidlx$setVisualizationConfig(visualization);
        }

        inheritingLink.setSourceConfig(currentSource.copy());
        currentProperties = currentSource.copy();
        sourceId = currentProperties.contains("Id") ? currentProperties.getString("Id") : "";
        attachedLabel = currentProperties.contains("Label") ? currentProperties.getString("Label") : "";

        sourceConfig = new CompoundTag();
        for (String setting : currentProperties.getAllKeys()) {
            if (!setting.equals("Id") && !setting.equals("Label"))
                sourceConfig.put(setting, currentProperties.get(setting).copy());
        }

        inheritingLink.setChanged();
        inheritingLink.notifyUpdate();
        inheritingLink.updateGatheredData();
        return true;
    }

    @Override
    public BehaviourType<?> getType() {
        return TYPE;
    }
}
