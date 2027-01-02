package com.vladiscrafter.createidlx.content.displayLink;

import com.simibubi.create.AllKeys;
import com.simibubi.create.foundation.gui.AllGuiTextures;
import com.simibubi.create.foundation.gui.AllIcons;
import com.simibubi.create.foundation.gui.widget.IconButton;
import com.simibubi.create.foundation.gui.widget.Label;
import com.simibubi.create.foundation.gui.widget.SelectionScrollInput;
import com.simibubi.create.foundation.utility.CreateLang;
import com.vladiscrafter.createidlx.CreateIDLX;
import com.vladiscrafter.createidlx.config.CIDLXConfigs;
import com.vladiscrafter.createidlx.foundation.gui.CreateIDLXGuiTextures;
import com.vladiscrafter.createidlx.mixin.accessor.create.SelectionScrollInputAccessor;
import com.vladiscrafter.createidlx.mixin.accessor.minecraft.EditBoxAccessor;
import com.vladiscrafter.createidlx.util.attachedLabel.AttachedLabelProcessingUtils;
import com.vladiscrafter.createidlx.util.gui.PlaceholderColoringUtils;
import com.vladiscrafter.createidlx.util.gui.ScrollingTruncatedString;
import com.vladiscrafter.createidlx.util.gui.UIRenderHelperAdditions;
import com.vladiscrafter.createidlx.util.substitute.DisplayLinkScreenMixinSubstitute;
import com.vladiscrafter.createidlx.util.widget.PlaceholderColoringEditBox;
import com.vladiscrafter.createidlx.util.widget.TextureButton;
import com.vladiscrafter.createidlx.util.widget.rle.RLECaptureGroupScrollInput;
import com.vladiscrafter.createidlx.util.widget.rle.RLECheckbox;
import com.vladiscrafter.createidlx.util.widget.rle.RLEPlaceholderTabButton;
import net.createmod.catnip.config.ui.ConfigHelper;
import net.createmod.catnip.config.ui.SubMenuConfigScreen;
import net.createmod.catnip.gui.AbstractSimiScreen;
import net.createmod.catnip.gui.ScreenOpener;
import net.createmod.catnip.gui.UIRenderHelper;
import net.createmod.catnip.gui.element.ScreenElement;
import net.createmod.catnip.gui.widget.AbstractSimiWidget;
import net.createmod.catnip.theme.Color;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.*;
import net.minecraft.util.FormattedCharSequence;
import org.apache.commons.lang3.function.TriFunction;

import java.util.*;
import java.util.function.BiFunction;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static com.vladiscrafter.createidlx.CreateIDLX.*;
import static com.vladiscrafter.createidlx.foundation.gui.CreateIDLXGuiTextures.*;
import static com.vladiscrafter.createidlx.util.attachedLabel.AttachedLabelPart.*;
import static com.vladiscrafter.createidlx.util.attachedLabel.AttachedLabelPart.PlaceholderType.*;
import static net.createmod.catnip.gui.widget.AbstractSimiWidget.HEADER_RGB;
import static net.minecraft.ChatFormatting.*;

public class DisplayLinkRichLabelEditorScreen extends AbstractSimiScreen {
    protected String text, oldText, cachedText, previewInput;
    MutableComponent previewOutput;
    protected Screen initiatorScreen;
    protected Consumer<String> onConfirm;

    protected LinkedHashMap<Integer, Placeholder> placeholders;
    int cachedPlaceholdersAmount;
    int selectedPlaceholderIndex;
    Placeholder selectedPlaceholder;

    protected TextureButton configButton;
    protected PlaceholderColoringEditBox labelBox;
    protected IconButton confirmButton, resetButton;

    protected TextureButton newPlaceholderTabButton;
    protected LinkedList<RLEPlaceholderTabButton> placeholderTabButtons;

    protected RLECheckbox standardPlaceholderCheckbox, alternativePlaceholderCheckbox;
    protected TextureButton placeholderTypeTogglingArea;
    protected RLECaptureGroupScrollInput leftGroupScrollInput, rightGroupScrollInput;
    protected LinkedHashMap<CaptureGroupValueType, Number> leftGroupCache, rightGroupCache;
    protected Label leftGroupScrollInputLabel, rightGroupScrollInputLabel;
    protected Component leftGroupScrollInputLabelCache, rightGroupScrollInputLabelCache;
    protected SelectionScrollInput leftGroupRoundingScrollInput, rightGroupRoundingScrollInput;
    protected int leftGroupRoundingCache, rightGroupRoundingCache;
    protected Label leftGroupRoundingScrollInputLabel, rightGroupRoundingScrollInputLabel;
    protected Component leftGroupRoundingLabelCache, rightGroupRoundingLabelCache;
    protected SelectionScrollInput leftGroupOperationSelector, middleGroupOperationSelector, rightGroupOperationSelector;
    protected Label leftGroupOperationSelectorLabel, middleGroupOperationSelectorLabel, rightGroupOperationSelectorLabel;
    protected TextureButton resetCaptureGroupsButton;
    protected RLECheckbox escapedPlaceholderFlagCheckbox, reversedPlaceholderFlagCheckbox, bifurcatablePlaceholderFlagCheckbox;
    protected EditBox previewInputBox;
    protected TextureButton previewOutputTooltipArea;

    private long previewOutputStringLastStateChangeMillis = Util.getMillis();
    boolean shiftHeldLastFrame = false;
    final CreateIDLXGuiTextures BACKGROUND = RICH_LABEL_EDITOR;
    final int PLACEHOLDER_TABS_SPACE = 336;

    final Component plType = translateLocal("placeholder_config.type.plate");
    final Component plTypeS = translateLocal("placeholder_config.type.standard");
    final Component plTypeA = translateLocal("placeholder_config.type.alternative");
    final Component plCaptureGroups = translateLocal("placeholder_config.capture_groups.plate");
    final Component plValueNone = translateLocal("placeholder_config.capture_groups.value_input.no_value");
    final Component plRoundingNone = translateLocal("placeholder_config.capture_groups.rounding_selector.no_rounding");
    final Component plFlags = translateLocal("placeholder_config.flags.plate");
    final Component plFlagEscaped = translateLocal("placeholder_config.flags.escaped");
    final Component plFlagReversed = translateLocal("placeholder_config.flags.reversed");
    final Component plFlagBifurcatable = translateLocal("placeholder_config.flags.bifurcatable");
    final Component prInputExample = translateLocal("preview.input_hint");
    final Component prOutputExample = translateLocal("preview.output_hint");

    final List<String> plRoundings = List.of("ceil", "floor", "auto");
    final List<String> plOperations = List.of("cut", "keep", "none");

    final Component plTypeTipHeader = translateLocal("placeholder_config.type.tooltip_header");
    final Component plRoundingLeftTipHeader = translateLocal("placeholder_config.capture_groups.rounding_selector.tooltip_header_l");
    final Component plRoundingRightTipHeader = translateLocal("placeholder_config.capture_groups.rounding_selector.tooltip_header_r");
    final Component plOperationLeftTipHeader = translateLocal("placeholder_config.capture_groups.operation_selector.tooltip_header_l");
    final Component plOperationMiddleTipHeader = translateLocal("placeholder_config.capture_groups.operation_selector.tooltip_header_m");
    final Component plOperationRightTipHeader = translateLocal("placeholder_config.capture_groups.operation_selector.tooltip_header_r");
    final Component plFlagEscapedTipHeader = translateLocal("placeholder_config.flags.escaped.tooltip_header");
    final Component plFlagReversedTipHeader = translateLocal("placeholder_config.flags.reversed.tooltip_header");
    final Component plFlagBifurcatableTipHeader = translateLocal("placeholder_config.flags.bifurcatable.tooltip_header");
    final Component plFlagTipEnabled = translateLocal("placeholder_config.flags.shared.tooltip_enabled");
    final Component plFlagTipDisabled = translateLocal("placeholder_config.flags.shared.tooltip_disabled");
    final Component prOutputTipHeader = translateLocal("preview.output_tooltip_header");

    final BiFunction<Boolean, Component, Component> sel = (b, c) -> (Component.literal(b ? "-> " : "> ").append(c))
            .withStyle(b ? WHITE : GRAY);
    final Function<Component, List<Component>> tip = c -> List.of(c.copy().withColor(HEADER_RGB.getRGB()),
            DisplayLinkScreenMixinSubstitute.holdShiftFixed());

    List<Component> plTypeTip = tip.apply(plTypeTipHeader.copy());
    List<Component> plFlagEscapedTip = tip.apply(plFlagEscapedTipHeader.copy());
    List<Component> plFlagReversedTip = tip.apply(plFlagReversedTipHeader.copy());
    List<Component> plFlagBifurcatableTip = tip.apply(plFlagBifurcatableTipHeader.copy());
    List<Component> prOutputTip = tip.apply(prOutputTipHeader.copy());

    List<? extends Component> plTypeTipInner, plFlagEscapedTipInner, plFlagReversedTipInner, plFlagBifurcatableTipInner;
    ArrayList<Component> prOutputTipInner;

    final int prOutputTipMaxPlRows = Math.floorDiv((Minecraft.getInstance().getWindow().getGuiScaledHeight() - 48), 10);

    final boolean saveLabelOnKeybindClosing = CIDLXConfigs.client.rleSaveLabelOnKeybindClosing.get();
    final CounterPosition counterPosition = CIDLXConfigs.client.rleCounterPosition.get();
    final boolean enableScreenConfigButton = CIDLXConfigs.client.rleEnableScreenConfigButton.get();
    final boolean enableOutputLinePreview = CIDLXConfigs.client.rleEnableOutputLinePreview.get();
    final int placeholderTabsLimit = CIDLXConfigs.client.rlePlaceholderTabsLimit.get() > 0 ? CIDLXConfigs.client.rlePlaceholderTabsLimit.get() : Integer.MAX_VALUE;
    final TabWidthDistributionMode tabWidthDistributionMode = CIDLXConfigs.client.rleTabWidthDistributionMode.get();
    final boolean configEnableClearerValueFieldSplitters = CIDLXConfigs.client.rleConfigEnableClearerValueFieldSplitters.get();
    final boolean rleConfigEnablePlaceholderPointer = CIDLXConfigs.client.rleConfigEnablePlaceholderPointer.get();
    final boolean rleConfigEnablePlaceholderPointerClamps = CIDLXConfigs.client.rleConfigEnablePlaceholderPointerClamps.get();
    final boolean enableResetCaptureGroupsButton = CIDLXConfigs.client.rleEnableResetCaptureGroupsButton.get();
    final boolean rleResetButtonHighlightFieldsToBeReset = CIDLXConfigs.client.rleResetButtonHighlightFieldsToBeReset.get();
    final boolean resetButtonHoldShiftToResetValues = CIDLXConfigs.client.rleResetButtonHoldShiftToResetValues.get();
    final boolean resetButtonHoldShiftToResetRoundings = CIDLXConfigs.client.rleResetButtonHoldShiftToResetRoundings.get();
    final boolean resetButtonHoldShiftToResetOperations = CIDLXConfigs.client.rleResetButtonHoldShiftToResetOperations.get();
    final boolean highlightProcessedInfoPartsInPreview = CIDLXConfigs.client.rleHighlightProcessedInfoPartsInPreview.get();
    final boolean underlineSelectedPlaceholderInPreview = CIDLXConfigs.client.rleUnderlineSelectedPlaceholderInPreview.get();
    final boolean enableOutputLinePreviewFieldHints = CIDLXConfigs.client.rleEnableOutputLinePreviewFieldHints.get();

    public DisplayLinkRichLabelEditorScreen(String text, Screen initiator, Consumer<String> onConfirm) {
        super(translate("gui.rich_label_editor.title"));

        this.text = text;
        this.oldText = text;
        this.cachedText = text;
        this.previewInput = "";
        this.previewOutput = CommonComponents.EMPTY.copy();
        this.initiatorScreen = initiator;
        this.onConfirm = onConfirm;

        this.placeholders = new LinkedHashMap<>();
        this.cachedPlaceholdersAmount = -1;
        this.selectedPlaceholderIndex = 0;
        this.selectedPlaceholder = invalid.copy();

        this.placeholderTabButtons = new LinkedList<>();

        this.leftGroupCache = new LinkedHashMap<>(3);
        this.rightGroupCache = new LinkedHashMap<>(3);

        this.leftGroupScrollInputLabelCache = plValueNone.copy();
        this.rightGroupScrollInputLabelCache = plValueNone.copy();

        this.leftGroupRoundingCache = 2;
        this.rightGroupRoundingCache = 2;

        this.leftGroupRoundingLabelCache = plRoundingNone.copy();
        this.rightGroupRoundingLabelCache = plRoundingNone.copy();
    }

    @Override
    protected void init() {
        setWindowSize(BACKGROUND.getWidth(), BACKGROUND.getHeight());
        super.init();
        clearWidgets();

        int x = guiLeft, y = guiTop;

        labelBox = new PlaceholderColoringEditBox(font, x + 14, y + 120, 332, 8, CommonComponents.EMPTY);
        labelBox.setTextColor(0xffffff);
        labelBox.setFocused(false);
        labelBox.setMaxLength(Integer.MAX_VALUE);
        labelBox.setColoring(CIDLXConfigs.client.colorPlaceholdersInRichLabelEditor.get());
        labelBox.setValue(text);
        labelBox.setResponder(this::onLabelUpdate);

        int hX = x + BACKGROUND.getWidth() / 2 - font.width(title) / 2;
        configButton = new TextureButton(hX - 13, y + 3, 9, 9, RLE_CONFIG);
        configButton.visible = enableScreenConfigButton;
        configButton.withCallback(() -> ScreenOpener.open(SubMenuConfigScreen.find(ConfigHelper.ConfigPath.parse(
                                    "createidlx:client." + CIDLXConfigs.client.displayLinkGUI.getName()
                                            + "." + CIDLXConfigs.client.richLabelEditorCustomization.getName()
                                            + "." + CIDLXConfigs.client.rleEnableScreenConfigButton.getName()))));

        confirmButton = new IconButton(x + BACKGROUND.getWidth() - 25, y + BACKGROUND.getHeight() - 24, AllIcons.I_CONFIRM).withCallback(this::onConfirm);
        resetButton = new IconButton(x + 7, y + BACKGROUND.getHeight() - 24, AllIcons.I_REFRESH).withCallback(this::onReset);

        addRenderableWidgets(labelBox, configButton, confirmButton, resetButton);

        clearGroupCaches(true, true);
        onLabelUpdate(text, true);
        selectPlaceholder(true, 0, placeholders.sequencedValues().getFirst());
        buildPreviewStuff();
    }

    private void buildPlaceholderTabs(int index) {
        if (placeholderTabButtons == null) placeholderTabButtons = new LinkedList<>();
        placeholderTabButtons.forEach(this::removeWidget);
        placeholderTabButtons.clear();
        if (newPlaceholderTabButton != null) removeWidget(newPlaceholderTabButton);

        int i = 0, x = guiLeft, tX = guiLeft + 4 + 2, y = guiTop + 16;
        boolean even = tabWidthDistributionMode == TabWidthDistributionMode.EVEN;

        if (even) tX += calculatePlaceholderButtonLeftGap();
        for (Placeholder placeholder : placeholders.sequencedValues().stream().limit(placeholderTabsLimit).toList()) {
            final int lI = i;
            RLEPlaceholderTabButton t = new RLEPlaceholderTabButton(tX, y,
                    (even ? calculatePlaceholderButtonWidth(false) : calculatePlaceholderButtonWidths().get(lI)), lI, placeholder);
            t.withCallback(() -> selectPlaceholder(true, lI, placeholder));
            t.withSecondaryCallback(() -> onPlaceholderUpdate(toStringIndex(t.getIndex()), t.getPlaceholder(), invalid.copy()));
            t.withTertiaryCallback(() -> onPlaceholderUpdate(toStringIndex(t.getIndex()) + t.getPlaceholder().length(), invalid.copy(), t.getPlaceholder().copy()));
            placeholderTabButtons.add(t);
            tX += (even ? calculatePlaceholderButtonWidth(true) : calculatePlaceholderButtonWidths().get(i) + 2);
            i++;
        }

        newPlaceholderTabButton = new TextureButton(x + (!placeholders.isEmpty() ? 345 : 171), y + 2, 9, 9, RLE_TABS_NEW, RLE_TABS_NEW_H);
        newPlaceholderTabButton.withCallback(this::createNewPlaceholder);
        newPlaceholderTabButton.setNonFocusable();

        addRenderableWidgets(placeholderTabButtons);
        addRenderableWidget(newPlaceholderTabButton);

        int ri = Math.min(index, Math.min(placeholders.size(), placeholderTabsLimit) - 1);
        selectPlaceholder(false, placeholders.isEmpty() ? -1 : ri, placeholders.isEmpty() ? invalid.copy() : placeholderTabButtons.get(ri).getPlaceholder());
    }

    private void buildPlaceholderConfig(int index) {
        List<? extends AbstractWidget> placeholderConfigWidgets = Arrays.asList(
                standardPlaceholderCheckbox, alternativePlaceholderCheckbox, placeholderTypeTogglingArea,
                leftGroupScrollInput, leftGroupScrollInputLabel,
                rightGroupScrollInput, rightGroupScrollInputLabel,
                leftGroupRoundingScrollInput, leftGroupRoundingScrollInputLabel,
                rightGroupRoundingScrollInput, rightGroupRoundingScrollInputLabel,
                leftGroupOperationSelector, leftGroupOperationSelectorLabel,
                middleGroupOperationSelector, middleGroupOperationSelectorLabel,
                rightGroupOperationSelector, rightGroupOperationSelectorLabel,
                resetCaptureGroupsButton,
                escapedPlaceholderFlagCheckbox, reversedPlaceholderFlagCheckbox, bifurcatablePlaceholderFlagCheckbox);

        placeholderConfigWidgets.stream().filter(Objects::nonNull).forEach(this::removeWidget);

        if (index == -1 || placeholders.isEmpty()) return;

        Placeholder placeholder = placeholderTabButtons.get(index).getPlaceholder();
        int psi = toStringIndex(index);

        int x = guiLeft + 11, y = guiTop + 44;

        standardPlaceholderCheckbox = new RLECheckbox(x + 12, y + 15);
        alternativePlaceholderCheckbox = new RLECheckbox(x + 12, y + 36);
        placeholderTypeTogglingArea = new TextureButton(x + 12, y + 24, 9, 12, AllIcons.I_NONE);

        standardPlaceholderCheckbox.setLinkedCheckbox(alternativePlaceholderCheckbox);
        standardPlaceholderCheckbox.setLinkedHoverEmulator(placeholderTypeTogglingArea);
        alternativePlaceholderCheckbox.setLinkedCheckbox(standardPlaceholderCheckbox);
        alternativePlaceholderCheckbox.setLinkedHoverEmulator(placeholderTypeTogglingArea);

        standardPlaceholderCheckbox.withCallback(() -> togglePlaceholderType(psi, placeholder));
        alternativePlaceholderCheckbox.withCallback(() -> togglePlaceholderType(psi, placeholder));
        placeholderTypeTogglingArea.withCallback(() -> togglePlaceholderType(psi, placeholder));

        standardPlaceholderCheckbox.getToolTip().addAll(plTypeTip);
        alternativePlaceholderCheckbox.getToolTip().addAll(plTypeTip);
//        placeholderTypeTogglingArea.getToolTip().addAll(plTypeTip);

        if (!placeholder.isType(INVALID)) {
            if (placeholder.isStandard()) standardPlaceholderCheckbox.setOn(true);
            else alternativePlaceholderCheckbox.setOn(true);
        }
        boolean alt = placeholder.isAlternative();

        List<MutableComponent> roundingOptions = plRoundings.stream()
                .map(e -> translateLocal("placeholder_config.capture_groups.rounding_selector.tooltip_" + e)).toList();
        List<MutableComponent> roundingIndicators = plRoundings.stream()
                        .map(e -> translateLocal("placeholder_config.capture_groups.rounding_selector.indicator_" + e)).toList();

        leftGroupRoundingScrollInputLabel = new Label(x + 103, y + 17, CommonComponents.EMPTY).withShadow();
        leftGroupRoundingScrollInput = new SelectionScrollInput(x + 98, y + 11, 16, 18);
        leftGroupRoundingScrollInput.forOptions(roundingOptions).format(roundingIndicators::get);
        leftGroupRoundingScrollInput.titled(plRoundingLeftTipHeader.plainCopy().withStyle(s -> s.withColor(HEADER_RGB.getRGB())));
        leftGroupRoundingScrollInput.setState(placeholder.properties().leftGroup().rounding().ordinal());
        leftGroupRoundingScrollInput.calling(i -> onPlaceholderUpdate(psi, placeholder.copy(),
                placeholder.copy().withProperties(placeholder.properties().copy().withLeftGroup(placeholder.properties().leftGroup().copy()
                        .withRounding(CaptureGroupRounding.values()[i])))));
        ((SelectionScrollInputAccessor) leftGroupRoundingScrollInput).createidlx$callUpdateTooltip();
        if (placeholder.properties().leftGroup().operation() != CaptureGroupOperation.NONE) {
            leftGroupRoundingScrollInput.writingTo(leftGroupRoundingScrollInputLabel);
            leftGroupRoundingLabelCache = leftGroupRoundingScrollInputLabel.text;
        } else {
            leftGroupRoundingScrollInput.setActive(false);
            leftGroupRoundingScrollInputLabel.text = leftGroupRoundingLabelCache;
        }

        rightGroupRoundingScrollInputLabel = new Label(x + 229, y + 17, CommonComponents.EMPTY).withShadow();
        rightGroupRoundingScrollInput = new SelectionScrollInput(x + 224, y + 11, 16, 18);
        rightGroupRoundingScrollInput.forOptions(roundingOptions).format(roundingIndicators::get);
        rightGroupRoundingScrollInput.titled(plRoundingRightTipHeader.plainCopy().withStyle(s -> s.withColor(HEADER_RGB.getRGB())));
        rightGroupRoundingScrollInput.setState(placeholder.properties().rightGroup().rounding().ordinal());
        rightGroupRoundingScrollInput.calling(i -> onPlaceholderUpdate(psi, placeholder.copy(),
                placeholder.copy().withProperties(placeholder.properties().copy().withRightGroup(placeholder.properties().rightGroup().copy()
                        .withRounding(CaptureGroupRounding.values()[i])))));
        ((SelectionScrollInputAccessor) rightGroupRoundingScrollInput).createidlx$callUpdateTooltip();
        if (placeholder.properties().rightGroup().operation() != CaptureGroupOperation.NONE) {
            rightGroupRoundingScrollInput.writingTo(rightGroupRoundingScrollInputLabel);
            rightGroupRoundingLabelCache = rightGroupRoundingScrollInputLabel.text;
        } else {
            rightGroupRoundingScrollInput.setActive(false);
            rightGroupRoundingScrollInputLabel.text = rightGroupRoundingLabelCache;
        }

        leftGroupScrollInputLabel = new Label(x + 118, y + 17, CommonComponents.EMPTY).withShadow();
        leftGroupScrollInput = new RLECaptureGroupScrollInput(x + 114, y + 11, 46, 18,
                placeholder.properties().leftGroup(), false, leftGroupCache);
        leftGroupScrollInput.withScrollCallback((pcg, cg) -> onPlaceholderUpdate(psi,
                    placeholder.copy().withProperties(placeholder.properties().copy().withLeftGroup(pcg.copy())),
                    placeholder.withProperties(placeholder.properties().copy().withLeftGroup(cg.copy())))).updateTooltip();
        leftGroupScrollInputLabel.colored(leftGroupScrollInput.isActive() ? 0xFFFFFF : 0xA3A3A3);
        if (placeholder.properties().leftGroup().operation() != CaptureGroupOperation.NONE) {
            leftGroupScrollInput.writingTo(leftGroupScrollInputLabel);
            leftGroupScrollInputLabelCache = leftGroupScrollInputLabel.text;
        } else leftGroupScrollInputLabel.text = leftGroupScrollInputLabelCache;

        rightGroupScrollInputLabel = new Label(x + 183, y + 17, CommonComponents.EMPTY).withShadow();
        rightGroupScrollInput = new RLECaptureGroupScrollInput(x + 178, y + 11, 46, 18,
                placeholder.properties().rightGroup(), true, rightGroupCache);
        rightGroupScrollInput.withScrollCallback((pcg, cg) -> onPlaceholderUpdate(psi,
                placeholder.copy().withProperties(placeholder.properties().copy().withRightGroup(pcg.copy())),
                placeholder.withProperties(placeholder.properties().copy().withRightGroup(cg.copy())))).updateTooltip();
        rightGroupScrollInputLabel.colored(rightGroupScrollInput.isActive() ? 0xFFFFFF : 0xA3A3A3);
        if (placeholder.properties().rightGroup().operation() != CaptureGroupOperation.NONE) {
            rightGroupScrollInput.writingTo(rightGroupScrollInputLabel);
            rightGroupScrollInputLabelCache = rightGroupScrollInputLabel.text;
        } else rightGroupScrollInputLabel.text = rightGroupScrollInputLabelCache;

        readjustPlaceholderConfigLabelPositions(x, y);

        List<MutableComponent> operationsFull = plOperations.stream()
                .map(e -> translateLocal("placeholder_config.capture_groups.operation_selector."
                        + (!alt ? "standard" : "alternative") + "." + e + "_full")).toList();
        List<MutableComponent> operationsShort = plOperations.stream()
                .map(e -> translateLocal("placeholder_config.capture_groups.operation_selector."
                        + (!alt ? "standard" : "alternative") + "." + e + "_short")).toList();

        leftGroupOperationSelectorLabel = new Label(x + 103, y + 38, CommonComponents.EMPTY).withShadow();
        leftGroupOperationSelector = new SelectionScrollInput(x + 98, y + 32, !alt ? 69 : 44, 18);
        leftGroupOperationSelector.forOptions(operationsFull).format(operationsShort::get).writingTo(leftGroupOperationSelectorLabel)
                .setState(placeholder.properties().leftGroup().operation().ordinal());
        leftGroupOperationSelector.titled(plOperationLeftTipHeader.plainCopy().withStyle(s -> s.withColor(HEADER_RGB.getRGB())));
        leftGroupOperationSelector.calling(s -> selectCaptureGroupOperation(psi, placeholder, 0, s));
        ((SelectionScrollInputAccessor) leftGroupOperationSelector).createidlx$callUpdateTooltip();

        if (alt) {
            middleGroupOperationSelectorLabel = new Label(x + 152, y + 38, CommonComponents.EMPTY).withShadow();
            middleGroupOperationSelector = new SelectionScrollInput(x + 147, y + 32, 44, 18);
            middleGroupOperationSelector.forOptions(operationsFull).format(operationsShort::get).writingTo(middleGroupOperationSelectorLabel)
                    .setState(placeholder.properties().middleGroupOperation().ordinal());
            middleGroupOperationSelector.titled(plOperationMiddleTipHeader.plainCopy().withStyle(s -> s.withColor(HEADER_RGB.getRGB())));
            middleGroupOperationSelector.calling(s -> selectCaptureGroupOperation(psi, placeholder, 1, s));
            ((SelectionScrollInputAccessor) middleGroupOperationSelector).createidlx$callUpdateTooltip();
        }

        rightGroupOperationSelectorLabel = new Label(x + (!alt ? 176 : 201), y + 38, CommonComponents.EMPTY).withShadow();
        rightGroupOperationSelector = new SelectionScrollInput(x + (!alt ? 171 : 196), y + 32, !alt ? 69 : 44, 18);
        rightGroupOperationSelector.forOptions(operationsFull).format(operationsShort::get).writingTo(rightGroupOperationSelectorLabel)
                .setState(placeholder.properties().rightGroup().operation().ordinal());
        rightGroupOperationSelector.titled(plOperationRightTipHeader.plainCopy().withStyle(s -> s.withColor(HEADER_RGB.getRGB())));
        rightGroupOperationSelector.calling(s -> selectCaptureGroupOperation(psi, placeholder, 2, s));
        ((SelectionScrollInputAccessor) rightGroupOperationSelector).createidlx$callUpdateTooltip();

        if (enableResetCaptureGroupsButton) {
            resetCaptureGroupsButton = new TextureButton(x + 164, y + 16, 11, 11, RLE_PL_CONFIG_RESET, RLE_PL_CONFIG_RESET_H);
            resetCaptureGroupsButton.withCallback(() -> resetPlaceholderProperties(psi, placeholder));
            if (resetButtonHoldShiftToResetValues || resetButtonHoldShiftToResetRoundings || resetButtonHoldShiftToResetOperations)
                resetCaptureGroupsButton.withSpecialHoverTexture(AllKeys.SHIFT_MODIFIER, RLE_PL_CONFIG_RESET_HR);
            resetCaptureGroupsButton.setNonFocusable();
        }

        escapedPlaceholderFlagCheckbox = new RLECheckbox(x + 253, y + 10);
        escapedPlaceholderFlagCheckbox.withCallback(() -> togglePlaceholderFlag(psi, placeholder, 0));
        escapedPlaceholderFlagCheckbox.getToolTip().addAll(plFlagEscapedTip);
        escapedPlaceholderFlagCheckbox.setOn(placeholder.flags().isEscaped());

        reversedPlaceholderFlagCheckbox = new RLECheckbox(x + 253, y + 25);
        reversedPlaceholderFlagCheckbox.withCallback(() -> togglePlaceholderFlag(psi, placeholder, 1));
        reversedPlaceholderFlagCheckbox.getToolTip().addAll(plFlagReversedTip);
        reversedPlaceholderFlagCheckbox.setOn(placeholder.flags().isReversed());

        bifurcatablePlaceholderFlagCheckbox = new RLECheckbox(x + 253, y + 40);
        bifurcatablePlaceholderFlagCheckbox.withCallback(() -> togglePlaceholderFlag(psi, placeholder, 2));
        bifurcatablePlaceholderFlagCheckbox.getToolTip().addAll(plFlagBifurcatableTip);
        bifurcatablePlaceholderFlagCheckbox.setOn(placeholder.flags().isBifurcatable());

        addRenderableWidgets(standardPlaceholderCheckbox, alternativePlaceholderCheckbox, placeholderTypeTogglingArea,
                leftGroupRoundingScrollInputLabel, leftGroupRoundingScrollInput,
                rightGroupRoundingScrollInputLabel, rightGroupRoundingScrollInput,
                leftGroupScrollInputLabel, leftGroupScrollInput,
                rightGroupScrollInputLabel, rightGroupScrollInput,
                leftGroupOperationSelectorLabel, leftGroupOperationSelector,
                rightGroupOperationSelectorLabel, rightGroupOperationSelector,
                escapedPlaceholderFlagCheckbox, reversedPlaceholderFlagCheckbox, bifurcatablePlaceholderFlagCheckbox);
        if (alt) addRenderableWidgets(middleGroupOperationSelectorLabel, middleGroupOperationSelector);
        if (enableResetCaptureGroupsButton) addRenderableWidget(resetCaptureGroupsButton);
    }

    private void readjustPlaceholderConfigLabelPositions(int x, int y) {
        if (leftGroupScrollInputLabel == null || rightGroupScrollInputLabel == null) return;

        int leftValueOverflow = font.width(leftGroupScrollInputLabel.text) - 40, rightValueOverflow = font.width(rightGroupScrollInputLabel.text) - 40;
        int maxLVO = 9 - font.width(leftGroupRoundingScrollInputLabel.text), maxRVO = 9 - font.width(rightGroupRoundingScrollInputLabel.text);

        if (leftValueOverflow < -4) leftGroupScrollInputLabel.setX(x + 118 + (font.width(leftGroupRoundingScrollInputLabel.text) - 6));

        if (leftValueOverflow > 0) leftGroupScrollInputLabel.setX(x + 118 - Math.min(leftValueOverflow, maxLVO));
        if (leftValueOverflow > maxLVO) leftGroupScrollInputLabel.text = Component.literal("..." + font
                .plainSubstrByWidth(leftGroupScrollInputLabel.text.getString(), 45 - font.width("..."), true));

        if (rightValueOverflow > 0) rightGroupScrollInputLabel.setX(x + 183 - Math.min(rightValueOverflow, maxRVO) - (rightValueOverflow == maxRVO ? 1 : 0));
        if (rightValueOverflow > maxRVO) rightGroupScrollInputLabel.text = Component.literal("..." + font
                .plainSubstrByWidth(rightGroupScrollInputLabel.text.getString(), 45 - font.width("..."), true));

        rightGroupRoundingScrollInputLabel.setX(x + 229 - (font.width(rightGroupRoundingScrollInputLabel.text) - 6));
    }

    private void buildPreviewStuff() {
        if (!enableOutputLinePreview) return;

        int x = guiLeft, y = guiTop + 142;

        if (previewInputBox != null) removeWidget(previewInputBox);

        previewInputBox = new EditBox(font, x + 8, y + 11, 345, 8, CommonComponents.EMPTY);
        previewInputBox.setBordered(false);
        previewInputBox.setMaxLength(128);
        previewInputBox.setTextColor(0x714A40);
        previewInputBox.setTextShadow(false);
        previewInputBox.setFocused(false);
        previewInputBox.setValue(previewInput);
        previewInputBox.setResponder(this::onPreviewInputUpdate);
        previewInputBox.setFormatter((s, i) -> previewInputBox.isFocused()
                ? FormattedCharSequence.forward(s, Style.EMPTY) : FormattedCharSequence.EMPTY);

        previewOutputTooltipArea = new TextureButton(x + 8, y + 38, 344, 20, AllIcons.I_NONE);
        previewOutputTooltipArea.getToolTip().addAll(prOutputTip);

        addRenderableWidget(previewInputBox);
        addRenderableOnly(previewOutputTooltipArea);
    }

    @Override
    protected void renderWindow(GuiGraphics graphics, int mouseX, int mouseY, float partialTicks) {
        int x = guiLeft;
        int y = guiTop;

        graphics.fillGradient(0, 0, this.width, this.height, -1072689136, -804253680);
        BACKGROUND.render(graphics, x, y);

        int hX = x + BACKGROUND.getWidth() / 2 - font.width(title) / 2;
        graphics.drawString(font, title, hX, y + 4, 0x505050, false);

        renderElements(graphics, x, y);

        if (shiftHeldLastFrame != AllKeys.shiftDown()) refreshTooltips();
        shiftHeldLastFrame = AllKeys.shiftDown();
    }

    private void renderElements(GuiGraphics graphics, int x, int y) {
        RLE_FIELD.render(graphics, x, y + 106);
        renderPlaceholderConfigStuff(graphics, x, y);
        renderCounter(graphics, x, y);
        renderPreviewStuff(graphics, x, y + 142);
        UIRenderHelperAdditions.drawStretched(graphics, x + 29, y + 210, 302, 24, RLE_BOTTOM_TABS_COVER, 512, 512);
    }

    private void renderPlaceholderConfigStuff(GuiGraphics graphics, int x, int y) {
        UIRenderHelperAdditions.drawStretched(graphics, x + 3, y + 15, 354, 16, RLE_TABS_BG_E, 512, 512);
        UIRenderHelperAdditions.drawStretched(graphics, x + 4, y + 15, 352, 16, RLE_TABS_BG_M, 512, 512);

        if (placeholders == null || placeholders.isEmpty()) return;

        RLE_TABS_SEPARATOR.render(graphics, x + 342, y + 17);

        RLE_PL_CONFIG_BG_L.render(graphics, x + 5, y + 38);
        UIRenderHelperAdditions.drawStretched(graphics, x + 11, y + 38, 338, 66, RLE_PL_CONFIG_BG_M, 512, 512);
        RLE_PL_CONFIG_BG_R.render(graphics, x + 349, y + 38);

        RLE_PL_CONFIG_SEPARATOR.render(graphics, x + 107 - 6, y + 46);
        RLE_PL_CONFIG_SEPARATOR.render(graphics, x + 249 + 6, y + 46);

        int sideNameplateInnerWidth = Math.max(40, Math.clamp(Math.max(font.width(plType) + 2, font.width(plFlags) + 2), 20, 92));
        int middleNameplateInnerWidth = Math.max(90, Math.clamp(font.width(plCaptureGroups) + 2 + 18, 20, 134));
        if (middleNameplateInnerWidth % 2 == 1 && middleNameplateInnerWidth < 134) middleNameplateInnerWidth++;

        int lX = x - 3 + 11 + 48 - ((int) Math.ceil((double) sideNameplateInnerWidth / 2));
        int mX = x + 11 + 100 + 69 - ((int) Math.ceil((double) middleNameplateInnerWidth / 2));
        int rX = x + 3 + 11 + 242 + 48 - ((int) Math.ceil((double) sideNameplateInnerWidth / 2))
                + ((sideNameplateInnerWidth % 2 == 1 && sideNameplateInnerWidth < 92) ? 1 : 0);

        int fY = y + 34;

        RLE_PL_CONFIG_FG_L.render(graphics, lX - 2, fY);
        UIRenderHelperAdditions.drawStretched(graphics, lX, fY, sideNameplateInnerWidth, 16, RLE_PL_CONFIG_FG_M, 512, 512);
        RLE_PL_CONFIG_FG_R.render(graphics, lX + sideNameplateInnerWidth, fY);

        RLE_PL_CONFIG_FG_L.render(graphics, mX - 2, fY);
        UIRenderHelperAdditions.drawStretched(graphics, mX, fY, middleNameplateInnerWidth, 16, RLE_PL_CONFIG_FG_M, 512, 512);
        RLE_PL_CONFIG_FG_R.render(graphics, mX + middleNameplateInnerWidth, fY);

        RLE_PL_CONFIG_FG_L.render(graphics, rX - 2, fY);
        UIRenderHelperAdditions.drawStretched(graphics, rX, fY, sideNameplateInnerWidth, 16, RLE_PL_CONFIG_FG_M, 512, 512);
        RLE_PL_CONFIG_FG_R.render(graphics, rX + sideNameplateInnerWidth, fY);

        graphics.drawCenteredString(font, plType, x - 3 + 11 + 48, fY + 4, 0xffffff);
        graphics.drawCenteredString(font, plCaptureGroups, x + 11 + 100 + 69, fY + 4, 0xffffff);
        graphics.drawCenteredString(font, plFlags, x + 3 + 11 + 242 + 48, fY + 4, 0xffffff);

        graphics.drawString(font, plTypeS, x + 36, y + 60, 0xffffff);
        RLE_PL_CONFIG_TYPES_CONNECTOR.render(graphics, x + 27, y + 69);
        graphics.drawString(font, plTypeA, x + 36, y + 81, 0xffffff);

        boolean cs = configEnableClearerValueFieldSplitters;
        boolean alt = selectedPlaceholder.isAlternative();
        int leftRoundingBoxExt = ((leftGroupRoundingScrollInput != null && leftGroupRoundingScrollInput.getState() == 2) ? 1 : 0) - (cs ? 1 : 0);
        int rightRoundingBoxExt = ((rightGroupRoundingScrollInput != null && rightGroupRoundingScrollInput.getState() == 2) ? 1 : 0) + (cs ? 1 : 0);
        ScreenElement splitter = cs ? AllGuiTextures.DATA_AREA_END : RLE_TABS_SEPARATOR;
        if (selectedPlaceholder.type() != INVALID) {
            drawInputBox(graphics, x + 124, y + 56, 47);
            drawInputBox(graphics, x + 109, y + 56, 16 + leftRoundingBoxExt);
            drawInputBox(graphics, x + 234, y + 56, 17);
            drawInputBox(graphics, x + 189, y + 56, 47 - rightRoundingBoxExt);

            drawInputBox(graphics, x + 109, y + 56, 62);
            drawInputBox(graphics, x + 189, y + 56, 62);
            if (cs) {
                AllGuiTextures.DATA_AREA_END.render(graphics, x + 124 + leftRoundingBoxExt, y + 56);
                AllGuiTextures.DATA_AREA_END.render(graphics, x + 235 - rightRoundingBoxExt, y + 56);
            } else {
                UIRenderHelperAdditions.drawCroppedColored(graphics, x + 124 + leftRoundingBoxExt, y + 61,
                        0, 1, 8, Color.WHITE, RLE_TABS_SEPARATOR, 512, 512);
                UIRenderHelperAdditions.drawCroppedColored(graphics, x + 235 - rightRoundingBoxExt, y + 61,
                        0, 1, 8, Color.WHITE, RLE_TABS_SEPARATOR, 512, 512);
            }
            drawInputBox(graphics, x + 109, y + 77, !alt ? 69 : 44);
            if (alt) drawInputBox(graphics, x + 158, y + 77, 44);
            drawInputBox(graphics, x + (!alt ? 182 : 207), y + 77, !alt ? 69 : 44);
        }

        int w = 0xFFFFFF, g = 0xA3A3A3, b = 0xCCD4FF, r = 0xFFD4CC;

        leftGroupScrollInputLabel.colored(leftGroupScrollInput.isActive() ? w : g);
        rightGroupScrollInputLabel.colored(rightGroupScrollInput.isActive() ? w : g);

        leftGroupRoundingScrollInputLabel.colored(leftGroupRoundingScrollInput.isActive() ? w : g);
        rightGroupRoundingScrollInputLabel.colored(rightGroupRoundingScrollInput.isActive() ? w : g);

        leftGroupOperationSelectorLabel.colored(w);
        if (alt) middleGroupOperationSelectorLabel.colored(w);
        rightGroupOperationSelectorLabel.colored(w);

        if (resetCaptureGroupsButton != null && rleResetButtonHighlightFieldsToBeReset && resetCaptureGroupsButton.isHovered()) {
            boolean s = AllKeys.shiftDown();
            int rw = (s ? r : w), rb = (s ? r : b),
                    vc = (resetButtonHoldShiftToResetValues ? rw : rb),
                    rc = (resetButtonHoldShiftToResetRoundings ? rw : rb),
                    oc = (resetButtonHoldShiftToResetOperations ? rw : rb);

            if (leftGroupScrollInput.isActive() && !(leftGroupScrollInput.getValueType() == CaptureGroupValueType.CHARS
                    && leftGroupScrollInput.getValue().intValue() == 0)) leftGroupScrollInputLabel.colored(vc);
            if (rightGroupScrollInput.isActive() && !(rightGroupScrollInput.getValueType() == CaptureGroupValueType.CHARS
                    && rightGroupScrollInput.getValue().intValue() == 0)) rightGroupScrollInputLabel.colored(vc);

            if (leftGroupRoundingScrollInput.isActive() && leftGroupRoundingScrollInput.getState() != 2) leftGroupRoundingScrollInputLabel.colored(rc);
            if (rightGroupRoundingScrollInput.isActive() && rightGroupRoundingScrollInput.getState() != 2) rightGroupRoundingScrollInputLabel.colored(rc);

            if (leftGroupOperationSelector.getState() != 2) leftGroupOperationSelectorLabel.colored(oc);
            if (alt && middleGroupOperationSelector.getState() != 2) middleGroupOperationSelectorLabel.colored(oc);
            if (rightGroupOperationSelector.getState() != 2) rightGroupOperationSelectorLabel.colored(oc);
        }

        graphics.drawString(font, plFlagEscaped, x + 277, y + 55, 0xffffff);
        graphics.drawString(font, plFlagReversed, x + 277, y + 70, 0xffffff);
        graphics.drawString(font, plFlagBifurcatable, x + 277, y + 85, 0xffffff);


        if (labelBox.getSelectedPlaceholderX() != null && (rleConfigEnablePlaceholderPointer || rleConfigEnablePlaceholderPointerClamps)) {
            boolean c = labelBox.isColoring();
            int sps = labelBox.getSelectedPlaceholderX().x(), spe = labelBox.getSelectedPlaceholderX().y();
            int ptrX = Math.round(sps + (float) (spe - sps) / 2) - 7;
            if (rleConfigEnablePlaceholderPointer) {
                RLE_PL_CONFIG_POINTER.render(graphics, ptrX, y + 101);
                graphics.fill(sps, y + 119, spe, y + 129, 0xFFA3A3A3);
            }

            if (rleConfigEnablePlaceholderPointerClamps) {
                graphics.fill(sps, y + 116, spe, y + 117, 0xFF575757);
                graphics.fill(sps, y + 117, spe, y + 119, 0xFF6E6E6E);
                graphics.fill(sps + 1, y + 117, spe - 1, y + 118, c ? 0xFFFFFFFF : 0xFFA3A3A3);

                graphics.fill(sps, y + 131, spe, y + 132, 0xFF575757);
                graphics.fill(sps, y + 129, spe, y + 131, 0xFF6E6E6E);
                graphics.fill(sps + 1, y + 130, spe - 1, y + 131, c ? 0xFFFFFFFF : 0xFFA3A3A3);

                if (c) {
                    graphics.fill(sps + 1, y + 117, spe - 1, y + 118, PlaceholderColoringUtils.getHighlightColor(selectedPlaceholder));
                    graphics.fill(sps + 1, y + 130, spe - 1, y + 131, PlaceholderColoringUtils.getHighlightColor(selectedPlaceholder));
                }
            }
        }
    }

    private void refreshTooltips() { // called every time AllKeys.shiftDown() changes state & after refreshTooltipsLazily()
        HashMap<AbstractSimiWidget, List<? extends Component>> widgetsWithInnerTooltips = new HashMap<>() {{
            put(standardPlaceholderCheckbox, plTypeTipInner);
            put(alternativePlaceholderCheckbox, plTypeTipInner);
            put(placeholderTypeTogglingArea, plTypeTipInner);
            put(escapedPlaceholderFlagCheckbox, plFlagEscapedTipInner);
            put(reversedPlaceholderFlagCheckbox, plFlagReversedTipInner);
            put(bifurcatablePlaceholderFlagCheckbox, plFlagBifurcatableTipInner);
            put(previewOutputTooltipArea, prOutputTipInner);
        }};

        for (AbstractSimiWidget widget : widgetsWithInnerTooltips.keySet().stream().filter(Objects::nonNull).toList()) {
            List<Component> t = widget.getToolTip();
            if (!t.isEmpty()) {
                Component title = t.getFirst().copy();
                t.clear();
                t.add(title);
                t.add(DisplayLinkScreenMixinSubstitute.holdShiftFixed());
                List<? extends Component> it = widgetsWithInnerTooltips.get(widget);
                if (AllKeys.shiftDown() && it != null && it.stream().noneMatch(Objects::isNull)) t.addAll(it);
            }
        }

        resetCaptureGroupsButton.getToolTip().clear();
        resetCaptureGroupsButton.getToolTip().addAll(buildResetButtonTip());
    }

    @SuppressWarnings("DataFlowIssue")
    private void refreshTooltipsLazily() { // called on demand
        if (selectedPlaceholder == null || selectedPlaceholder.isType(INVALID)) return;

        String pl = selectedPlaceholder.getString(), pln = selectedPlaceholder.copy().asNotEscaped().getString();
        boolean s = selectedPlaceholder.isStandard();
        boolean e = selectedPlaceholder.isEscaped();
        boolean r = selectedPlaceholder.flags().isReversed();
        boolean b = selectedPlaceholder.flags().isBifurcatable();
        Component plb = translateLocal("placeholder_config.flags.bifurcatable.tooltip_2_placeholder");
        if (!s) plb = Component.literal(AttachedLabelProcessingUtils.getPlaceholder(plb.getString(), 0).withType(TRIM_ALT).getString());

        Function<Boolean, Component> indicator = on -> (on ? plFlagTipEnabled : plFlagTipDisabled).copy().withStyle(on ? GREEN : RED);
        /*BiFunction<Boolean, String, String> exampleInput = (doModify, fallback) ->
                !previewInput.isBlank() ? (doModify ? AttachedLabelProcessingUtils.breakDownAndAssembleLabel(pl, previewInput) : previewInput) : fallback;*/
        TriFunction<Boolean, MutableComponent, MutableComponent, Component> example = (on, ds, es) ->
                ds.withStyle(on ? WHITE : DARK_GRAY).append(Component.literal(" -> ").withStyle(GRAY).append(es.withStyle(!on ? WHITE : DARK_GRAY)));
        Component ex = translateLocal("placeholder_config.flags.shared.tooltip_example").withStyle(GRAY);
        Function<Component, Component> exw = plh ->
                translateLocal("placeholder_config.flags.shared.tooltip_example_dynamic", plh.copy().withStyle(WHITE)).withStyle(GRAY);

        plTypeTipInner = Stream.of(
                translateMultiline("gui.rich_label_editor.placeholder_config.type.tooltip_1", GRAY.getColor()).stream(),
                translateMultiline("gui.rich_label_editor.placeholder_config.type.tooltip_2", GRAY.getColor(),
                        sel.apply(s, translateLocal("placeholder_config.type.tooltip_2_s")),
                        sel.apply(!s, translateLocal("placeholder_config.type.tooltip_2_a"))).stream(),
                Stream.of(translateLocal("placeholder_config.type.tooltip_3",
                        Component.literal(s ? pl : selectedPlaceholder.copy().withType(TRIM).getString()).withStyle(s ? WHITE : DARK_GRAY),
                        Component.literal(s ? "<-" : "->").withStyle(GRAY),
                        Component.literal(!s ? pl : selectedPlaceholder.copy().withType(TRIM_ALT).getString()).withStyle(!s ? WHITE : DARK_GRAY))),
                translateMultiline("gui.rich_label_editor.placeholder_config.type.tooltip_4", GRAY.getColor()).stream()
        ).flatMap(a1 -> a1).toList();

        plFlagEscapedTipInner = Stream.of(
                Stream.of(indicator.apply(e)),
                translateMultiline("gui.rich_label_editor.placeholder_config.flags.escaped.tooltip_1", GRAY.getColor()).stream(),
                Stream.of(ex),
                Stream.of(example.apply(!e, translateLocal("placeholder_config.flags.escaped.tooltip_2_keyword"), Component.literal(pln)))
        ).flatMap(b1 -> b1).toList();

        plFlagReversedTipInner = Stream.of(
                Stream.of(indicator.apply(r)),
                translateMultiline("gui.rich_label_editor.placeholder_config.flags.reversed.tooltip_1", GRAY.getColor()).stream(),
                Stream.of(exw.apply(Component.literal(dollar.getString()))),
                Stream.of(example.apply(!r, translateLocal("placeholder_config.flags.reversed.tooltip_2_keyword"),
                        Component.literal(AttachedLabelProcessingUtils.breakDownAndAssembleLabel(dollar.copy().asReversed().getString(),
                                translateLocal("placeholder_config.flags.reversed.tooltip_2_keyword").getString()))))
        ).flatMap(c1 -> c1).toList();

        plFlagBifurcatableTipInner = Stream.of(
                Stream.of(indicator.apply(b)),
                translateMultiline("gui.rich_label_editor.placeholder_config.flags.bifurcatable.tooltip_1", GRAY.getColor(),
                        translateLocal("placeholder_config.capture_groups.operation_selector."
                                + (s ? "standard" : "alternative") + ".cut_full")).stream(),
                Stream.of(exw.apply(plb)),
                Stream.of(example.apply(!b, translateLocal("placeholder_config.flags.bifurcatable.tooltip_2_keyword"),
                        Component.literal(AttachedLabelProcessingUtils.breakDownAndAssembleLabel(AttachedLabelProcessingUtils
                                .getPlaceholder(plb.getString(), 0).asBifurcatable().getString(),
                                translateLocal("placeholder_config.flags.bifurcatable.tooltip_2_keyword").getString()))))
        ).flatMap(d1 -> d1).toList();

        prOutputTipInner = new ArrayList<>();
        prOutputTipInner.add(CommonComponents.EMPTY);
        if (previewInput.isBlank()) prOutputTipInner.addAll(
                translateMultiline("gui.rich_label_editor.preview.output_tooltip_empty", GRAY.getColor(),
                        translateLocal("preview.input_hint").withColor(0xF8F8EC))
        );
        else if (!placeholders.isEmpty()) {
            int sz = placeholders.sequencedValues().size(), lim = prOutputTipMaxPlRows;
            placeholders.sequencedValues().stream().limit(lim).forEach(p ->
                    prOutputTipInner.add(Component.literal(p.getString()).withColor(PlaceholderColoringUtils.getHighlightColor(p))
                            .append(Component.literal(" -> ").withStyle(GRAY)
                                    .append(Component.literal(AttachedLabelProcessingUtils.breakDownAndAssembleLabel(p.getString(), previewInput))
                                            .withColor(!p.isEscaped() ? PlaceholderColoringUtils.getHighlightColor(p) : 0xFFFFFF)))));
            if (sz > lim) prOutputTipInner.add(translateLocal("preview.output_tooltip_footer",
                    Component.literal("" + (sz - lim)).withStyle(GRAY)).withStyle(DARK_GRAY));
        }

        refreshTooltips();
    }

    @SuppressWarnings("DataFlowIssue")
    private List<Component> buildResetButtonTip() {
        String l = "placeholder_config.capture_groups.reset_button.";
        boolean v = !resetButtonHoldShiftToResetValues, r = !resetButtonHoldShiftToResetRoundings, o = !resetButtonHoldShiftToResetOperations;
        List<Component> noShift = new ArrayList<>(), needShift = new ArrayList<>();
        Collections.addAll((v ? noShift : needShift), translateLocal(l + "values"));
        Collections.addAll((r ? noShift : needShift), translateLocal(l + "roundings"));
        Collections.addAll((o ? noShift : needShift), translateLocal(l + "operations"));

        boolean three = false, two = false, one = false, none = false;
        switch (noShift.size()) {
            case 3 -> three = true;
            case 2 -> two = true;
            case 1 -> one = true;
            case 0 -> none = true;
        }

        List<Component> result = new ArrayList<>();

        result.add(translateLocal(l + "header",
                (three || none) ? translateLocal(l + "all_elements")
                        : two ? translateLocal(l + "two_elements", noShift.toArray()) : noShift.getFirst())
                .withColor(HEADER_RGB.getRGB()));

        if (!three) result.add((translateLocal(l + "hint", CreateLang.translateDirect("tooltip.keyShift")
                        .withColor(hasShiftDown() ? 0xFFD4CC : GRAY.getColor()),
                none ? translateLocal(l + "any_elements") : translateLocal(l + "more_elements",
                        one ? translateLocal(l + "two_elements", needShift.toArray()) : needShift.getFirst()))).withStyle(DARK_GRAY));

        return result;
    }

    private void drawInputBox(GuiGraphics graphics, int x, int y, int width) {
        UIRenderHelper.drawStretched(graphics, x, y, width, 18, 0, AllGuiTextures.DATA_AREA);
        AllGuiTextures.DATA_AREA_START.render(graphics, x, y);
        AllGuiTextures.DATA_AREA_END.render(graphics, x + width - 2, y);
    }

    private void renderCounter(GuiGraphics graphics, int x, int y) {
        if (counterPosition == CounterPosition.HIDDEN) return;
        int selectedChars = labelBox.getHighlighted().length();
        String counter = (selectedChars > 0 ? "/" : "") + text.length();
        String sCounter = "" + selectedChars;
        int cW = font.width(counter), sW = font.width(sCounter), tW = cW + (selectedChars > 0 ? sW : 0);

        int visibleTextLength = font.width(font.substrByWidth(FormattedText.of(text), labelBox.getInnerWidth()));
        boolean labelOverflow = visibleTextLength >= 330 - tW;
        boolean lower = counterPosition == CounterPosition.SEPARATED || (counterPosition == CounterPosition.DYNAMIC && labelOverflow);
        int cX = x + 347 - cW + (!lower ? 2 : 0), cY = y + 120 + (lower ? 19 : 0);

        /*graphics.drawString(font, (visibleTextLength + counter.length()) + "; labelOverflow = " + labelOverflow, cX - 100, cY - 50, 0xb8b8b8, true);*/

        if (lower) {
            RLE_COUNTER_R.render(graphics, x + 347, y + 136);
            UIRenderHelperAdditions.drawStretched(graphics, x + 347 - tW, y + 136, tW, 16, RLE_COUNTER_M, 512, 512);
            RLE_COUNTER_L.render(graphics, x + 347 - tW - 6, y + 136);
        }
        if (counterPosition != CounterPosition.INLINE || !labelOverflow) {
            graphics.drawString(font, counter, cX, cY, 0xb8b8b8, true);
            if (selectedChars > 0) graphics.drawString(font, sCounter, cX - sW, cY, 0x7474ff, true);
        }
    }

    private void renderPreviewStuff(GuiGraphics graphics, int x, int y) {
        if (!enableOutputLinePreview) return;

        int ix = x + 173;
        int ibel = previewInputBox != null && previewInputBox.isFocused() ? 166 : previewInputBox != null && previewInputBox.getValue().isEmpty()
                ? font.width(prInputExample) / 2 - 4 : Math.clamp(font.width(previewInput) / 2 - 4, 0, 166); // Input backplate extension length

        RLE_PREVIEW_INPUT_FIELD_LE.render(graphics, ix - ibel - 3, y);
        UIRenderHelperAdditions.drawStretched(graphics, ix - ibel, y, ibel, 30, RLE_PREVIEW_INPUT_FIELD_L, 512, 512);
        RLE_PREVIEW_INPUT_FIELD_M.render(graphics, ix, y);
        UIRenderHelperAdditions.drawStretched(graphics, ix + 14, y, ibel, 30, RLE_PREVIEW_INPUT_FIELD_R, 512, 512);
        RLE_PREVIEW_INPUT_FIELD_RE.render(graphics, ix + 14 + ibel, y);

        if (previewInputBox != null && !previewInputBox.isFocused()) {
            boolean hint = previewInputBox.getValue().isEmpty();
            Component t = hint ? prInputExample : Component.literal(font.plainSubstrByWidth(previewInput, 348));
            if (hint) t = t.copy().withStyle(ITALIC);
            int c = hint ? 0xCDBCA8 : 0x714A40;
            if (!hint || enableOutputLinePreviewFieldHints)
                graphics.drawString(font, t, ix + 7 - (font.width(t) / 2), y + 11, c, false);
        }

        RLE_PREVIEW_OUTPUT_FIELD.render(graphics, x, y + 30);
        if (previewOutput != null && !previewInput.isEmpty()) {
            int w = font.width(previewOutput);
            if (w > 330) ScrollingTruncatedString.draw(graphics, font, previewOutput,
                    x + 13, y + 45, 342, false, previewOutputStringLastStateChangeMillis);
            else graphics.drawString(font, previewOutput, x + 14, y + 44, 0xFFFFFF, true);
        } else if (enableOutputLinePreviewFieldHints) graphics.drawString(font,
                prOutputExample.copy().withStyle(ITALIC), x + 14, y + 44, 0xA3A3A3, false);
    }

    public void createNewPlaceholder() {
        if (placeholders.size() >= placeholderTabsLimit) return;

        int cursor = labelBox.getCursorPosition(), highlight = ((EditBoxAccessor) labelBox).createidlx$getHighlightPos();
        List<Integer> placeholdersBeforeCursor = placeholders.sequencedKeySet().stream().filter(si -> si < cursor).toList();

        if (!placeholdersBeforeCursor.isEmpty() && cursor == highlight) {
            int closestPlaceholderIndex = placeholdersBeforeCursor.getLast();
            int placeholderEndIndex = closestPlaceholderIndex + placeholders.get(closestPlaceholderIndex).length();
            int finalIndex = Math.max(placeholderEndIndex, cursor);
            labelBox.setCursorPosition(finalIndex);
            labelBox.setHighlightPos(finalIndex);
        }

        clearGroupCaches(true, true);
        labelBox.insertText(dollar.getString());
    }

    private void autoselectNewestPlaceholder() {
        if (text.equals(cachedText) || Math.min(placeholders.size(), placeholderTabsLimit) <= cachedPlaceholdersAmount || cachedPlaceholdersAmount == -1) return;

        int i, tsi = 0;
        for (int c = 0; c < text.length(); c++) {
            if (c >= cachedText.length() || text.charAt(c) != cachedText.charAt(c)) {
                tsi = c;
                break;
            }
        }
        final int si = tsi;
        i = new LinkedList<>(placeholders.keySet())
                .indexOf(placeholders.keySet().stream().filter(i1 -> i1 == si).findAny()
                        .orElse(Math.min(placeholders.size(), placeholderTabsLimit) - 1));
        if (i > 0 && placeholderTabButtons.get(i).getPlaceholder().isTrimming()) i--;
        if (i != -1) selectPlaceholder(false, i, placeholderTabButtons.get(i).getPlaceholder());
    }

    public void selectPlaceholder(boolean manual, int index, Placeholder placeholder) {
        if (index > -1) {
            if (index != selectedPlaceholderIndex) {
                clearGroupCaches(true, true);
                if (placeholder.properties().leftGroup().operation() == CaptureGroupOperation.NONE) leftGroupScrollInputLabelCache = plValueNone.copy();
                if (placeholder.properties().rightGroup().operation() == CaptureGroupOperation.NONE) rightGroupScrollInputLabelCache = plValueNone.copy();
            }

            selectedPlaceholderIndex = index;
            selectedPlaceholder = placeholder.copy();
        }
        for (RLEPlaceholderTabButton button : placeholderTabButtons) button.setSelected(index == button.getIndex());
        labelBox.setSelectedPlaceholderIndex(index);
        labelBox.setSelectedPlaceholderDisplayMarks(toStringIndex(index), placeholder.length(),
                !manual ? labelBox.getCursorPosition() : -1,
                AllKeys.shiftDown() && (resetCaptureGroupsButton == null || !resetCaptureGroupsButton.isHovered()));

        buildPlaceholderConfig(index);
        refreshPreviewOutput();
        refreshTooltipsLazily();
    }

    private void refreshPlaceholders() {
        placeholders = AttachedLabelProcessingUtils.mapPlaceholders(text);
    }

    private void clearGroupCaches(boolean v, boolean r) {
        if (v) {
            leftGroupCache.clear();
            rightGroupCache.clear();
            leftGroupScrollInputLabelCache = plValueNone.copy();
            rightGroupScrollInputLabelCache = plValueNone.copy();
        }
        if (r) {
            leftGroupRoundingLabelCache = plRoundingNone.copy();
            rightGroupRoundingLabelCache = plRoundingNone.copy();
        }
    }

    private int toStringIndex(int placeholderIndex) {
        return placeholderIndex != -1 ? placeholders.keySet().stream().toList().get(placeholderIndex) : 0;
    }

    private int toPlaceholderIndex(int stringIndex) {
        return placeholders.keySet().stream().toList().indexOf(stringIndex);
    }

    private int calculatePlaceholderButtonWidth(boolean gap) {
        return (int) ((float) PLACEHOLDER_TABS_SPACE / Math.min(placeholders.size(), placeholderTabsLimit)) - (gap ? 0 : 2);
    }

    private int calculatePlaceholderButtonLeftGap() {
        return calculatePlaceholderButtonGaps() / 2;
    }

    private int calculatePlaceholderButtonGaps() {
        return (int) ((float) PLACEHOLDER_TABS_SPACE - (calculatePlaceholderButtonWidth(true) * Math.min(placeholders.size(), placeholderTabsLimit)));
    }

    private LinkedList<Integer> calculatePlaceholderButtonWidths() {
        int spare = PLACEHOLDER_TABS_SPACE - (int) ((float) PLACEHOLDER_TABS_SPACE
                / Math.min(placeholders.size(), placeholderTabsLimit)) * Math.min(placeholders.size(), placeholderTabsLimit);
        ArrayList<Placeholder> sorted = placeholders.values().stream()
                .sorted(Comparator.comparingInt(Placeholder::length).reversed())
                .limit(spare).collect(Collectors.toCollection(ArrayList::new));

        LinkedList<Integer> widths = new LinkedList<>();
        for (Placeholder placeholder : placeholders.values()) {
            int width = calculatePlaceholderButtonWidth(false);
            if (sorted.contains(placeholder)) {
                width++;
                sorted.remove(placeholder);
            }
            widths.add(width);
        }
        return widths;
    }

    public void resetPlaceholderProperties(int i, Placeholder oldPlaceholder) {
        boolean resetValues = !resetButtonHoldShiftToResetValues || AllKeys.shiftDown();
        boolean resetRoundings = !resetButtonHoldShiftToResetRoundings || AllKeys.shiftDown();
        boolean resetOperations = !resetButtonHoldShiftToResetOperations || AllKeys.shiftDown();

        Placeholder newPlaceholder = oldPlaceholder.copy();
        CaptureGroup olg = oldPlaceholder.properties().leftGroup().copy(), org = oldPlaceholder.properties().rightGroup().copy();

        if (resetValues) {
            newPlaceholder.properties().setLeftGroup(defaultCG.copy().withOperation((!resetOperations ? olg : defaultCG).operation()));
            newPlaceholder.properties().setRightGroup(defaultCG.copy().withOperation((!resetOperations ? org : defaultCG).operation()));
            if (!resetRoundings) {
                newPlaceholder.properties().leftGroup().setRounding(olg.rounding());
                newPlaceholder.properties().rightGroup().setRounding(org.rounding());
            }

            clearGroupCaches(true, resetRoundings);
            leftGroupScrollInputLabelCache = plValueNone.copy();
            rightGroupScrollInputLabelCache = plValueNone.copy();
        }

        if (resetRoundings) {
            newPlaceholder.properties().leftGroup().setRounding(defaultCG.rounding());
            newPlaceholder.properties().rightGroup().setRounding(defaultCG.rounding());

            clearGroupCaches(resetValues, true);
        }

        if (resetOperations) {
            if (!resetValues || !resetRoundings) {
                cacheCaptureGroupData(resetValues, resetRoundings, oldPlaceholder.properties().leftGroup(), leftGroupCache, true);
                cacheCaptureGroupData(resetValues, resetRoundings, oldPlaceholder.properties().rightGroup(), rightGroupCache, false);
            }

            newPlaceholder.properties().leftGroup().setOperation(defaultCG.operation());
            newPlaceholder.properties().setMiddleGroupOperation(defaultCG.operation());
            newPlaceholder.properties().rightGroup().setOperation(defaultCG.operation());
        }

        newPlaceholder.reconstruct();
        onPlaceholderUpdate(i, oldPlaceholder, newPlaceholder);
    }

    public void togglePlaceholderType(int i, Placeholder oldPlaceholder) {
        PlaceholderType newType = oldPlaceholder.conditional(oldPlaceholder.isStandard());
        Placeholder newPlaceholder = oldPlaceholder.copy().withType(newType);
        onPlaceholderUpdate(i, oldPlaceholder, newPlaceholder);
    }

    public void togglePlaceholderFlag(int i, Placeholder oldPlaceholder, int flagIndex) {
        PlaceholderFlags newFlags = oldPlaceholder.flags().copy();
        switch (flagIndex) {
            case 0 -> newFlags.setEscaped(!newFlags.isEscaped());
            case 1 -> newFlags.setReversed(!newFlags.isReversed());
            case 2 -> newFlags.setBifurcatable(!newFlags.isBifurcatable());
            default -> {}
        }
        onPlaceholderUpdate(i, oldPlaceholder, oldPlaceholder.copy().withFlags(newFlags));
    }

    public void selectCaptureGroupOperation(int i, Placeholder oldPlaceholder, int cgi, int oi) {
        CaptureGroupOperation newOperation = CaptureGroupOperation.values()[oi];
        Placeholder newPlaceholder = oldPlaceholder.copy();
        PlaceholderProperties properties = newPlaceholder.properties();

        if (cgi == 1) properties.withMiddleGroupOperation(newOperation);
        else {
            boolean left = cgi == 0;
            CaptureGroup group = left ? properties.leftGroup() : properties.rightGroup();
            LinkedHashMap<CaptureGroupValueType, Number> cachedV = left ? leftGroupCache : rightGroupCache;
            CaptureGroupOperation oldOperation = group.operation();

            if (newOperation == CaptureGroupOperation.NONE && oldOperation != CaptureGroupOperation.NONE)
                cacheCaptureGroupData(true, true, group, cachedV, left);
            else if (oldOperation == CaptureGroupOperation.NONE && newOperation != CaptureGroupOperation.NONE)
                pullCachedCaptureGroupData(group, cachedV, left);

            group.withOperation(newOperation);
        }

        if (oldPlaceholder.type() == TRIM_ALT && newOperation == CaptureGroupOperation.NONE) {
            cacheCaptureGroupData(true, true, properties.leftGroup(), leftGroupCache, true);
            cacheCaptureGroupData(true, true, properties.rightGroup(), rightGroupCache, false);

            properties.leftGroup().setOperation(CaptureGroupOperation.NONE);
            properties.setMiddleGroupOperation(CaptureGroupOperation.NONE);
            properties.rightGroup().setOperation(CaptureGroupOperation.NONE);
        } else if (oldPlaceholder.type() == BRACKETS && newOperation != CaptureGroupOperation.NONE) {
            pullCachedCaptureGroupData(properties.leftGroup(), leftGroupCache, true);
            pullCachedCaptureGroupData(properties.rightGroup(), rightGroupCache, false);

            properties.leftGroup().setOperation(CaptureGroupOperation.PRESERVE);
            properties.setMiddleGroupOperation(CaptureGroupOperation.PRESERVE);
            properties.rightGroup().setOperation(CaptureGroupOperation.PRESERVE);
        }

        newPlaceholder.reconstruct();
        onPlaceholderUpdate(i, oldPlaceholder, newPlaceholder);
    }

    private void cacheCaptureGroupData(boolean v, boolean r, CaptureGroup group, LinkedHashMap<CaptureGroupValueType, Number> cachedV, boolean left) {
        if (v) {
            cachedV.remove(group.valueType());
            cachedV.put(group.valueType(), group.value());
        }
        if (r) {
            if (left) leftGroupRoundingCache = group.rounding().ordinal();
            else rightGroupRoundingCache = group.rounding().ordinal();
        }
    }

    private void pullCachedCaptureGroupData(CaptureGroup group, LinkedHashMap<CaptureGroupValueType, Number> cachedV, boolean left) {
        CaptureGroupValueType cvt = !cachedV.isEmpty() ? cachedV.sequencedKeySet().getLast() : CaptureGroupValueType.CHARS;
        Number cv = !cachedV.isEmpty() ? cachedV.sequencedValues().getLast() : RLECaptureGroupScrollInput.NEW_INTEGER;
        int r = left ? leftGroupRoundingCache : rightGroupRoundingCache;
        group.withValueType(cvt).withValue(cv).withRounding(CaptureGroupRounding.values()[r]);
    }

    private void refreshPreviewOutput() {
        previewOutput = AttachedLabelProcessingUtils.breakDownAndAssembleLabelAsColoredComponent(text, previewInput,
                highlightProcessedInfoPartsInPreview, underlineSelectedPlaceholderInPreview, selectedPlaceholderIndex);
        previewOutputStringLastStateChangeMillis = Util.getMillis();
    }

    private void onPreviewInputUpdate(String input) {
        previewInput = input;
        refreshPreviewOutput();
        refreshTooltipsLazily();
    }

    public void onPlaceholderUpdate(int i, Placeholder oldPlaceholder, Placeholder newPlaceholder) {
        if (oldPlaceholder.equals(newPlaceholder)) return;

        selectedPlaceholder = newPlaceholder;
        String firstHalf = text.substring(0, i);
        String secondHalf = text.substring(Math.min(i + oldPlaceholder.length(), text.length()));

        onLabelUpdate(firstHalf + newPlaceholder.getString() + secondHalf);
    }

    public void onLabelUpdate(String newText) {
        onLabelUpdate(newText, false);
    }

    public void onLabelUpdate(String newText, boolean forceUpdate) {
        if (!forceUpdate && Objects.equals(newText, text)) return;
        text = newText;
        int cursorPos = labelBox.getCursorPosition();
        int highlightPos = ((EditBoxAccessor) labelBox).createidlx$getHighlightPos();
        labelBox.setValue(text);
        labelBox.setCursorPosition(cursorPos);
        labelBox.setHighlightPos(highlightPos);
        refreshPlaceholders();
        buildPlaceholderTabs(selectedPlaceholderIndex);
        autoselectNewestPlaceholder();
        cachedPlaceholdersAmount = Math.min(placeholders.size(), placeholderTabsLimit);
        cachedText = text;
        refreshPreviewOutput();
        refreshTooltipsLazily();
    }

    public void onConfirm() {
        text = labelBox.getValue();
        close(text);
    }

    public void onReset() {
        text = oldText;
        close(text);
    }

    private void close(String text) {
        if (onConfirm != null) onConfirm.accept(text);
        ScreenOpener.open(initiatorScreen);
    }

    @Override
    public void onClose() {
        if (saveLabelOnKeybindClosing) onConfirm();
        else onReset();
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        HashMap<? extends EditBox, List<? extends AbstractWidget>> boxesAndExceptions = new HashMap<>() {{
                    put(labelBox, List.of(newPlaceholderTabButton));
                    put(previewInputBox, List.of());
        }};  // value is the list of widgets, using which will keep the key box focused
        // TODO: somehow fix y offsets of input boxes

        for (EditBox box : boxesAndExceptions.keySet().stream().filter(Objects::nonNull).filter(EditBox::isFocused).toList()) {
            boolean result = box.mouseClicked(mouseX, mouseY, button);
            if (box.isHovered() || result) return result;
            if (boxesAndExceptions.get(box).stream().filter(Objects::nonNull).noneMatch(AbstractWidget::isHovered)) {
                box.setHighlightPos(box.getCursorPosition());
                box.setFocused(false);
            }
        }

        return super.mouseClicked(mouseX, mouseY, button);
    }

    public enum CounterPosition { INLINE, SEPARATED, DYNAMIC, HIDDEN }
    public enum TabWidthDistributionMode { EVEN, UNEVEN }

    private MutableComponent translateLocal(String key, Object... args) {
        return translate("gui.rich_label_editor." + key, args);
    }
}
