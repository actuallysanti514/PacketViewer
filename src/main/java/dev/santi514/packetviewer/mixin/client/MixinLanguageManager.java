package dev.santi514.packetviewer.mixin.client;

import dev.santi514.packetviewer.client.screen.packet.inspector.PacketInspectorScreen;
import net.minecraft.client.resources.IResourceManager;
import net.minecraft.client.resources.LanguageManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LanguageManager.class)
public class MixinLanguageManager {
    
    @Inject(method = "onResourceManagerReload", at = @At("TAIL"))
    private void onResourceManagerReload(IResourceManager resourceManager, CallbackInfo ci) {
        PacketInspectorScreen.INSTANCE.updatePacketListSnapshotFormattedStrings();
    }
    
}
