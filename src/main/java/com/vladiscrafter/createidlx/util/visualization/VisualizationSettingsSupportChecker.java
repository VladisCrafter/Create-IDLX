package com.vladiscrafter.createidlx.util.visualization;

import com.simibubi.create.api.behaviour.display.DisplayTarget;
import com.simibubi.create.content.redstone.displayLink.target.DisplayBoardTarget;
import com.simibubi.create.content.redstone.displayLink.target.NixieTubeDisplayTarget;
import com.simibubi.create.content.redstone.displayLink.target.SignDisplayTarget;
import net.minecraft.world.level.block.entity.BlockEntity;

import java.util.Set;

public class VisualizationSettingsSupportChecker {
    public enum VisualizationSetting { CENTER, /*CUTOUT,*/ ELLIPSIS/*, SIDES*/ }

    public static Set<Class<? extends DisplayTarget>> centeringSupporters = Set.of(DisplayBoardTarget.class, NixieTubeDisplayTarget.class);
    /*public static Set<Class<? extends DisplayTarget>> cutoutSupporters = Set.of(DisplayBoardTarget.class);*/
    public static Set<Class<? extends DisplayTarget>> ellipsisSupporters = Set.of(DisplayBoardTarget.class, NixieTubeDisplayTarget.class);
    /*public static Set<Class<? extends DisplayTarget>> sideSelectionSupporters = Set.of(SignDisplayTarget.class);*/

    public static boolean supportsVisualization(BlockEntity be) {
        if (be.getLevel() == null) return false;
        return supportsVisualization(DisplayTarget.get(be.getLevel(), be.getBlockPos()));
    }

    public static boolean supportsVisualization(DisplayTarget target) {
        return supportsVisualization(VisualizationSetting.CENTER, target)
                || supportsVisualization(VisualizationSetting.ELLIPSIS, target)
                /*|| supportsVisualization(VisualizationSetting.SIDES, target)*/;
    }

    public static boolean supportsVisualization(VisualizationSetting setting, BlockEntity be) {
        if (be.getLevel() == null) return false;
        return supportsVisualization(setting, DisplayTarget.get(be.getLevel(), be.getBlockPos()));
    }

    public static boolean supportsVisualization(VisualizationSetting setting, DisplayTarget target) {
        Set<Class<? extends DisplayTarget>> set = switch (setting) {
            case CENTER -> centeringSupporters;
            case ELLIPSIS -> ellipsisSupporters;
            /*case SIDES -> sideSelectionSupporters;*/
        };

        return set.stream().anyMatch(c -> c.isInstance(target));
    }
}
