package com.vladiscrafter.createidlx.util.widget.rle;

import com.simibubi.create.AllKeys;
import com.simibubi.create.AllSoundEvents;
import com.simibubi.create.foundation.gui.widget.Label;
import com.simibubi.create.foundation.gui.widget.ScrollInput;
import com.vladiscrafter.createidlx.config.CIDLXConfigs;
import com.vladiscrafter.createidlx.util.attachedLabel.AttachedLabelPart.*;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import org.apache.commons.lang3.math.Fraction;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Function;

import static com.vladiscrafter.createidlx.util.attachedLabel.AttachedLabelPart.CaptureGroupValueType.*;

public class RLECaptureGroupScrollInput extends ScrollInput {

    protected CaptureGroup pcg;
    protected CaptureGroup cg;
    protected boolean r;

    protected Function<Number, Component> formatter;
    protected LinkedHashMap<CaptureGroupValueType, Number> cache;
    protected BiConsumer<CaptureGroup, CaptureGroup> onScroll;

    final Component titleL = Component.literal("Left Capture Group Value");
    final Component titleR = Component.literal("Right Capture Group Value");
    final Component scrollToModifyChars = Component.literal("Scroll to Modify the Amount");
    final Component scrollToModifyFrac = Component.literal("Scroll to Modify the Fraction");
    final Component scrollToModifyPropDen = Component.literal("Scroll to Modify the Denominator");
    final Component ctrlToModifyPropDen = Component.literal("Ctrl to Modify the Denominator");
    final Component scrollToModifyPropNum = Component.literal("Scroll to Modify the Numerator");
    final Component ctrlToModifyPropNum = Component.literal("Ctrl to Modify the Numerator");
    final Component typeTitleL = Component.literal("Left Capture Group Type");
    final Component typeTitleR = Component.literal("Right Capture Group Type");
    final LinkedList<Component> typeOptions = new LinkedList<>(List.of(
            Component.literal("Characters"),
            Component.literal("Decimal Fraction"),
            Component.literal("Percentage Fraction"),
            Component.literal("Proper Fraction")));
    final Component altToCycleType = Component.literal("Alt to Select the Value Type");

    public static final Integer NEW_INTEGER = 0;
    public static final BigDecimal NEW_DECIMAL = BigDecimal.valueOf(0.5);

    final boolean swapProperFractionManagementControls = CIDLXConfigs.client.rleConfigSwapProperFractionManagementControls.get();

    public RLECaptureGroupScrollInput(int xIn, int yIn, int widthIn, int heightIn, CaptureGroup captureGroup, boolean r, LinkedHashMap<CaptureGroupValueType, Number> cache) {
        super(xIn, yIn, widthIn, heightIn);

        this.cg = captureGroup;
        this.pcg = cg.copy();
        this.r = r;

        this.cache = cache;

        this.max = 999999;
        this.setFGColor(0xFFFFFF);
        this.setFocused(false);

        this.setActive(cg.operation() != CaptureGroupOperation.NONE);

        updateFormatter();
    }

    public RLECaptureGroupScrollInput withScrollCallback(BiConsumer<CaptureGroup, CaptureGroup> onScroll) {
        this.onScroll = onScroll;
        return this;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double pScrollX, double pScrollY) {
        if (!visible || !active || !isMouseOver(mouseX, mouseY)) return false;
        int direction = pScrollY > 0 ? 1 : -1;

        if (AllKeys.altDown()) {
            return cycleValueTypes(direction * -1);
        } else return updateState(direction);
    }

    private boolean cycleValueTypes(int direction) {
        CaptureGroupValueType priorType = cg.valueType();

        int newTypeO = cg.valueType().ordinal() + direction;
        if (newTypeO >= 0 && newTypeO < CaptureGroupValueType.values().length) {
            CaptureGroupValueType newType = CaptureGroupValueType.values()[newTypeO];

            if (newType != priorType) {
                if (!soundPlayed)
                    Minecraft.getInstance()
                            .getSoundManager()
                            .play(SimpleSoundInstance.forUI(AllSoundEvents.SCROLL_VALUE.getMainEvent(),
                                    (direction == 1 ? 0.75f : 0.65f)));
                soundPlayed = true;
                setValueType(priorType, newType);
                onChanged();
                return true;
            }
        }

        return false;
    }

    private boolean updateState(int direction) {
        boolean secondaryInput = swapProperFractionManagementControls != AllKeys.ctrlDown();

        BigDecimal stepBD = switch (cg.valueType()) {
            case FR_DECIMAL, FR_PERCENT -> BigDecimal.valueOf(AllKeys.shiftDown() ? 0.1 : 0.01);
            default -> BigDecimal.valueOf(AllKeys.shiftDown() ? 10 : 1);
        };
        BigDecimal step = stepBD.multiply(BigDecimal.valueOf(direction));

        Number priorState = cg.value();
        if (cg.valueType() == CaptureGroupValueType.CHARS) {
            cg.setValue(Math.clamp(priorState.intValue() + step.intValue(), 0, 999999));
        } else if (cg.valueType() == CaptureGroupValueType.FR_PROPER) {
            cg.setValue(Fraction.getFraction(
                    Math.clamp(((Fraction) priorState).getNumerator() + (secondaryInput ? step.intValue() : 0), 0, ((Fraction) priorState).getDenominator()),
                    Math.max(Math.max(1, ((Fraction) priorState).getNumerator()), ((Fraction) priorState).getDenominator() + (secondaryInput ? 0 : step.intValue()))));
        } else if ((cg.valueType() == CaptureGroupValueType.FR_DECIMAL || cg.valueType() == CaptureGroupValueType.FR_PERCENT)
                && (((BigDecimal) priorState).add(step).compareTo(BigDecimal.ONE) <= 0 && ((BigDecimal) priorState).add(step).compareTo(BigDecimal.ZERO) >= 0))
                cg.setValue(((BigDecimal) priorState).add(step));

        if (!priorState.equals(cg.value())) {
            if (!soundPlayed)
                Minecraft.getInstance()
                        .getSoundManager()
                        .play(SimpleSoundInstance.forUI(AllSoundEvents.SCROLL_VALUE.getMainEvent(),
                                cg.valueType() == CaptureGroupValueType.FR_PROPER ? (((!secondaryInput) ? 1.2f : 1.0f) + 0.2f * direction * (secondaryInput ? 1 : -1))
                                : cg.valueType() == CaptureGroupValueType.FR_DECIMAL || cg.valueType() == CaptureGroupValueType.FR_PERCENT ? (1.0f + 0.1f * (cg.value().floatValue() * 10f))
        : 1.2f + 0.1f * direction));
            soundPlayed = true;
            onChanged();
            return true;
        }

        return false;
    }

    @Override
    public RLECaptureGroupScrollInput writingTo(Label label) {
        this.displayLabel = label;
        if (label != null) writeToLabel();
        return this;
    }

    @Override
    protected void writeToLabel() {
        displayLabel.text = formatter.apply(cg.value());
    }

    public Number getValue() {
        return cg.value();
    }

    public RLECaptureGroupScrollInput setValue(Number value) {
        if (value instanceof BigDecimal stateBD) this.cg.setValue(stateBD.max(BigDecimal.ZERO).min(BigDecimal.ONE));
        else this.cg.setValue(value);

        updateTooltip();
        if (displayLabel != null) writeToLabel();
        return this;
    }

    public CaptureGroupValueType getValueType() {
        return cg.valueType();
    }

    private void setValueType(CaptureGroupValueType oldType, CaptureGroupValueType newType) {
        Number oldValue = cg.value();
        cache.remove(oldType);
        cache.put(oldType, oldValue);

        Number newValue = cache.getOrDefault(newType, switch (newType) {
            case FR_PROPER -> Fraction.getFraction((cache.getOrDefault(FR_PERCENT, cache.getOrDefault(FR_DECIMAL, NEW_DECIMAL)).toString()));
            case FR_PERCENT, FR_DECIMAL -> cache.getOrDefault(newType == FR_PERCENT ? FR_DECIMAL : FR_PERCENT, cache.containsKey(FR_PROPER) ? BigDecimal.valueOf(((Fraction) cache.get(FR_PROPER)).getNumerator())
                    .divide(BigDecimal.valueOf(((Fraction) cache.get(FR_PROPER)).getDenominator()), 2, RoundingMode.HALF_UP).stripTrailingZeros() : NEW_DECIMAL);
            default -> cache.getOrDefault(CHARS, NEW_INTEGER);
        });

        cg.setValueType(newType);
        cg.setValue(newValue);

        updateFormatter();
    }

    private void updateFormatter() {
        this.formatter = switch (cg.valueType()) {
            case FR_DECIMAL -> (v) -> formatDecimal((BigDecimal) v);
            case FR_PERCENT -> (v) -> formatPercent((BigDecimal) v);
            case FR_PROPER -> (v) -> formatFraction((Fraction) v);
            default -> (v) -> formatChars(v.intValue());
        };
    }

    @Override
    public void onChanged() {
        if (displayLabel != null) writeToLabel();
        if (onScroll != null) onScroll.accept(pcg, cg);
        pcg = cg.copy();
        updateTooltip();
    }

    @Override
    public void updateTooltip() {
        toolTip.clear();
        Component title = !r ? titleL : titleR, typeTitle = !r ? typeTitleL : typeTitleR;
        if (title == null) return;
        toolTip.add(title.plainCopy().withStyle(s -> s.withColor(HEADER_RGB.getRGB())));
        if (hint != null) toolTip.add(hint.plainCopy().withStyle(s -> s.withColor(HINT_RGB.getRGB())));

        toolTip.add((cg.valueType() == FR_PROPER
                ? (swapProperFractionManagementControls ? scrollToModifyPropNum : scrollToModifyPropDen)
                : cg.valueType() != CHARS ? scrollToModifyFrac : scrollToModifyChars)
                .plainCopy().withStyle(ChatFormatting.ITALIC, ChatFormatting.DARK_GRAY));

        if (cg.valueType() == CaptureGroupValueType.FR_PROPER) toolTip.add(
                (swapProperFractionManagementControls ? ctrlToModifyPropDen : ctrlToModifyPropNum).plainCopy().
                withStyle(ChatFormatting.ITALIC, ChatFormatting.DARK_GRAY));

        if (cg.valueType() != CaptureGroupValueType.FR_PROPER)
            toolTip.add(shiftScrollsFaster.plainCopy().withStyle(ChatFormatting.ITALIC, ChatFormatting.DARK_GRAY));
        toolTip.add(CommonComponents.EMPTY);

        toolTip.add(typeTitle.plainCopy().withStyle(s -> s.withColor(HEADER_RGB.getRGB())));
        for (CaptureGroupValueType vt : CaptureGroupValueType.values())
            toolTip.add(Component.empty()
                        .append((vt == cg.valueType() ? "-" : "") + "> ")
                        .append(typeOptions.get(vt.ordinal()))
                        .withStyle(vt == cg.valueType() ? ChatFormatting.WHITE : ChatFormatting.GRAY));
        toolTip.add(altToCycleType.plainCopy().withStyle(ChatFormatting.ITALIC, ChatFormatting.DARK_GRAY));
    }

    private Component formatChars(int v) {
        return Component.literal(String.format("%d", v));
    }

    private Component formatDecimal(BigDecimal v) {
        return Component.literal(String.format("%s", v.stripTrailingZeros().toPlainString() + (v.stripTrailingZeros().scale() < 1 ? ".0" : "")));
    }

    private Component formatPercent(BigDecimal v) {
        return Component.literal(String.format("%s%%", v.multiply(BigDecimal.valueOf(100)).stripTrailingZeros().toPlainString()));
    }

    private Component formatFraction(Fraction v) {
        return Component.literal(String.format("%s", v.toString()));
    }
}
