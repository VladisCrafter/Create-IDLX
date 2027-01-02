package com.vladiscrafter.createidlx.mixin.create.displayLink.source;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.simibubi.create.api.behaviour.display.DisplayTarget;
import com.simibubi.create.content.redstone.displayLink.DisplayLinkContext;
import com.simibubi.create.content.redstone.displayLink.source.NixieTubeDisplaySource;
import com.simibubi.create.content.redstone.displayLink.target.NixieTubeDisplayTarget;
import com.simibubi.create.content.redstone.nixieTube.NixieTubeBlock;
import com.simibubi.create.content.redstone.nixieTube.NixieTubeBlockEntity;
import com.vladiscrafter.createidlx.config.CIDLXConfigs;
import com.vladiscrafter.createidlx.util.bridge.NixieTubeBlockEntityInternalCustomTextHolder;
import com.vladiscrafter.createidlx.util.bridge.NixieTubeDisplaySourceColorHolder;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.AABB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(NixieTubeDisplaySource.class)
public class NixieTubeDisplaySourceMixin implements NixieTubeDisplaySourceColorHolder {
    @Override
    @Unique
    public DyeColor createidlx$provideColor(DisplayLinkContext context) {
        if (!(CIDLXConfigs.server.addColorCopyingToNixieTubeDisplaySource.get())) return null;

        if (!(context.getSourceBlockEntity() instanceof NixieTubeBlockEntity ntbe)) return null;

        boolean copyColor = context.sourceConfig().getInt("CopyColor") == 1;
        if (!copyColor) return null;

        NixieTubeBlock nixie = (NixieTubeBlock) ntbe.getBlockState().getBlock();

        return nixie.getColor();
    }

    @ModifyReturnValue(method = "provideLine", at = @At(value = "RETURN", ordinal = 1))
    protected MutableComponent createidlx$conditionallyProvideInternalCustomTextAsLine(MutableComponent original, @Local(argsOnly = true) DisplayLinkContext context) {
        boolean reflectFormatting = context.sourceConfig().contains("ReflectFormatting")
                && context.sourceConfig().getBoolean("ReflectFormatting");
        if (reflectFormatting) return original;

        String internalCustomText = ((NixieTubeBlockEntityInternalCustomTextHolder) context.getSourceBlockEntity())
                .createidlx$getInternalCustomText();
        return !internalCustomText.isEmpty() ? Component.literal(internalCustomText) : original;
    }


    @SuppressWarnings("DataFlowIssue")
    @ModifyReturnValue(method = "allowsLabeling", at = @At("RETURN"))
    protected boolean createidlx$conditionallyAllowLabeling(boolean original, @Local(argsOnly = true) DisplayLinkContext context) {
        boolean allowLabeling = false;

        BlockEntity source = context.getSourceBlockEntity(), target = context.getTargetBlockEntity();
        LevelAccessor level = source != null ? source.getLevel() : null;
        DisplayTarget activeTarget = context.blockEntity().activeTarget;

        if (level != null && target != null) {
            BlockPos sourcePos = source.getBlockPos(), targetPos = target.getBlockPos();
            activeTarget = DisplayTarget.get(level, context.blockEntity().getTargetPosition());
            if (activeTarget != null) {
                AABB fullTarget = activeTarget.getMultiblockBounds(level, targetPos);
                allowLabeling = !(fullTarget.intersects(new AABB(sourcePos)));
            }
        }

        return (CIDLXConfigs.server.enhanceNixieTubeDisplaySource.get() && allowLabeling) || !(activeTarget instanceof NixieTubeDisplayTarget);
    }
}
