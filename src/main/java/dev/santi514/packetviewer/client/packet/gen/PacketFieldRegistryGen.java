package dev.santi514.packetviewer.client.packet.gen;

import com.google.common.collect.BiMap;
import dev.santi514.packetviewer.client.packet.PacketFieldRegistry;
import dev.santi514.packetviewer.client.screen.util.ReflectionUtil;
import net.minecraft.network.EnumConnectionState;
import net.minecraft.network.EnumPacketDirection;
import net.minecraft.network.Packet;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * This is meant to automate the process of generating the {@link PacketFieldRegistry} class.<p>
 * You'd generally like to run the <code>generateClassString</code> inside a development
 * environment to get all the class fields with proper mappings.
 */
public class PacketFieldRegistryGen {

    private static final String TEMPLATE = String.join("\n", new String[] {
        "package dev.santi514.packetviewer.client.packet;",
        "",
        "import net.minecraft.network.Packet;",
        "<importStatements>",
        "",
        "import java.util.HashMap;",
        "import java.util.Map;",
        "",
        "public class PacketFieldRegistry {",
        "",
        "    public static final Map<Class<? extends Packet<?>>, String[]> FIELDS = new HashMap<>();",
        "",
        "    static {",
        "<fieldsRegistration>",
        "    }",
        "",
        "}"
    });
    @SuppressWarnings({ "rawtypes" })
    public static String generateClassString() {
        final List<String> importStatements = new ArrayList<>();
        final List<String> fieldsRegistration = new ArrayList<>();
        for (final EnumConnectionState connectionState : EnumConnectionState.values()) {
            final Map<EnumPacketDirection, BiMap<Integer, Class<? extends Packet>>> directionMaps = connectionState.directionMaps;
            for (final EnumPacketDirection direction : EnumPacketDirection.values()) {
                final BiMap<Integer, Class<? extends Packet>> packetMap = directionMaps.get(direction);
                if (packetMap == null) continue;
                packetMap.forEach((id, packetClass) -> {
                    importStatements.add("import " + packetClass.getName().replace("$", ".") + ";");
                    final String fieldNamesAsStringArray = getFieldNamesAsStringArray(packetClass);
                    fieldsRegistration.add("        FIELDS.put(" + packetClass.getSimpleName() + ".class, " + fieldNamesAsStringArray + ");");
                });
            }
        }
        return TEMPLATE
            .replace("<importStatements>", String.join("\n", importStatements))
            .replace("<fieldsRegistration>", String.join("\n", fieldsRegistration));
    }

    private static String getFieldNamesAsStringArray(Class<?> clazz) {
        final String fields = ReflectionUtil.getAllNonStaticFields(clazz)
            .stream()
            .map(field -> "\"" + field.getName() + "\"")
            .collect(Collectors.joining(", "));
        return "new String[] { " + fields + " }";
    }

}
