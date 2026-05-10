package dev.santi514.packetviewer.client.screen.packet.inspector;

import dev.santi514.packetviewer.client.screen.packet.info.PacketInfoScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiSlot;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.util.ResourceLocation;

public class PacketInspectorEntryList extends GuiSlot {

    private static final Minecraft MC = Minecraft.getMinecraft();

    private final PacketInspectorScreen screen;
    private final FontRenderer fontRenderer;

    public PacketInspectorEntryList(
        PacketInspectorScreen screen,
        FontRenderer fontRenderer,
        int top,
        int bottom
    ) {
        super(screen.mc, screen.width, screen.height, top, bottom, 45);
        this.screen = screen;
        this.fontRenderer = fontRenderer;
    }

    @Override
    protected int getSize() {
        return Math.min(this.screen.getMaxEntriesPerPage(), this.screen.getPacketListSnapshot().getDisplayed().size());
    }

    @Override
    protected void drawSlot(int index, int x, int y, int z, int mouseXIn, int mouseYIn) {
        // The exact same way the game handles the elementClicked method
        // So it doesn't seem like people can click on the element without it being highlighted
        // Maybe there's a more appropriate way to do this, but I'm too lazy to figure it out
        if (this.isMouseYWithinSlotBounds(mouseYIn)) {
            final int listLeft = (this.width - this.getListWidth()) / 2;
            final int listRight = (this.width + this.getListWidth()) / 2;
            final int relativeMouseY = this.mouseY - this.top - this.headerPadding + (int) this.amountScrolled - 4;
            final int hoveredIndex = relativeMouseY / this.slotHeight;
            if (
                hoveredIndex < this.getSize() &&
                    this.mouseX >= listLeft &&
                    this.mouseX <= listRight &&
                    hoveredIndex >= 0 &&
                    relativeMouseY >= 0 &&
                    hoveredIndex == index
            ) {
                Gui.drawRect(0, y, this.width, y + z, 0x44FFFFFF);
            }
        }

        final PacketInspectorScreen.PacketListSnapshot.Entry packetEntry = this.screen.getPacketListSnapshot().getDisplayed().get(index);
        this.fontRenderer.drawStringWithShadow(packetEntry.getPacket().getName(), x, y + 8, 0xFFFFFF);

        this.drawPacketDescriptionField(x, y + 20, packetEntry.getFormattedDateField());
        this.drawPacketDescriptionField(x, y + 28, packetEntry.getFormattedDetailsField());
    }

    private void drawPacketDescriptionField(int x, int y, String text) {
        GlStateManager.pushMatrix();
        GlStateManager.translate(x, y, 0);
        GlStateManager.scale(0.8f, 0.8f, 1.0f);
        this.fontRenderer.drawStringWithShadow(text, 0, 0, 7368816);
        GlStateManager.popMatrix();
    }

    @Override
    protected void elementClicked(int index, boolean doubleClick, int mouseX, int mouseY) {
        if (MC.currentScreen instanceof PacketInfoScreen) return;

        final PacketInspectorScreen.PacketListSnapshot.Entry packetEntry = this.screen.getPacketListSnapshot().getDisplayed().get(index);
        Minecraft.getMinecraft().getSoundHandler().playSound(PositionedSoundRecord.create(new ResourceLocation("gui.button.press"), 1.0F));
        PacketInfoScreen.open(packetEntry);
    }

    @Override
    protected boolean isSelected(int index) {
        return false;
    }

    @Override
    protected void drawBackground() {
    }

}
