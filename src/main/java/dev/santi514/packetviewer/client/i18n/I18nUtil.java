package dev.santi514.packetviewer.client.i18n;

import net.minecraft.network.EnumConnectionState;
import net.minecraft.network.EnumPacketDirection;

public class I18nUtil {

    public static String directionTranslationkey(EnumPacketDirection direction) {
        switch (direction) {
            case CLIENTBOUND:
                return "packetInfo.direction.clientbound";
            default: // Serverbound
                return "packetInfo.direction.serverbound";
        }
    }

    public static String packetTypeTranslationKey(EnumConnectionState type) {
        switch (type) {
            case HANDSHAKING:
                return "packetInfo.type.handshake";
            case PLAY:
                return "packetInfo.type.play";
            case STATUS:
                return "packetInfo.type.status";
            default: // Login
                return "packetInfo.type.login";
        }
    }

}
