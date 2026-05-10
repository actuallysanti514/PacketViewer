package dev.santi514.packetviewer.client.screen.packet.info.list.entry;

import dev.santi514.packetviewer.client.screen.packet.info.PacketInfoScreen;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiListExtended;
import net.minecraft.client.resources.I18n;

public class PacketInfoSectionHeaderEntry implements GuiListExtended.IGuiListEntry{

    private final PacketInfoScreen screen;
    private final FontRenderer fontRenderer;
    private final String title;

    public PacketInfoSectionHeaderEntry(PacketInfoScreen screen, FontRenderer fontRenderer) {
        this.screen = screen;
        this.fontRenderer = fontRenderer;
        this.title = I18n.format("packetInfo.entryList.title", this.screen.getPacketEntry().getPacket().getValues().size());
    }

    @Override
    public void setSelected(int i, int j, int k) {}

    @Override
    public void drawEntry(int slotIndex, int x, int y, int listWidth, int slotHeight, int mouseX, int mouseY, boolean isSelected) {
        this.screen.drawCenteredString(
            this.fontRenderer,
            this.title,
            this.screen.width / 2,
            y + 5,
            0xFFFFFF
        );
        Gui.drawRect(x - 10, y + slotHeight - 1, x + listWidth - 4, y + slotHeight, 0xFFFFFFFF);
    }

    @Override
    public boolean mousePressed(int slotIndex, int i, int j, int k, int l, int m) {
        return false;
    }

    @Override
    public void mouseReleased(int slotIndex, int x, int y, int mouseEvent, int relativeX, int relativeY) {

    }

}
