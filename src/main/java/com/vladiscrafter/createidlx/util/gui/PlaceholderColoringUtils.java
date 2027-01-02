package com.vladiscrafter.createidlx.util.gui;

import com.vladiscrafter.createidlx.config.CIDLXClient;
import com.vladiscrafter.createidlx.config.CIDLXConfigs;
import com.vladiscrafter.createidlx.util.attachedLabel.AttachedLabelPart;
import com.vladiscrafter.createidlx.util.attachedLabel.AttachedLabelPart.PlaceholderType;
import com.vladiscrafter.createidlx.util.attachedLabel.AttachedLabelProcessingUtils;

public class PlaceholderColoringUtils {
    public static int getHighlightColor(AttachedLabelPart.Placeholder placeholder) {
        return getHighlightColor(placeholder.type(), placeholder.isEscaped());
    }
    
    public static int getHighlightColor(AttachedLabelPart.PlaceholderType placeholderType, boolean escaped) {
        CIDLXClient cfg = CIDLXConfigs.client;

        int alpha = cfg.placeholdersColorsAlpha.get() << 24;
        int invisible = 0x00FFFFFF;
        if (!cfg.colorPlaceholders.get()) return invisible;

        if (placeholderType == PlaceholderType.INVALID)
            return cfg.colorInvalidPlaceholders.get() ? cfg.invalidPlaceholderColor.get() | alpha : invisible;
        if (!AttachedLabelProcessingUtils.isEnabled(placeholderType))
            return cfg.colorDisabledPlaceholders.get() ? cfg.disabledPlaceholderColor.get() | alpha : invisible;
        if (escaped)
            return cfg.colorEscapedPlaceholders.get() ? cfg.escapedPlaceholderColor.get() | alpha : invisible;

        return switch (placeholderType) {
            case DOLLAR -> cfg.colorDollarPlaceholders.get()
                    ? cfg.dollarPlaceholderColor.get() | alpha : invisible;
            case BRACKETS -> cfg.colorBracketsPlaceholders.get()
                    ? cfg.bracketsPlaceholderColor.get() | alpha : invisible;
            case TRIM -> cfg.colorOriginalTrimmingPlaceholders.get()
                    ? cfg.originalTrimmingPlaceholderColor.get() | alpha : invisible;
            case TRIM_SHORT -> cfg.colorShortenedTrimmingPlaceholders.get()
                    ? cfg.shortenedTrimmingPlaceholderColor.get() | alpha : invisible;
            case TRIM_ALT -> cfg.colorAlternativeTrimmingPlaceholders.get()
                    ? cfg.alternativeTrimmingPlaceholderColor.get() | alpha : invisible;
            case INVALID -> cfg.colorInvalidPlaceholders.get()
                    ? cfg.invalidPlaceholderColor.get() | alpha : invisible;
        };
    }
}
