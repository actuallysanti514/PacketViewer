package dev.santi514.packetviewer.mixin.client;

import dev.santi514.packetviewer.client.screen.packet.inspector.PacketInspectorScreen;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiOptions;
import net.minecraft.client.resources.I18n;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(GuiOptions.class)
public class MixinGuiOptions {

    @Inject(method = "initGui", at = @At("HEAD"))
    public void onInitGui(CallbackInfo ci) {
        final GuiOptions screen = (GuiOptions) (Object) this;
        final List<GuiButton> buttonList = ((AccessorGuiScreen) this).getButtonList();
        buttonList.add(
            new GuiButton(
                300,
                screen.width / 2 + 5,
                screen.height / 6 + 24 - 6,
                150,
                20,
                I18n.format("packetInspector.openButton")
            )
        );
    }

    @Inject(method = "actionPerformed", at = @At("HEAD"), cancellable = true)
    public void onActionPerformed(GuiButton button, CallbackInfo ci) {
        if (button.enabled && button.id == 300) {
            PacketInspectorScreen.open();
            ci.cancel();
        }
    }

}
