package dev.santi514.packetviewer.client.screen.util;

import net.minecraft.client.gui.GuiPageButtonList;

import java.util.function.Consumer;

public class ConsumerGuiResponder implements GuiPageButtonList.GuiResponder {
    private final Consumer<Float> valueConsumer;
    public ConsumerGuiResponder(Consumer<Float> valueConsumer) {
        this.valueConsumer = valueConsumer;
    }

    @Override
    public void func_175321_a(int i, boolean bl) {}

    @Override
    public void onTick(int id, float value) {
        this.valueConsumer.accept(value);
    }

    @Override
    public void func_175319_a(int i, String string) {}
}
