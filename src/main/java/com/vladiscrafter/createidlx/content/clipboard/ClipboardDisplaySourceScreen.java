package com.vladiscrafter.createidlx.content.clipboard;

import com.simibubi.create.AllBlocks;
import com.simibubi.create.AllDataComponents;
import com.simibubi.create.AllKeys;
import com.simibubi.create.api.behaviour.display.DisplayTarget;
import com.simibubi.create.content.equipment.clipboard.ClipboardContent;
import com.simibubi.create.content.equipment.clipboard.ClipboardOverrides.ClipboardType;
import com.simibubi.create.content.redstone.displayLink.DisplayLinkBlockEntity;
import com.simibubi.create.content.redstone.displayLink.DisplayLinkScreen;
import com.simibubi.create.foundation.gui.AllIcons;
import com.simibubi.create.foundation.utility.CreateLang;
import com.simibubi.create.infrastructure.config.AllConfigs;
import com.vladiscrafter.createidlx.CreateIDLX;
import com.vladiscrafter.createidlx.config.CIDLXConfigs;
import com.vladiscrafter.createidlx.foundation.gui.CreateIDLXGuiTextures;
import com.vladiscrafter.createidlx.foundation.gui.CreateIDLXIcons;
import com.vladiscrafter.createidlx.util.bridge.DisplayLinkVisualizationConfigHolder;
import com.vladiscrafter.createidlx.util.gui.CreateIDLXGuiTooltipBuffer;
import com.vladiscrafter.createidlx.util.widget.InBoundsSelectionScrollInput;
import net.createmod.catnip.gui.AbstractSimiScreen;
import com.simibubi.create.foundation.gui.widget.IconButton;
import net.createmod.catnip.gui.ScreenOpener;
import net.createmod.catnip.gui.element.GuiGameElement;
import net.createmod.catnip.gui.widget.AbstractSimiWidget;
import net.createmod.catnip.gui.widget.ElementWidget;
import net.createmod.catnip.platform.CatnipServices;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

import static com.vladiscrafter.createidlx.content.clipboard.ClipboardDisplaySourceScreen.UnavailabilityReason.*;

@SuppressWarnings("DataFlowIssue")
public class ClipboardDisplaySourceScreen extends AbstractSimiScreen {

    private final DisplayLinkBlockEntity displayLink;
    private final boolean paste;
    private final @Nullable CompoundTag clipboardSnapshot;

    BlockState sourceState;
    BlockState targetState;

    private boolean labelAvailable = true, configAvailable = true, targetAvailable = true, visualizationAvailable = true;
    private boolean labelEnabled = true;
    private boolean includeLabel = true, includeConfig = true, includeTarget = true, includeVisualization = true;

    private UnavailabilityReason labelUnavailabilityReason, configUnavailabilityReason, targetUnavailabilityReason, visualizationUnavailabilityReason;

    private final CreateIDLXGuiTextures background;

    protected AbstractSimiWidget sourceWidget;
    protected InBoundsSelectionScrollInput sourceTypeSelector;
    protected AbstractSimiWidget clipboardWidget;
    protected IconButton labelButton, configButton, targetButton, visualizationButton;
    protected IconButton confirmButton;

    boolean isEmptyAttachedLabelDeselected = CIDLXConfigs.client.deselectEmptyAttachedLabel.get();

    public ClipboardDisplaySourceScreen(DisplayLinkBlockEntity displayLink, boolean paste,
                                        @Nullable CompoundTag clipboardSnapshot) {
        this.displayLink = displayLink;
        this.paste = paste;
        this.background = !paste ? CreateIDLXGuiTextures.CLIPBOARD_DISPLAY_SOURCE_C : CreateIDLXGuiTextures.CLIPBOARD_DISPLAY_SOURCE_P;
        this.clipboardSnapshot = clipboardSnapshot;
    }

    @Override
    protected void init() {
        setWindowSize(background.getWidth(), background.getHeight());
        super.init();
        clearWidgets();

        int x = guiLeft;
        int y = guiTop;

        checkOptionsAvailability();

        labelButton = new IconButton(x + (!paste ? 29 : 87), y + (!paste ? 64 : 25), CreateIDLXIcons.labelIcon);
        configButton = new IconButton(x + (!paste ? 67 : 125), y + (!paste ? 64 : 25), CreateIDLXIcons.configIcon);
        targetButton = new IconButton(x + (!paste ? 105 : 163), y + (!paste ? 64 : 25), CreateIDLXIcons.targetIcon);
        visualizationButton = new IconButton(x + (!paste ? 143 : 201), y + (!paste ? 64 : 25), CreateIDLXIcons.visualizationIcon); // TODO: icon

        labelButton.setToolTip(translateLocalBin("label_button")
                .withStyle(s -> s.withColor(0x5391E1)));
        configButton.setToolTip(translateLocalBin("config_button")
                .withStyle(s -> s.withColor(0x5391E1)));
        targetButton.setToolTip(translateLocalBin("target_button")
                .withStyle(s -> s.withColor(0x5391E1)));
        visualizationButton.setToolTip(translateLocalBin("visualization_button")
                .withStyle(s -> s.withColor(0x5391E1)));

        labelButton.active = labelAvailable;
        configButton.active = configAvailable;
        targetButton.active = targetAvailable;
        visualizationButton.active = visualizationAvailable;

        List<MutableComponent> labelButtonTooltipComponents = new ArrayList<>();
        List<MutableComponent> labelButtonTooltipComponentsDisabled;
        List<MutableComponent> configButtonTooltipComponents = new ArrayList<>();
        List<MutableComponent> targetButtonTooltipComponents = new ArrayList<>();
        List<MutableComponent> visualizationButtonTooltipComponents = new ArrayList<>();

        if (!labelAvailable) labelButtonTooltipComponents =
                translateLocalMultiline("label_button.unavailable." + labelUnavailabilityReason.toString().toLowerCase(), ChatFormatting.GRAY);
        labelButtonTooltipComponents.addFirst(translateLocal("button.unavailable").withStyle(s -> s.withColor(0xff5d6c)));

        labelButtonTooltipComponentsDisabled =
                translateLocalMultiline("label_button.disabled_reason.empty", ChatFormatting.GRAY);
        labelButtonTooltipComponentsDisabled.addFirst(translateLocal("button.disabled").withStyle(s -> s.withColor(0xe0b653)));

        labelButton.getToolTip().addAll(!labelAvailable ? labelButtonTooltipComponents
                        : labelEnabled ? translateLocalMultiline("label_button.tip", ChatFormatting.GRAY) : labelButtonTooltipComponentsDisabled);

        if (!configAvailable) configButtonTooltipComponents =
                translateLocalMultiline("config_button.unavailable." + configUnavailabilityReason.toString().toLowerCase(), ChatFormatting.GRAY);
        configButtonTooltipComponents.addFirst(translateLocal("button.unavailable").withStyle(s -> s.withColor(0xff5d6c)));

        configButton.getToolTip().addAll(!configAvailable ? configButtonTooltipComponents
                        : translateLocalMultiline("config_button.tip", ChatFormatting.GRAY));

        if (configUnavailabilityReason != null && configUnavailabilityReason == DIFFERENT_SOURCES) configButton.getToolTip().addAll(List.of(
                translateLocal("config_button.unavailable.different_sources.inheritor",
                        Component.literal(displayLink.activeSource.getName().getString())
                                .withStyle(s -> s.withColor(0xff5d6c))).withStyle(ChatFormatting.DARK_GRAY),
                translateLocal("config_button.unavailable.different_sources.origin",
                        Component.translatable(clipboardSnapshot.getCompound("DisplaySource").getString("SourceKey"))
                                .withStyle(s -> s.withColor(0xe0b653))).withStyle(ChatFormatting.DARK_GRAY)));

        if (!targetAvailable) targetButtonTooltipComponents =
                translateLocalMultiline("target_button.unavailable." + targetUnavailabilityReason.toString().toLowerCase(), ChatFormatting.GRAY);
        targetButtonTooltipComponents.addFirst(translateLocal("button.unavailable").withStyle(s -> s.withColor(0xff5d6c)));

        targetButton.getToolTip().addAll(!targetAvailable ? targetButtonTooltipComponents
                        : translateLocalMultiline("target_button.tip", ChatFormatting.GRAY));

        if (!visualizationAvailable) visualizationButtonTooltipComponents =
                translateLocalMultiline("visualization_button.unavailable." + visualizationUnavailabilityReason.toString().toLowerCase(), ChatFormatting.GRAY);
        visualizationButtonTooltipComponents.addFirst(translateLocal("button.unavailable").withStyle(s -> s.withColor(0xff5d6c)));

        visualizationButton.getToolTip().addAll(!visualizationAvailable ? visualizationButtonTooltipComponents
                : translateLocalMultiline("visualization_button.tip", ChatFormatting.GRAY));

        labelButton.withCallback(() -> includeLabel ^= true);
        configButton.withCallback(() -> includeConfig ^= true);
        targetButton.withCallback(() -> includeTarget ^= true);
        visualizationButton.withCallback(() -> includeVisualization ^= true);

        confirmButton = new IconButton(x + background.getWidth() - 33, y + background.getHeight() - 24, AllIcons.I_CONFIRM).withCallback(this::onClose);

        addRenderableWidget(labelButton);
        addRenderableWidget(configButton);
        addRenderableWidget(targetButton);
        addRenderableWidget(visualizationButton);
        addRenderableWidget(confirmButton);

        initGathererOptions();
    }

    private void checkOptionsAvailability() {
        if (paste && clipboardSnapshot == null) {
            includeLabel = includeConfig = includeTarget = includeVisualization = labelAvailable = configAvailable = targetAvailable = visualizationAvailable = false;
            labelUnavailabilityReason = configUnavailabilityReason = targetUnavailabilityReason = visualizationUnavailabilityReason = NOT_SAVED;
            return;
        }

        if (!displayLink.getSourceConfig().contains("Label")) {
            includeLabel = labelAvailable = false;
            labelUnavailabilityReason = !paste ? ORIGIN_LACKS : INHERITOR_LACKS;
        } else if (paste && !clipboardSnapshot.getCompound("DisplaySource").contains("AttachedLabel")) {
            includeLabel = labelAvailable = false;
            labelUnavailabilityReason = NOT_SAVED;
        } else if (isEmptyAttachedLabelDeselected && ((!paste && displayLink.getSourceConfig().getString("Label").isEmpty())
                || (paste && clipboardSnapshot.getCompound("DisplaySource").getString("AttachedLabel").isEmpty()))) {
            includeLabel = labelEnabled = false;
            labelAvailable = true;
        }

        CompoundTag sourceConfigUnfiltered = displayLink.getSourceConfig();
        CompoundTag sourceConfig = new CompoundTag();
        for (String setting : sourceConfigUnfiltered.getAllKeys()) {
            if (!setting.equals("Id") && !setting.equals("Label")) sourceConfig.put(setting, sourceConfigUnfiltered.get(setting).copy());
        }

        if (sourceConfig.isEmpty()) {
            includeConfig = configAvailable = false;
            configUnavailabilityReason = !paste ? ORIGIN_LACKS : INHERITOR_LACKS;
        } else if (paste && !clipboardSnapshot.getCompound("DisplaySource").contains("SourceConfig")) {
            includeConfig = configAvailable = false;
            configUnavailabilityReason = NOT_SAVED;
        } else if (paste && !clipboardSnapshot.getCompound("DisplaySource").getString("SourceId").equals(displayLink.getSourceConfig().getString("Id"))) {
            includeConfig = configAvailable = false;
            configUnavailabilityReason = DIFFERENT_SOURCES;
        }

        BlockPos targetPos = BlockPos.ZERO;
        if (clipboardSnapshot != null)
            targetPos = NbtUtils.readBlockPos(clipboardSnapshot.getCompound("DisplaySource"), "TargetPos").orElse(BlockPos.ZERO);

        if (!paste && displayLink.activeTarget == null) {
            includeTarget = targetAvailable = false;
            targetUnavailabilityReason = TARGET_INVALID;
        } else if (paste && !clipboardSnapshot.getCompound("DisplaySource").contains("TargetDim")) {
            includeTarget = targetAvailable = false;
            targetUnavailabilityReason = NOT_SAVED;
        } else if (paste && !clipboardSnapshot.getCompound("DisplaySource").getString("TargetDim")
                .equals(displayLink.getLevel().dimension().location().toString())) {
            includeTarget = targetAvailable = false;
            targetUnavailabilityReason = TARGET_WRONG_DIM;
        } else if (paste && !displayLink.getTargetPosition().closerThan(targetPos, AllConfigs.server().logistics.displayLinkRange.get())) {
            includeTarget = targetAvailable = false;
            targetUnavailabilityReason = TARGET_TOO_FAR;
        }

        CompoundTag visualizationSettings = ((DisplayLinkVisualizationConfigHolder) displayLink).createidlx$getVisualizationConfig();
        if (visualizationSettings.isEmpty()) {
            includeVisualization = visualizationAvailable = false;
            visualizationUnavailabilityReason = !paste ? ORIGIN_LACKS : INHERITOR_LACKS;
        } else if (paste && !clipboardSnapshot.getCompound("DisplaySource").contains("Visualization")) {
            includeVisualization = visualizationAvailable = false;
            visualizationUnavailabilityReason = NOT_SAVED;
        } else if (paste && visualizationSettings.getAllKeys().stream().anyMatch(e ->
                !clipboardSnapshot.getCompound("DisplaySource").getCompound("Visualization").getAllKeys().contains(e))) {
           includeVisualization = visualizationAvailable = false;
            visualizationUnavailabilityReason = INHERITOR_LACKS;
            // TODO: a different error (or rather just a warning) if the Inheritor DOES support SOME visualization settings,
            //  but none (or not all) of the copied ones specifically, similar to the 'Different Sources' one style-wise
        }
    }

    @Override
    public void tick() {
        super.tick();

        if (this.labelButton != null) labelButton.green = includeLabel;
        if (this.configButton != null) configButton.green = includeConfig;
        if (this.targetButton != null) targetButton.green = includeTarget;
        if (this.visualizationButton != null) visualizationButton.green = includeVisualization;

        renderClipboardVisual();

        if (sourceState != null && sourceState.getBlock() != minecraft.level.getBlockState(displayLink.getSourcePosition()).getBlock()
                || targetState != null && targetState.getBlock() != minecraft.level.getBlockState(displayLink.getTargetPosition()).getBlock())
            initGathererOptions();
    }

    private void initGathererOptions() {
        int x = guiLeft;
        int y = guiTop;

        removeWidget(sourceWidget);
        removeWidget(sourceTypeSelector);
        removeWidget(clipboardWidget);

        sourceWidget = new ElementWidget(x + (!paste ? 30 : 202), y + (!paste ? 26 : 65))
                .showingElement(GuiGameElement.of(AllBlocks.DISPLAY_LINK.asStack()))
                .withCallback((mX, mY) -> ScreenOpener.open(new DisplayLinkScreen(displayLink)));

        sourceWidget.getToolTip().addAll(List.of(
                translateLocalBin("display_link_icon").withStyle(s -> s.withColor(0x5391E1)),
                translateLocal("source_widgets.hint").withStyle(ChatFormatting.DARK_GRAY, ChatFormatting.ITALIC)
        ));

        Component displaySourceName = displayLink.activeSource != null ? displayLink.activeSource.getName() : translateLocal("display_source.invalid");

        sourceTypeSelector = (InBoundsSelectionScrollInput) new InBoundsSelectionScrollInput(
                guiLeft + (!paste ? 54 : 34), guiTop + (!paste ? 26 : 65), 161, 16, true, true)
                .forOptions(List.of(displaySourceName))
                .titled(translateLocalBin("display_source"))
                .setState(0);

        sourceTypeSelector.getToolTip().add(translateLocal("source_widgets.hint")
                .withStyle(ChatFormatting.DARK_GRAY, ChatFormatting.ITALIC));

        sourceTypeSelector.withCallback((mX, mY) -> ScreenOpener.open(new DisplayLinkScreen(displayLink)));

        addRenderableWidget(sourceWidget);
        addRenderableWidget(sourceTypeSelector);

        CreateIDLXGuiTooltipBuffer.registerWidget("SourceWidget", sourceWidget);
    }

    private void renderClipboardVisual() {
        if (clipboardWidget != null) removeWidget(clipboardWidget);

        String labelStr = !paste ? displayLink.getSourceConfig().getString("Label")
                : clipboardSnapshot != null ? clipboardSnapshot.getCompound("DisplaySource").getString("AttachedLabel") : "";

        CompoundTag sourceConfigUnfiltered =
                !paste ? displayLink.getSourceConfig() : clipboardSnapshot != null
                        ? clipboardSnapshot.getCompound("DisplaySource").getCompound("SourceConfig") : new CompoundTag();
        CompoundTag sourceConfig = new CompoundTag();
        for (String setting : sourceConfigUnfiltered.getAllKeys()) {
            if (!setting.equals("Id") && !setting.equals("Label")) sourceConfig.put(setting, sourceConfigUnfiltered.copy());
        }

        String targetDimStr = !paste
                ? displayLink.getLevel().dimension().location().toString()
                : clipboardSnapshot != null ? clipboardSnapshot.getCompound("DisplaySource").getString("TargetDim") : "";

        Component targetDim = translateLocal("clipboard_visual.contents.target.detailed.dimension." +
                (targetDimStr.equals("minecraft:overworld") ? "overworld"
                        : targetDimStr.equals("minecraft:the_nether") ? "nether"
                            : targetDimStr.equals("minecraft:the_end") ? "end"
                                : "unknown"), targetDimStr);

        DisplayTarget activeTarget = displayLink.activeTarget;
        BlockPos targetPos = BlockPos.ZERO;
        String targetBlockName = "createidlx.gui.clipboard_display_source.clipboard_visual.contents.target.detailed.block.unknown";
        int targetLine = 0;

        if (!paste) {
            targetPos = displayLink.getTargetPosition();
            targetBlockName = displayLink.getLevel().getBlockState(targetPos).getBlock().getDescriptionId();
            targetLine = displayLink.targetLine;
        }
        else if (clipboardSnapshot != null) {
            targetPos = NbtUtils.readBlockPos(clipboardSnapshot.getCompound("DisplaySource"), "TargetPos").orElse(BlockPos.ZERO);
            targetBlockName = clipboardSnapshot.getCompound("DisplaySource").getString("TargetBlockName");
            targetLine = clipboardSnapshot.getCompound("DisplaySource").getInt("TargetLine");
        }

        CompoundTag visualizationSettings = ((DisplayLinkVisualizationConfigHolder) displayLink).createidlx$getVisualizationConfig();

        ItemStack clipboard = AllBlocks.CLIPBOARD.asStack();
        if (!paste) clipboard.set(AllDataComponents.CLIPBOARD_CONTENT, ClipboardContent.EMPTY.setType(
                ((includeLabel && labelAvailable) || (includeConfig && configAvailable) || (includeTarget && targetAvailable) || (includeVisualization && visualizationAvailable))
                        ? ClipboardType.WRITTEN : ClipboardType.EMPTY));
        else clipboard.set(AllDataComponents.CLIPBOARD_CONTENT, ClipboardContent.EMPTY.setType(
                clipboardSnapshot != null ? ClipboardType.WRITTEN : ClipboardType.EMPTY));

        clipboardWidget = new ElementWidget(guiLeft + (!paste ? 195 : 37), guiTop + (!paste ? 65 : 26))
                .showingElement(GuiGameElement.of(clipboard));

        clipboardWidget.getToolTip().add(translateLocalBin("clipboard_visual.title").withStyle(s -> s.withColor(0x5391E1)));

        List<Component> components = new ArrayList<>();
        Component label, labelDetailed, config, configDetailed, target, targetDetailed, visualization, visualizationDetailed;
        int tooltipLines = 0;
        if (includeLabel) tooltipLines++;
        if (includeConfig) tooltipLines++;
        if (includeTarget) tooltipLines++;
        if (includeVisualization) tooltipLines++;

        if (tooltipLines == 0 && (!paste || clipboardSnapshot == null)) {
            clipboardWidget.getToolTip().add(translateLocal("clipboard_visual.contents.prefix.no_components").withStyle(ChatFormatting.DARK_GRAY));
            addRenderableWidget(clipboardWidget);
            return;
        }

        if (tooltipLines > 0 && ((labelAvailable && includeLabel) || (paste && (labelAvailable || clipboardSnapshot.getCompound("DisplaySource").contains("AttachedLabel"))))) {
            label = translateLocalBin("clipboard_visual.contents.prefix",
                    translateLocal("clipboard_visual.contents.label").withStyle(ChatFormatting.GRAY),
                    translateLocal("clipboard_visual.contents.postfix." + (tooltipLines == 1 ? "last_" : "") + "entry")
                            .withStyle(ChatFormatting.GRAY))
                    .withStyle(!paste ? ChatFormatting.GREEN : ChatFormatting.WHITE);

            labelDetailed = translateLocalBin("clipboard_visual.contents.prefix",
                    translateLocal("clipboard_visual.contents.label.detailed" + (labelStr.isEmpty() ? "_empty" : ""), labelStr).withStyle(ChatFormatting.GRAY),
                    translateLocal("clipboard_visual.contents.postfix." + (tooltipLines == 1 ? "last_" : "") + "entry")
                            .withStyle(ChatFormatting.GRAY))
                    .withStyle(!paste ? ChatFormatting.GREEN : ChatFormatting.WHITE);

            components.add(!AllKeys.shiftDown() ? label : labelDetailed);
            tooltipLines--;
        }

        if (tooltipLines > 0 && ((configAvailable && includeConfig) || (paste && (configAvailable || clipboardSnapshot.getCompound("DisplaySource").contains("SourceConfig"))))) {
            config = translateLocalBin("clipboard_visual.contents.prefix",
                    translateLocal("clipboard_visual.contents.config").withStyle(ChatFormatting.GRAY),
                    translateLocal("clipboard_visual.contents.postfix." + (tooltipLines == 1 ? "last_" : "") + "entry")
                            .withStyle(ChatFormatting.GRAY))
                    .withStyle(!paste ? ChatFormatting.GREEN : ChatFormatting.WHITE);

            configDetailed = translateLocalBin("clipboard_visual.contents.prefix",
                    translateLocal("clipboard_visual.contents.config.detailed." + (sourceConfig.size() == 1 ? "single" : (sourceConfig.size() <= 4 ? "plural" : "plural_alt")),
                            sourceConfig.size()).withStyle(ChatFormatting.GRAY),
                    translateLocal("clipboard_visual.contents.postfix." + (tooltipLines == 1 ? "last_" : "") + "entry")
                            .withStyle(ChatFormatting.GRAY))
                    .withStyle(!paste ? ChatFormatting.GREEN : ChatFormatting.WHITE);

            components.add(!AllKeys.shiftDown() ? config : configDetailed);
            tooltipLines--;
        }

        if (tooltipLines > 0 && ((targetAvailable && includeTarget) || (paste && (targetAvailable || clipboardSnapshot.getCompound("DisplaySource").contains("TargetDim"))))) {
            target = translateLocalBin("clipboard_visual.contents.prefix",
                    translateLocal("clipboard_visual.contents.target").withStyle(ChatFormatting.GRAY),
                    translateLocal("clipboard_visual.contents.postfix." + (tooltipLines == 1 ? "last_" : "") + "entry")
                            .withStyle(ChatFormatting.GRAY))
                    .withStyle(!paste ? ChatFormatting.GREEN : ChatFormatting.WHITE);

            targetDetailed = translateLocalBin("clipboard_visual.contents.prefix",
                    translateLocal("clipboard_visual.contents.target.detailed",
                            Component.translatableWithFallback(targetBlockName, translateLocal("clipboard_visual.contents.target.detailed.block.unknown").getString()),
                            targetPos.getX(), targetPos.getY(), targetPos.getZ(), targetDim,
                            (activeTarget != null ? (activeTarget.getLineOptionText(targetLine).getString().equals(CreateLang.translateDirect("display_target.single_line").getString())
                                    ? translateLocal("clipboard_visual.contents.target.detailed.line.single_line")
                                    : activeTarget.getLineOptionText(targetLine)) : "—")).withStyle(ChatFormatting.GRAY),
                    translateLocal("clipboard_visual.contents.postfix." + (tooltipLines == 1 ? "last_" : "") + "entry")
                            .withStyle(ChatFormatting.GRAY))
                    .withStyle(!paste ? ChatFormatting.GREEN : ChatFormatting.WHITE);

            components.add(!AllKeys.shiftDown() ? target : targetDetailed);
            tooltipLines--;
        }

        if (tooltipLines > 0 && ((visualizationAvailable && includeVisualization) || (paste && (visualizationAvailable || clipboardSnapshot.getCompound("DisplaySource").contains("Visualization"))))) {
            visualization = translateLocalBin("clipboard_visual.contents.prefix",
                    translateLocal("clipboard_visual.contents.visualization").withStyle(ChatFormatting.GRAY),
                    translateLocal("clipboard_visual.contents.postfix." + (tooltipLines == 1 ? "last_" : "") + "entry")
                            .withStyle(ChatFormatting.GRAY))
                    .withStyle(!paste ? ChatFormatting.GREEN : ChatFormatting.WHITE);

            visualizationDetailed = translateLocalBin("clipboard_visual.contents.prefix",
                    translateLocal("clipboard_visual.contents.visualization.detailed." + (visualizationSettings.size() == 1 ? "single" : (visualizationSettings.size() <= 4 ? "plural" : "plural_alt")),
                            visualizationSettings.size()).withStyle(ChatFormatting.GRAY),
                    translateLocal("clipboard_visual.contents.postfix." + (tooltipLines == 1 ? "last_" : "") + "entry")
                            .withStyle(ChatFormatting.GRAY))
                    .withStyle(!paste ? ChatFormatting.GREEN : ChatFormatting.WHITE);

            components.add(!AllKeys.shiftDown() ? visualization : visualizationDetailed);
        }

        if (!AllKeys.shiftDown()) components.addLast(translateLocal("clipboard_visual.contents.hint")
                .withStyle(ChatFormatting.DARK_GRAY).withStyle(ChatFormatting.ITALIC));

        clipboardWidget.getToolTip().addAll(components);
        addRenderableWidget(clipboardWidget);
    }

    @Override
    protected void renderWindow(@NotNull GuiGraphics graphics, int mouseX, int mouseY, float partialTicks) {
        int x = guiLeft;
        int y = guiTop;
        background.render(graphics, x, y);
        MutableComponent header = translateLocalBin("title");
        graphics.drawString(font, header, x + background.getWidth() / 2 - font.width(header) / 2, y + 4, 0x592424, false);
    }

    private MutableComponent translateLocalBin(String key, Object... args) {
        return translateLocal(key + (!paste ? ".copy" : ".paste"), args);
    }

    private MutableComponent translateLocal(String key, Object... args) {
        return CreateIDLX.translate("gui.clipboard_display_source." + key, args);
    }

    private List<MutableComponent> translateLocalMultiline(String key, ChatFormatting style, Object... args) {
        String raw = CreateIDLX.translate("gui.clipboard_display_source." + key, args).getString();
        String[] splitStr = raw.split(Pattern.quote("\n"));
        List<MutableComponent> split = new ArrayList<>(List.of());
        for (String string : splitStr) split.add(Component.literal(string).withStyle(style));
        return split;
    }

    @Override
    public void onClose() {
        CatnipServices.NETWORK.sendToServer(new ClipboardDisplaySourceConfigurationPacket(
                displayLink.getBlockPos(), paste, includeLabel, includeConfig, includeTarget, includeVisualization));
        super.onClose();
    }

    protected enum UnavailabilityReason { NOT_SAVED, ORIGIN_LACKS, INHERITOR_LACKS, DIFFERENT_SOURCES, TARGET_INVALID, TARGET_WRONG_DIM, TARGET_TOO_FAR }
}