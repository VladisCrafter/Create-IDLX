package com.vladiscrafter.createidlx.util.widget.rle;

import com.vladiscrafter.createidlx.CreateIDLX;
import com.vladiscrafter.createidlx.config.CIDLXConfigs;
import com.vladiscrafter.createidlx.foundation.gui.CreateIDLXGuiTextures;
import com.vladiscrafter.createidlx.util.attachedLabel.AttachedLabelPart;
import com.vladiscrafter.createidlx.util.gui.PlaceholderColoringUtils;
import com.vladiscrafter.createidlx.util.gui.UIRenderHelperAdditions;
import net.createmod.catnip.gui.TextureSheetSegment;
import net.createmod.catnip.gui.element.ScreenElement;
import net.createmod.catnip.gui.widget.AbstractSimiWidget;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.sounds.SoundEvents;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.function.Consumer;

@SuppressWarnings({"UnusedReturnValue", "unused", "unchecked", "RedundantSuppression"})
public class RLEPlaceholderTabButton extends AbstractSimiWidget {
    protected int index;
    protected AttachedLabelPart.Placeholder placeholder;
    protected boolean selected;
    protected Runnable onRightClick, onMiddleClick;

    protected Consumer<SimpleSoundInstance> playSound;
    protected SimpleSoundInstance denyingSound;

    final boolean displayFullPlaceholdersInTabHeaders = CIDLXConfigs.client.rleTabsDisplayFullPlaceholdersInTabHeaders.get();
    final boolean deletePlaceholderWithRightClick = CIDLXConfigs.client.rleTabsDeletePlaceholderWithRightClick.get();
    final boolean duplicatePlaceholderWithMiddleClick = CIDLXConfigs.client.rleTabsDuplicatePlaceholderWithMiddleClick.get();
    final boolean colorHeaderOutlines = CIDLXConfigs.client.rleTabsColorHeaderOutlines.get();

    public RLEPlaceholderTabButton(int x, int y, int width, int index, AttachedLabelPart.Placeholder placeholder) {
        super(x, y, width, 13);
        this.index = index;
        this.placeholder = placeholder;
        this.selected = false;
        this.onRightClick = () -> {};
        this.onMiddleClick = () -> {};

        this.playSound = (sound) -> Minecraft.getInstance().getSoundManager().play(sound);
        this.denyingSound = SimpleSoundInstance.forUI(SoundEvents.NOTE_BLOCK_BASS.value(), 0.5F, 1F);
    }

    public void setIndex(int index) {
        this.index = index;
    }

    public int getIndex() {
        return index;
    }

    public AttachedLabelPart.Placeholder getPlaceholder() {
        return placeholder;
    }

    public void setPlaceholder(AttachedLabelPart.Placeholder placeholder) {
        this.placeholder = placeholder;
    }

    public RLEPlaceholderTabButton withSecondaryCallback(Runnable cb) {
        this.onRightClick = cb;
        return this;
    }

    public RLEPlaceholderTabButton withTertiaryCallback(Runnable cb) {
        this.onMiddleClick = cb;
        return this;
    }

    public boolean isSelected() {
        return selected;
    }

    public void setSelected(boolean selected) {
        this.selected = selected;
        this.setFocused(selected);
    }

    @Override
    public void setFocused(boolean focused) {
        super.setFocused(focused || selected);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if ((button > 2) || !visible || !active || !isMouseOver(mouseX, mouseY)) return false;

        switch (button) {
            case 0 -> {
                runCallback(mouseX, mouseY);
                playSound.accept(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
            }
            case 1 -> {
                if (onRightClick != null && deletePlaceholderWithRightClick) onRightClick.run();
                playSound.accept(deletePlaceholderWithRightClick
                        ? SimpleSoundInstance.forUI(SoundEvents.ITEM_PICKUP, 1.2F) : denyingSound);
            }
            case 2 -> {
                if (onMiddleClick != null && duplicatePlaceholderWithMiddleClick) onMiddleClick.run();
                playSound.accept(duplicatePlaceholderWithMiddleClick
                        ? SimpleSoundInstance.forUI(SoundEvents.EXPERIENCE_ORB_PICKUP, 1.6F) : denyingSound);
            }
        }
        return true;
    }

    @Override
    public void doRender(@NotNull GuiGraphics graphics, int mouseX, int mouseY, float partialTicks) {
        if (visible) {
            isHovered = isMouseOver(mouseX, mouseY);
            ScreenElement lTex = isHoveredOrFocused() ? CreateIDLXGuiTextures.RLE_TAB_ACTIVE_L : CreateIDLXGuiTextures.RLE_TAB_INACTIVE_L;
            TextureSheetSegment mTex = isHoveredOrFocused() ? CreateIDLXGuiTextures.RLE_TAB_ACTIVE_M : CreateIDLXGuiTextures.RLE_TAB_INACTIVE_M;
            ScreenElement rTex = isHoveredOrFocused() ? CreateIDLXGuiTextures.RLE_TAB_ACTIVE_R : CreateIDLXGuiTextures.RLE_TAB_INACTIVE_R;

            lTex.render(graphics, getX(), getY());
            UIRenderHelperAdditions.drawStretched(graphics, getX() + 1, getY(), getWidth() - 2, getHeight(), mTex, 512, 512);
            rTex.render(graphics, getX() + getWidth() - 1, getY());
            if (colorHeaderOutlines && !selected && PlaceholderColoringUtils.getHighlightColor(placeholder) != 0x00FFFFFF) {
                graphics.fill(getX(), getY(), getX() + getWidth(), getY() + getHeight(),
                        (PlaceholderColoringUtils.getHighlightColor(placeholder) & 0x00FFFFFF) | (0xA6 << 24));
                graphics.fill(getX() + 1, getY() + 1, getX() + getWidth() - 1, getY() + getHeight() - 1,
                        0xFF8B8B8B);
            }

            Font font = Minecraft.getInstance().font;
            MutableComponent indexText = CreateIDLX.translate("gui.rich_label_editor.tab_button_header", index + 1);
            MutableComponent text = displayFullPlaceholdersInTabHeaders && font.width(placeholder.getString()) + 2 <= getWidth()
                    ? Component.literal(placeholder.getString())
                     : font.width(indexText) + 2 <= getWidth() ? indexText : Component.literal("" + (index + 1));
            graphics.drawString(font, text, getX() + (int) ((float) getWidth() / 2) - (font.width(text) / 2),
                    getY() + 3, isHoveredOrFocused() ? 0x4F4F4F : 0x424242, false);
        }
    }
}
