package dev.santi514.packetviewer.client.screen.packet.info.list.entry;

import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.GuiListExtended;
import net.minecraft.client.resources.I18n;

public class PacketInfoEmptyFieldEntry implements GuiListExtended.IGuiListEntry {

    private final FontRenderer fontRenderer;
    private final String message;

    public PacketInfoEmptyFieldEntry(FontRenderer fontRenderer) {
        this.fontRenderer = fontRenderer;
        this.message = I18n.format("packetInfo.entryList.noFields");
    }

    @Override
    public void setSelected(int i, int j, int k) {}

    @Override
    public void drawEntry(int slotIndex, int x, int y, int listWidth, int slotHeight, int mouseX, int mouseY, boolean isSelected) {
        this.fontRenderer.drawStringWithShadow(this.message, x + 8, y + 5, 0xFF666666);
    }

    @Override
    public boolean mousePressed(int slotIndex, int i, int j, int k, int l, int m) {
        return false;
    }

    @Override
    public void mouseReleased(int slotIndex, int x, int y, int mouseEvent, int relativeX, int relativeY) {}

}
