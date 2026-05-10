package dev.santi514.packetviewer.client.screen.packet.info.list.entry;

import dev.santi514.packetviewer.client.screen.packet.info.PacketInfoScreen;
import dev.santi514.packetviewer.client.screen.util.ObjectUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.GuiListExtended;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.resources.I18n;
import net.minecraft.util.ResourceLocation;

import javax.annotation.Nullable;

public class PacketInfoFieldEntry implements GuiListExtended.IGuiListEntry {

    private static final long COPIED_LABEL_TIME_MS = 1500;

    private final PacketInfoScreen screen;
    private final FontRenderer fontRenderer;
    private final String key;
    private final String value;
    private final String tooltipValue;
    private final String empty = I18n.format("packetInfo.entryList.empty");
    private final String copied = I18n.format("packetInfo.entryList.copied");
    private boolean isValueHovered = false;
    private long copiedAt = -1;

    public PacketInfoFieldEntry(PacketInfoScreen screen, String key, Object value) {
        this.screen = screen;
        this.fontRenderer = screen.mc.fontRendererObj;
        this.key = key;
        this.value = stringifyValue(value);
        this.tooltipValue = createTooltipValue(value);
    }

    public static String stringifyValue(Object value) {
        if (value == null) return null;
        if (ObjectUtil.isPrimitiveOrWrapper(value)) {
            return value.toString();
        }
        if (ObjectUtil.isPrimitiveOrWrapperArray(value)) {
            return ObjectUtil.stringifyArray(value);
        }
        return value.getClass().getSimpleName();
    }

    @Nullable
    public static String createTooltipValue(Object value) {
        if (value == null || ObjectUtil.isPrimitiveOrWrapper(value) || ObjectUtil.isPrimitiveOrWrapperArray(value)) return null;
        return null;
    }

    @Override
    public void setSelected(int i, int j, int k) {
    }

    @Override
    public void drawEntry(int slotIndex, int x, int y, int listWidth, int slotHeight, int mouseX, int mouseY, boolean isSelected) {
        final String keyFormatted = this.key + ": ";
        final int keyWidth = this.fontRenderer.getStringWidth(keyFormatted);
        final int valueMaxWidth = listWidth - keyWidth - 16;

        this.fontRenderer.drawStringWithShadow(keyFormatted, x + 8, y + 5, 0xFFAAAAAA);
        if (this.value == null) {
            this.fontRenderer.drawStringWithShadow(
                this.empty,
                x + 8 + keyWidth, y + 5, 7368816
            );
        } else {
            final String trimmed = this.fontRenderer.trimStringToWidth(this.value, valueMaxWidth);
            final int valueWidth = this.fontRenderer.getStringWidth(trimmed);
            this.isValueHovered = mouseX >= x + 8 + keyWidth && mouseX <= x + 8 + keyWidth + valueWidth && mouseY >= y + 5 && mouseY <= y + 12;
            this.fontRenderer.drawStringWithShadow(
                trimmed,
                x + 8 + keyWidth, y + 5, isValueHovered ? 0x808080 : 0xFFFFFF
            );

            if (this.copiedAt >= 0) {
                final long elapsed = System.currentTimeMillis() - this.copiedAt;
                if (elapsed > COPIED_LABEL_TIME_MS) {
                    this.hideCopiedMessage();
                } else {
                    GlStateManager.pushMatrix();
                    GlStateManager.translate(x + 8 + keyWidth, y + 14, 0);
                    GlStateManager.scale(0.8f, 0.8f, 1.0f);
                    this.fontRenderer.drawStringWithShadow(this.copied, 0, 0, 0x55FF55);
                    GlStateManager.popMatrix();
                }
            }
        }
    }

    @Override
    public boolean mousePressed(int slotIndex, int i, int j, int k, int l, int m) {
        return false;
    }

    @Override
    public void mouseReleased(int slotIndex, int x, int y, int mouseEvent, int relativeX, int relativeY) {
    }

    public void copyToClipboard() {
        if (this.isValueHovered) {
            Minecraft.getMinecraft().getSoundHandler().playSound(PositionedSoundRecord.create(new ResourceLocation("gui.button.press"), 1.0F));
            GuiScreen.setClipboardString(this.tooltipValue != null ? this.tooltipValue : this.value);
            this.copiedAt = System.currentTimeMillis();
        }
    }

    public void hideCopiedMessage() {
        this.copiedAt = -1;
    }

}