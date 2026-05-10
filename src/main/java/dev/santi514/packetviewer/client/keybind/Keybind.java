package dev.santi514.packetviewer.client.keybind;

import net.minecraft.client.settings.KeyBinding;

public abstract class Keybind {

    private static final String ID_PREFIX = "key.packetviewer.";
    private static final String CATEGORY = "key.categories.packetviewer";

    private final KeyBinding keyMapping;
    private boolean wasPressed = false;

    public Keybind(String keyId) {
        this.keyMapping = new KeyBinding(ID_PREFIX + keyId, 0, CATEGORY);
    }

    public Keybind(String keyId, int defaultKey) {
        this.keyMapping = new KeyBinding(ID_PREFIX + keyId, defaultKey, CATEGORY);
    }

    public KeyBinding getKeyMapping() {
        return this.keyMapping;
    }

    public boolean isWasPressed() {
        return this.wasPressed;
    }

    public void setWasPressed(boolean wasPressed) {
        this.wasPressed = wasPressed;
    }

    public abstract void onPress();

}
