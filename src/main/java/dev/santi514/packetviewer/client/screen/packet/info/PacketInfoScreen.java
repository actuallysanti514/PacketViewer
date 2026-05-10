package dev.santi514.packetviewer.client.screen.packet.info;

import com.mojang.authlib.GameProfile;
import com.mojang.realmsclient.util.Pair;
import dev.santi514.packetviewer.client.i18n.I18nUtil;
import dev.santi514.packetviewer.client.packet.PacketTrafficHandler;
import dev.santi514.packetviewer.client.screen.ModGuiScreen;
import dev.santi514.packetviewer.client.screen.packet.info.list.PacketInfoFieldEntryList;
import dev.santi514.packetviewer.client.screen.packet.info.list.entry.PacketInfoEmptyFieldEntry;
import dev.santi514.packetviewer.client.screen.packet.info.list.entry.PacketInfoFieldEntry;
import dev.santi514.packetviewer.client.screen.packet.info.list.entry.PacketInfoSectionHeaderEntry;
import dev.santi514.packetviewer.client.screen.packet.inspector.PacketInspectorScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiListExtended;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.resources.I18n;

import javax.annotation.Nullable;
import java.io.IOException;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;

public class PacketInfoScreen extends ModGuiScreen {

    private final static DateFormat DATE_FORMAT = new SimpleDateFormat();
    private static final Minecraft MC = Minecraft.getMinecraft();

    private final PacketInspectorScreen.PacketListSnapshot.Entry packetEntry;
    private PacketInfoFieldEntryList entryList;
    @Nullable
    private final GuiScreen parentScreen;
    private final String description;

    public PacketInfoScreen(PacketInspectorScreen.PacketListSnapshot.Entry packetEntry, @Nullable GuiScreen parentScreen) {
        this.packetEntry = packetEntry;
        this.parentScreen = parentScreen;

        final PacketTrafficHandler.RecordedPacket packet = this.packetEntry.getPacket();
        final PacketTrafficHandler.PacketInfo info = packet.getInfo();
        final int packetValueCount = packet.getValues().size();
        final Date timestamp = packet.getTimestamp();
        this.description = I18n.format(
            packetValueCount == 1 ? "packetInfo.packetDetails.singularValue" : "packetInfo.packetDetails.severalValues",
            "0x" + String.format("%02X", info.getId()),
            I18n.format(I18nUtil.directionTranslationkey(info.getDirection())),
            I18n.format(I18nUtil.packetTypeTranslationKey(info.getType())),
            DATE_FORMAT.format(timestamp),
            timestamp.getTime()
        );
    }

    @Override
    public void initGui() {
        final int listBottom = this.height - 23 - BUTTON_HEIGHT;
        this.entryList = new PacketInfoFieldEntryList(this.mc, this.width, this.height, 40, listBottom, 22, this.createFieldEntries());

        this.buttonList.add(
            new GuiButton(0, this.width / 2 - 75, this.height - 32, 150, 20, I18n.format("gui.done"))
        );
    }

    private List<GuiListExtended.IGuiListEntry> createFieldEntries() {
        final List<GuiListExtended.IGuiListEntry> entries = new ArrayList<>();

        entries.add(new PacketInfoSectionHeaderEntry(this, this.fontRendererObj));

        final PacketTrafficHandler.RecordedPacket packet = this.packetEntry.getPacket();
        final List<Pair<String, Object>> values = packet.getValues();
        if (values.isEmpty()) {
            entries.add(new PacketInfoEmptyFieldEntry(this.fontRendererObj));
        } else {
            for (final Pair<String, Object> pair : values) {
                entries.add(new PacketInfoFieldEntry(this, pair.first(), pair.second()));
            }
        }

        return entries;
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        this.drawDefaultBackground();
        this.entryList.drawScreen(mouseX, mouseY, partialTicks);
        this.drawCenteredString(this.fontRendererObj, this.packetEntry.getPacket().getName(), this.width / 2, 10, 0xFFFFFF);
        this.drawCenteredString(this.fontRendererObj, this.description, this.width / 2, 24, 0xFFAAAAAA);
        super.drawScreen(mouseX, mouseY, partialTicks);
    }

    @Override
    protected void actionPerformed(GuiButton button) {
        switch (button.id) {
            case 0:
                this.onDone();
                break;
        }
    }

    private void onDone() {
        this.mc.displayGuiScreen(this.parentScreen);
    }

    @Override
    public void handleMouseInput() throws IOException {
        super.handleMouseInput();
        this.entryList.handleMouseInput();
    }

    public PacketInspectorScreen.PacketListSnapshot.Entry getPacketEntry() {
        return this.packetEntry;
    }

    private static String valueKey(Pair<String, Object> valuePair, Class<?> type) {
        return "[" + type.getSimpleName() + "] " + valuePair.first();
    }

    private static String valueKeyForPrefix(Pair<String, Object> valuePair, Class<?> type, String targetField) {
        return valueKey(valuePair, type) + " -> " + targetField;
    }

    private static List<Pair<String, String>> createSubfieldsFromPair(Pair<String, Object> pair, Class<?> type) {
        final Object value = pair.second();

        if (value instanceof GameProfile) {
            final GameProfile profile = (GameProfile) value;
            final List<Pair<String, String>> subfields = new ArrayList<>();
            subfields.add(Pair.of(valueKeyForPrefix(pair, type, "name"), profile.getName()));
            subfields.add(Pair.of(valueKeyForPrefix(pair, type, "id"), profile.getId().toString()));
            subfields.add(Pair.of(valueKeyForPrefix(pair, type, "legacy"), String.valueOf(profile.isLegacy())));
            return subfields;
        } else {
            return Collections.singletonList(Pair.of(valueKey(pair, type), value == null ? "null" : value.toString()));
        }
    }

    public static void open(PacketInspectorScreen.PacketListSnapshot.Entry packetEntry) {
        MC.displayGuiScreen(new PacketInfoScreen(packetEntry, MC.currentScreen));
    }
}