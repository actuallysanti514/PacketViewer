package dev.santi514.packetviewer.client.registry;

import dev.santi514.packetviewer.client.keybind.Keybind;
import dev.santi514.packetviewer.client.keybind.impl.OpenPacketInspectorKeybind;
import net.minecraftforge.fml.client.registry.ClientRegistry;

import java.util.ArrayList;
import java.util.List;

public class KeybindRegistry {

    public static final List<Keybind> KEYBINDS = new ArrayList<>();
    public static final Keybind OPEN_PACKET_INSPECTOR = registerKeybinding(new OpenPacketInspectorKeybind());

    public static void register() {
        for (final Keybind keybind : KEYBINDS) {
            ClientRegistry.registerKeyBinding(keybind.getKeyMapping());
        }
    }

    private static Keybind registerKeybinding(Keybind keybind) {
        KEYBINDS.add(keybind);
        return keybind;
    }

}
