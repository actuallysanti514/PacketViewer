package dev.santi514.packetviewer.client.packet;

import com.google.common.collect.BiMap;
import com.mojang.realmsclient.util.Pair;
import dev.santi514.packetviewer.client.screen.packet.inspector.PacketInspectorScreen;
import dev.santi514.packetviewer.client.screen.util.ReflectionUtil;
import net.minecraft.network.EnumConnectionState;
import net.minecraft.network.EnumPacketDirection;
import net.minecraft.network.Packet;

import java.lang.reflect.Field;
import java.util.*;

public class PacketTrafficHandler {

    private static final int MAX_RECORDED_PACKETS = 1_000_000;

    public class RecordedPacket {
        private final Date timestamp;
        private final String name;
        private final PacketInfo info;
        private final List<Pair<String, Object>> values = new ArrayList<>();

        public RecordedPacket(Packet<?> packet) {
            this.timestamp = new Date(System.currentTimeMillis());
            this.name = packet.getClass().getSimpleName();
            final Class<?> packetClass = packet.getClass();
            this.info = PacketTrafficHandler.this.packetInfoMap.get(packetClass);
            final String[] fieldNames = PacketFieldRegistry.FIELDS.get(packetClass);
            final int fieldSize = this.info.fields.size();
            for (int i = 0; i < fieldSize; i++) {
                final Field field = this.info.fields.get(i);
                try {
                    final Object value = field.get(packet);
                    this.values.add(Pair.of(fieldNames[i], value));
                } catch (IllegalAccessException e) {
                    throw new RuntimeException(e);
                }
            }
        }

        public Date getTimestamp() {
            return this.timestamp;
        }

        public String getName() {
            return this.name;
        }

        public PacketInfo getInfo() {
            return this.info;
        }

        public List<Pair<String, Object>> getValues() {
            return this.values;
        }
    }

    public static class PacketInfo {
        private final int id;
        private final EnumPacketDirection direction;
        private final EnumConnectionState type;
        private final List<Field> fields;

        public PacketInfo(int id, EnumPacketDirection direction, EnumConnectionState type, List<Field> fields) {
            this.id = id;
            this.direction = direction;
            this.type = type;
            this.fields = fields;
        }

        public int getId() {
            return this.id;
        }

        public EnumConnectionState getType() {
            return this.type;
        }

        public EnumPacketDirection getDirection() {
            return this.direction;
        }

        public List<Field> getFields() {
            return this.fields;
        }
    }

    public static final PacketTrafficHandler INSTANCE = new PacketTrafficHandler();
    private final Map<Class<? extends Packet<?>>, PacketInfo> packetInfoMap = new HashMap<>();
    private final Deque<RecordedPacket> recordedIncomingPackets = new ArrayDeque<>();
    private final Deque<RecordedPacket> recordedOutgoingPackets = new ArrayDeque<>();
    private boolean recording = false;

    public void init() {
        this.buildPacketInfoCache();
    }

    @SuppressWarnings({ "unchecked", "rawtypes" })
    private void buildPacketInfoCache() {
        for (final EnumConnectionState connectionState : EnumConnectionState.values()) {
            final Map<EnumPacketDirection, BiMap<Integer, Class<? extends Packet>>> directionMaps = connectionState.directionMaps;
            for (final EnumPacketDirection direction : EnumPacketDirection.values()) {
                final BiMap<Integer, Class<? extends Packet>> packetMap = directionMaps.get(direction);
                if (packetMap == null) continue;
                packetMap.forEach((id, packetClass) -> {
                    final List<Field> fields = ReflectionUtil.getAllNonStaticFields(packetClass);
                    for (final Field field : fields) {
                        field.setAccessible(true);
                    }
                    this.packetInfoMap.put((Class<? extends Packet<?>>) packetClass, new PacketInfo(id, direction, connectionState, fields));
                });
            }
        }
    }

    public boolean isRecording() {
        return this.recording;
    }

    public void setRecording(boolean recording) {
        this.recording = recording;
    }

    public void onPacketSend(Packet<?> packet) {
        if (!this.recording || !this.isServerbound(packet)) return;
        if (this.recordedOutgoingPackets.size() >= MAX_RECORDED_PACKETS) {
            this.recordedOutgoingPackets.removeFirst();
        }
        this.recordedOutgoingPackets.addLast(new RecordedPacket(packet));
        this.triggerPacketInspectorScreenUpdate();
    }

    public void onPacketReceive(Packet<?> packet) {
        if (!this.recording || !this.isClientbound(packet)) return;
        if (this.recordedIncomingPackets.size() >= MAX_RECORDED_PACKETS) {
            this.recordedIncomingPackets.removeFirst();
        }
        this.recordedIncomingPackets.addLast(new RecordedPacket(packet));
        this.triggerPacketInspectorScreenUpdate();
    }

    public void triggerPacketInspectorScreenUpdate() {
        PacketInspectorScreen.INSTANCE.updatePacketListSnapshot();
    }

    public Deque<RecordedPacket> getRecordedPacketListByType(PacketInspectorScreen.Type type) {
        return type == PacketInspectorScreen.Type.INCOMING ? this.recordedIncomingPackets : this.recordedOutgoingPackets;
    }

    public void clearRecorded() {
        this.recordedIncomingPackets.clear();
        this.recordedOutgoingPackets.clear();
    }

    private boolean isServerbound(Packet<?> packet) {
        final PacketInfo packetInfo = this.packetInfoMap.get(packet.getClass());
        if (packetInfo == null) return false;
        return packetInfo.direction == EnumPacketDirection.SERVERBOUND;
    }

    private boolean isClientbound(Packet<?> packet) {
        final PacketInfo packetInfo = this.packetInfoMap.get(packet.getClass());
        if (packetInfo == null) return false;
        return packetInfo.direction == EnumPacketDirection.CLIENTBOUND;
    }

}
