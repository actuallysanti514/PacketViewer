package dev.santi514.packetviewer.client.listener;

import dev.santi514.packetviewer.client.keybind.Keybind;
import dev.santi514.packetviewer.client.registry.KeybindRegistry;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

public class KeybindListener {

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        for (final Keybind keybind : KeybindRegistry.KEYBINDS) {
            if (keybind.getKeyMapping().isPressed() && !keybind.isWasPressed()) {
                keybind.setWasPressed(true);
                keybind.onPress();
            } else {
                keybind.setWasPressed(false);
            }
        }
    }

}
