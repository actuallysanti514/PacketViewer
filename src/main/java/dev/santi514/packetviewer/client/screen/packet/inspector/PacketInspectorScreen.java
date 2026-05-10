package dev.santi514.packetviewer.client.screen.packet.inspector;

import dev.santi514.packetviewer.client.i18n.I18nUtil;
import dev.santi514.packetviewer.client.packet.PacketTrafficHandler;
import dev.santi514.packetviewer.client.screen.ModGuiScreen;
import dev.santi514.packetviewer.client.screen.component.GuiTextFieldWithPlaceholder;
import dev.santi514.packetviewer.client.screen.util.ConsumerGuiResponder;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiSlider;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.client.resources.I18n;
import org.lwjgl.input.Keyboard;

import java.io.IOException;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;

public class PacketInspectorScreen extends ModGuiScreen {

    public enum Type {
        INCOMING("packetInspector.title.incoming", "packetInspector.switchToOutgoing"),
        OUTGOING("packetInspector.title.outgoing", "packetInspector.switchToIncoming");

        private final String titleKey;
        private final String switchToOtherKey;

        Type(String titleKey, String switchToOtherKey) {
            this.titleKey = titleKey;
            this.switchToOtherKey = switchToOtherKey;
        }

        public Type next() {
            switch (this) {
                case INCOMING:
                    return OUTGOING;
                case OUTGOING:
                    return INCOMING;
            }
            throw new IllegalStateException("Unhandled type: " + this);
        }
    }

    public static final PacketInspectorScreen INSTANCE = new PacketInspectorScreen();
    private static final Minecraft MC = Minecraft.getMinecraft();
    private final static DateFormat DATE_FORMAT = new SimpleDateFormat();

    public static class PacketListSnapshot {
        static final PacketListSnapshot EMPTY =
            new PacketListSnapshot(0, 0, new ArrayList<>(), 0, new ArrayList<>());

        public static class Entry {
            private final PacketTrafficHandler.RecordedPacket packet;
            private String formattedDateField;
            private String formattedDetailsField;

            public Entry(PacketTrafficHandler.RecordedPacket packet) {
                this.packet = packet;
                this.generateFormattedStrings();
            }

            private void generateFormattedStrings() {
                final PacketTrafficHandler.PacketInfo info = this.packet.getInfo();
                final Date timestamp = this.packet.getTimestamp();
                this.formattedDateField = DATE_FORMAT.format(timestamp) + " (" + timestamp.getTime() + ")";
                final int packetValueCount = this.packet.getValues().size();
                this.formattedDetailsField =  I18n.format(
                    packetValueCount == 1 ? "packetInspector.packetDetails.singularValue" : "packetInspector.packetDetails.severalValues",
                    "0x" + String.format("%02X", info.getId()),
                    I18n.format(I18nUtil.packetTypeTranslationKey(info.getType())),
                    packetValueCount
                );
            }

            public PacketTrafficHandler.RecordedPacket getPacket() {
                return this.packet;
            }

            public String getFormattedDateField() {
                return this.formattedDateField;
            }

            public String getFormattedDetailsField() {
                return this.formattedDetailsField;
            }
        }

        private final int totalPages;
        private final int allSize;
        private final List<PacketTrafficHandler.RecordedPacket> all;
        private final int displayedSize;
        private final List<Entry> displayed;

        private PacketListSnapshot(
            int totalPages,
            int allSize,
            List<PacketTrafficHandler.RecordedPacket> all,
            int displayedSize,
            List<PacketTrafficHandler.RecordedPacket> displayed
        ) {
            this.totalPages = totalPages;
            this.allSize = allSize;
            this.all = all;
            this.displayedSize = displayedSize;
            this.displayed = displayed.stream().map(Entry::new).collect(Collectors.toList());
        }

        public List<Entry> getDisplayed() {
            return this.displayed;
        }
    }

    private static final int BUTTON_SWITCH_TO_OTHER_ID = 0;
    private static final int TEXT_FIELD_FILTER_ID = 1;
    private static final int BUTTON_CLEAR_RECORDED_ID = 2;
    private static final int BUTTON_NEXT_PAGE_ID = 3;
    private static final int BUTTON_PREVIOUS_PAGE_ID = 4;
    private static final int BUTTON_TOGGLE_RECORDING_ID = 5;
    private static final int SLIDER_MAX_ENTRIES_PER_PAGE_ID = 6;
    private static final int BUTTON_DONE_ID = 7;

    private GuiScreen parentScreen = null;
    private final PacketTrafficHandler trafficHandler = PacketTrafficHandler.INSTANCE;
    private Type type = Type.INCOMING;
    private int maxEntriesPerPage = 50;
    private int page = 0;
    private GuiButton switchToOtherButton;
    private GuiTextField filterTextField;
    private GuiButton clearRecordedButton;
    private GuiButton nextPageButton;
    private GuiButton previousPageButton;
    private GuiButton toggleRecordingButton;
    private GuiSlider maxEntriesPerPageSlider;
    private GuiButton doneButton;
    private PacketInspectorEntryList entryList;
    private String nameFilter = "";
    private PacketListSnapshot packetListSnapshot = PacketListSnapshot.EMPTY;
    private boolean isGuiInitialized = false;

    @Override
    public void initGui() {
        Keyboard.enableRepeatEvents(true);

        final int topButtonY = 32;
        final int bottomButtonY = this.height - 32;
        final int centerX = this.width / 2;

        final int totalWidth = (BUTTON_WIDTH + GAP) * 2 + BUTTON_WIDTH;
        final int startX = centerX - totalWidth / 2;

        this.switchToOtherButton = new GuiButton(
            BUTTON_SWITCH_TO_OTHER_ID,
            startX, topButtonY,
            BUTTON_WIDTH, BUTTON_HEIGHT,
            I18n.format(this.type.switchToOtherKey)
        );
        this.buttonList.add(this.switchToOtherButton);

        this.filterTextField = new GuiTextFieldWithPlaceholder(
            TEXT_FIELD_FILTER_ID,
            this.fontRendererObj,
            startX + (BUTTON_WIDTH + GAP), topButtonY,
            BUTTON_WIDTH, BUTTON_HEIGHT,
            I18n.format("packetInspector.filterPlaceholder")
        );
        this.filterTextField.setMaxStringLength(256);
        this.nameFilter = this.filterTextField.getText();

        this.clearRecordedButton = new GuiButton(
            BUTTON_CLEAR_RECORDED_ID,
            startX + (BUTTON_WIDTH + GAP) * 2, topButtonY,
            BUTTON_WIDTH, BUTTON_HEIGHT,
            I18n.format("packetInspector.clear")
        );
        this.buttonList.add(this.clearRecordedButton);

        this.nextPageButton = new GuiButton(
            BUTTON_NEXT_PAGE_ID,
            centerX + GAP, bottomButtonY - BUTTON_HEIGHT - 8,
            BUTTON_WIDTH, BUTTON_HEIGHT,
            I18n.format("packetInspector.nextPage")
        );
        this.buttonList.add(this.nextPageButton);

        this.previousPageButton = new GuiButton(
            BUTTON_PREVIOUS_PAGE_ID,
            centerX - GAP - BUTTON_WIDTH, bottomButtonY - BUTTON_HEIGHT - 8,
            BUTTON_WIDTH, BUTTON_HEIGHT,
            I18n.format("packetInspector.previousPage")
        );
        this.buttonList.add(this.previousPageButton);

        this.toggleRecordingButton = new GuiButton(
            BUTTON_TOGGLE_RECORDING_ID,
            startX, bottomButtonY,
            BUTTON_WIDTH, BUTTON_HEIGHT,
            I18n.format(
                this.trafficHandler.isRecording() ? "packetInspector.stopRecording" : "packetInspector.startRecording"
            )
        );
        this.buttonList.add(this.toggleRecordingButton);

        this.maxEntriesPerPageSlider = new GuiSlider(
            new ConsumerGuiResponder(value -> {
                this.setMaxEntriesPerPage(Math.round(value));
                this.updatePacketListSnapshot();
            }),
            SLIDER_MAX_ENTRIES_PER_PAGE_ID,
            startX + BUTTON_WIDTH + GAP, bottomButtonY,
            I18n.format("packetInspector.maxEntriesPerPage"), 25, 150, this.maxEntriesPerPage,
            (id, name, value) -> name + ": " + Math.round(value)
        );
        this.buttonList.add(this.maxEntriesPerPageSlider);

        this.doneButton = new GuiButton(
            BUTTON_DONE_ID,
            startX + (BUTTON_WIDTH + GAP) * 2, bottomButtonY,
            BUTTON_WIDTH, BUTTON_HEIGHT,
            I18n.format("gui.done")
        );
        this.buttonList.add(this.doneButton);

        this.isGuiInitialized = true;
        this.updatePacketListSnapshot();
        final int listTop = topButtonY + BUTTON_HEIGHT + topButtonY / 2;
        final int listBottom = bottomButtonY - BUTTON_HEIGHT - topButtonY / 2;
        this.entryList = new PacketInspectorEntryList(this, this.fontRendererObj, listTop, listBottom);
    }

    @Override
    public void onGuiClosed() {
        Keyboard.enableRepeatEvents(false);
    }

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        this.entryList.drawScreen(mouseX, mouseY, partialTicks);
        final String title = I18n.format(
            this.type.titleKey,
            this.packetListSnapshot.displayedSize,
            this.packetListSnapshot.allSize,
            this.page + 1,
            Math.max(this.packetListSnapshot.totalPages, 1)
        );
        this.drawCenteredString(this.fontRendererObj, title, this.width / 2, 12, 0xFFFFFF);
        super.drawScreen(mouseX, mouseY, partialTicks);
        this.filterTextField.drawTextBox();
    }

    @Override
    protected void actionPerformed(GuiButton button) {
        if (!button.enabled) return;

        switch (button.id) {
            case BUTTON_SWITCH_TO_OTHER_ID:
                this.onSwitchToOther();
                break;
            case BUTTON_CLEAR_RECORDED_ID:
                this.onClearRecorded();
                break;
            case BUTTON_NEXT_PAGE_ID:
                this.onNextPage();
                break;
            case BUTTON_PREVIOUS_PAGE_ID:
                this.onPreviousPage();
                break;
            case BUTTON_TOGGLE_RECORDING_ID:
                this.onToggleRecording();
                break;
            case BUTTON_DONE_ID:
                this.onDone();
                break;
        }
    }

    @Override
    protected void keyTyped(char typedChar, int keyCode) throws IOException {
        super.keyTyped(typedChar, keyCode);
        if (this.filterTextField.textboxKeyTyped(typedChar, keyCode)) {
            final String textFilter = this.filterTextField.getText();
            this.nameFilter = textFilter.toLowerCase();
            this.updatePacketListSnapshot();
        }
    }

    @Override
    public void mouseClicked(int mouseX, int mouseY, int mouseButton) throws IOException {
        super.mouseClicked(mouseX, mouseY, mouseButton);
        this.filterTextField.mouseClicked(mouseX, mouseY, mouseButton);
    }

    @Override
    public void handleMouseInput() throws IOException {
        super.handleMouseInput();
        this.entryList.handleMouseInput();
    }

    private void onSwitchToOther() {
        this.setType(this.type.next());
        this.switchToOtherButton.displayString = I18n.format(this.type.switchToOtherKey);
        this.updatePacketListSnapshot();
    }

    private void onClearRecorded() {
        this.page = 0;
        this.trafficHandler.clearRecorded();
        this.packetListSnapshot = PacketListSnapshot.EMPTY;
    }

    private void onNextPage() {
        this.page++;
        this.updatePacketListSnapshot();
    }

    private void onPreviousPage() {
        this.page--;
        this.updatePacketListSnapshot();
    }

    private void onToggleRecording() {
        this.trafficHandler.setRecording(!this.trafficHandler.isRecording());
        this.toggleRecordingButton.displayString = I18n.format(
            this.trafficHandler.isRecording() ?
                "packetInspector.stopRecording" :
                "packetInspector.startRecording"
        );
    }

    private void onDone() {
        this.mc.displayGuiScreen(this.parentScreen);
    }

    public int getMaxEntriesPerPage() {
        return this.maxEntriesPerPage;
    }

    public void setMaxEntriesPerPage(int maxEntriesPerPage) {
        this.maxEntriesPerPage = maxEntriesPerPage;
    }

    public void setType(Type type) {
        this.type = type;
    }

    private List<PacketTrafficHandler.RecordedPacket> createPacketListBasedOnFilters() {
        final Deque<PacketTrafficHandler.RecordedPacket> packetList = this.trafficHandler.getRecordedPacketListByType(this.type);
        if (this.nameFilter.isEmpty()) return new ArrayList<>(packetList);
        return packetList.stream().filter(e -> e.getName().toLowerCase().contains(this.nameFilter)).collect(Collectors.toList());
    }

    public void updatePacketListSnapshot() {
        if (!this.isGuiInitialized) return;

        final List<PacketTrafficHandler.RecordedPacket> packetList = this.createPacketListBasedOnFilters();
        if (packetList.isEmpty()) {
            this.page = 0;
            this.packetListSnapshot = PacketListSnapshot.EMPTY;
            this.nextPageButton.enabled = false;
            this.previousPageButton.enabled = false;
            return;
        }

        final int packetListSize = packetList.size();
        final int totalPages = (int) Math.ceil((double) packetList.size() / this.maxEntriesPerPage);
        if (totalPages > 0 && this.page > totalPages - 1) {
            this.page = totalPages - 1;
        }

        final int end = packetListSize - this.page * this.maxEntriesPerPage;
        final int start = Math.max(0, end - this.maxEntriesPerPage);
        if (end <= 0) {
            this.page = 0;
            this.packetListSnapshot = PacketListSnapshot.EMPTY;
            this.nextPageButton.enabled = false;
            this.previousPageButton.enabled = false;
            return;
        }

        final List<PacketTrafficHandler.RecordedPacket> displayedElements = new ArrayList<>(packetList.subList(start, end));
        Collections.reverse(displayedElements);
        this.packetListSnapshot = new PacketListSnapshot(
            totalPages,
            packetListSize,
            packetList,
            end - start,
            displayedElements
        );

        this.nextPageButton.enabled = this.page < totalPages - 1;
        this.previousPageButton.enabled = this.page > 0;
    }

    public void updatePacketListSnapshotFormattedStrings() {
        this.packetListSnapshot.displayed.forEach(PacketListSnapshot.Entry::generateFormattedStrings);
    }

    public PacketListSnapshot getPacketListSnapshot() {
        return this.packetListSnapshot;
    }

    public static void open() {
        INSTANCE.parentScreen = MC.currentScreen;
        MC.displayGuiScreen(PacketInspectorScreen.INSTANCE);
    }

}