package dev.santi514.packetviewer.client;

import dev.santi514.packetviewer.client.listener.KeybindListener;
import dev.santi514.packetviewer.client.packet.PacketTrafficHandler;
import dev.santi514.packetviewer.client.registry.KeybindRegistry;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;

@Mod(modid = "packetviewer", useMetadata=true)
public class PacketViewerMod {

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        PacketTrafficHandler.INSTANCE.init();
        KeybindRegistry.register();
        MinecraftForge.EVENT_BUS.register(new KeybindListener());
    }

}
