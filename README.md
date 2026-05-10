# PacketViewer

![PacketViewer](https://i.imgur.com/zhdFVWM.png)

A lightweight Minecraft Forge 1.8.9 mod designed to inspect Minecraft's protocol network packets in real-time. Features an intuitive interface to view packets and their values.

## Installation

1. Ensure you have **Minecraft Forge 1.8.9** installed.
2. Download the latest release from the [releases page](https://github.com/dasanti514/PacketViewer/releases).
3. Put the `.jar` file into your Minecraft `mods` folder.
4. Launch the game and use the configured keybind (default is **F**) to open the viewer. You can also go to **Options -> Open Packet Inspector** to open the viewer.

## Development

If you want to build the project from source:

### Prerequisites

- Java 8 JDK
- Gradle (included via wrapper)

### Building

1. Clone the repository:
    ```bash
    git clone https://github.com/dasanti514/PacketViewer.git
    ```
2. Navigate to the directory:
    ```bash
    cd PacketViewer
    ```
3. Build the project:
    ```bash
    ./gradlew build
    ```
    The resulting jar will be located in `build/libs/`.
