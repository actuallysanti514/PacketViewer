package dev.santi514.packetviewer.client.keybind.impl;

import dev.santi514.packetviewer.client.keybind.Keybind;
import dev.santi514.packetviewer.client.screen.packet.inspector.PacketInspectorScreen;
import org.lwjgl.input.Keyboard;

public class OpenPacketInspectorKeybind extends Keybind {

    public OpenPacketInspectorKeybind() {
        super("openPacketInspector", Keyboard.KEY_F);
    }

    @Override
    public void onPress() {
        PacketInspectorScreen.open();
    }

}
