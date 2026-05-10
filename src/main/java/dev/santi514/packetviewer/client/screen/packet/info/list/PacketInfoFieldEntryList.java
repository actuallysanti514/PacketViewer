package dev.santi514.packetviewer.client.screen.packet.info.list;

import dev.santi514.packetviewer.client.screen.packet.info.list.entry.PacketInfoFieldEntry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiListExtended;

import java.util.List;

public class PacketInfoFieldEntryList extends GuiListExtended {

    private long lastClickTime = 0;
    private static final long DEBOUNCE_MS = 50;

    private final List<IGuiListEntry> entries;

    public PacketInfoFieldEntryList(Minecraft mc, int width, int height, int top, int bottom, int slotHeight, List<IGuiListEntry> entries) {
        super(mc, width, height, top, bottom, slotHeight);
        this.entries = entries;
    }

    @Override
    public IGuiListEntry getListEntry(int index) {
        return this.entries.get(index);
    }

    @Override
    protected int getSize() {
        return this.entries.size();
    }

    @Override
    protected int getScrollBarX() {
        return this.width - 6;
    }

    @Override
    public int getListWidth() {
        return this.width;
    }

    @Override
    protected void elementClicked(int slotIndex, boolean isDoubleClick, int mouseX, int mouseY) {
        // For some reason this gets called twice, so an easy solution is just add a debounce :/
        final long now = System.currentTimeMillis();
        if (now - this.lastClickTime < DEBOUNCE_MS) return;
        this.lastClickTime = now;

        final IGuiListEntry entry = this.entries.get(slotIndex);
        if (entry instanceof PacketInfoFieldEntry) {
            this.entries.forEach(currentEntry -> {
                if (currentEntry instanceof PacketInfoFieldEntry) {
                    ((PacketInfoFieldEntry) currentEntry).hideCopiedMessage();
                }
            });
            ((PacketInfoFieldEntry) entry).copyToClipboard();
        }
    }
}
