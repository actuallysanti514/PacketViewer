package dev.santi514.packetviewer.mixin.common;

import io.netty.channel.ChannelHandlerContext;
import io.netty.util.concurrent.Future;
import io.netty.util.concurrent.GenericFutureListener;
import dev.santi514.packetviewer.client.packet.PacketTrafficHandler;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.Packet;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(NetworkManager.class)
public class MixinNetworkManager {

    @Inject(method = "dispatchPacket", at = @At("HEAD"))
    public void onDispatchPacket(Packet<?> packet, GenericFutureListener<? extends Future<? super Void>>[] futureListeners, CallbackInfo ci) {
        PacketTrafficHandler.INSTANCE.onPacketSend(packet);
    }

    @Inject(method = "channelRead0(Lio/netty/channel/ChannelHandlerContext;Lnet/minecraft/network/Packet;)V", at = @At("HEAD"))
    public void onChannelRead(ChannelHandlerContext context, Packet<?> packet, CallbackInfo ci) {
        PacketTrafficHandler.INSTANCE.onPacketReceive(packet);
    }

}
