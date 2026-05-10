package dev.santi514.packetviewer.client.screen.component;

import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.GuiTextField;

public class GuiTextFieldWithPlaceholder extends GuiTextField {

    private final String placeholder;
    private final FontRenderer fontRenderer;
    public GuiTextFieldWithPlaceholder(int i, FontRenderer fontRenderer, int j, int k, int l, int m, String placeholder) {
        super(i, fontRenderer, j, k, l, m);
        this.fontRenderer = fontRenderer;
        this.placeholder = placeholder;
    }

    @Override
    public void drawTextBox() {
        super.drawTextBox();
        if (!this.isFocused() && this.getText().isEmpty()) {
            final boolean enableBackgroundDrawing = this.getEnableBackgroundDrawing();
            final int x = enableBackgroundDrawing ? this.xPosition + 4 : this.xPosition;
            final int y = enableBackgroundDrawing ? this.yPosition + (this.height - 8) / 2 : this.yPosition;
            this.fontRenderer.drawStringWithShadow(this.placeholder, x, y, 7368816);
        }
    }
}
