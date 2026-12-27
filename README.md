# PumpkinPi Remote

PumpkinPi Remote is an Android app that controls a PumpkinPi LED board connected to a Raspberry Pi. 
The app sends LED commands over a TCP connection to a  Python server running on the Pi, letting you 
toggle an LED by tapping its matching LED in the app.

This app is designed to work with the companion Raspberry Pi scripts in the RemoteRPi project, especially:

- `PumpkinPi/server.py` — listens for incoming commands and drives the PumpkinPi board
- `PumpkinPi/client.py` — the client-side helper used to send commands to the server
- Optional supporting scripts such as `PumpkinPi/cycle.py` and `PumpkinPi/motion-sensor.py`

For the original Raspberry Pi project, see: https://github.com/jordandll/RemoteRPi

## Prerequisites

### Raspberry Pi setup

Before running the Android app, you need a Raspberry Pi with:

- Raspberry Pi OS (or a compatible Linux distribution)
- A PumpkinPi board connected to the Pi
- Python 3 installed
- Access to the GPIO libraries and any dependencies required by the PumpkinPi scripts
- The PumpkinPi Python scripts copied onto the Pi and running in the correct directory

The app expects the Pi to be listening for TCP commands from the phone. In practice, that means the 
Pi must be configured to run the PumpkinPi server script and expose a reachable IP address and port.

### Required Python scripts

You will need the Raspberry Pi-side scripts from the companion RemoteRPi project, at minimum:

- `PumpkinPi/server.py`
- `PumpkinPi/client.py`

The server script is the one that listens for incoming commands and updates the board. The Android 
app sends UTF-8 command strings to that server over the network.

### Android app toolchain

To build the app from source, you will also need:

- Android Studio
- JDK 11 or newer
- Android SDK with the platform level required by the project
- A physical Android device or emulator for testing

## Setup Instructions

### 1. Prepare the Raspberry Pi

1. Clone or copy the Raspberry Pi project files to the Pi.
2. Place the PumpkinPi scripts in a folder that is easy to run from the command line.
3. Start the Python server on the Pi, binding to an address reachable from the phone:

   ```bash
   python3 PumpkinPi/server.py --host 0.0.0.0 --port 9001
   ```

   The server defaults to `127.0.0.1`, which only accepts connections from the Pi itself.
   Use the Pi's LAN IP in the app; `0.0.0.0` is the server's bind address, not the app's host.
4. Make sure the Pi is connected to the same local network as your phone.
5. Confirm the Pi has a stable IP address (for example, `192.168.1.10`).

### 2. Configure the IP and Port in the app

The app includes host and port fields in the UI:

- Host: the Raspberry Pi IP address
- Port: the TCP port the server is listening on

The default values in the app are:

- Host: `192.168.1.1`
- Port: `9001`

If your Pi uses a different address or port, update those values in the app before tapping an LED.

If you rebuild the app and want to change the defaults in code, edit the constants in `app/src/main/java/com/example/pumpkinpiremote/MainActivity.kt`:

```kotlin
private const val DEFAULT_HOST = "192.168.1.1"
private const val DEFAULT_PORT = "9001"
```

### 3. Connect the app to the Pi

1. Launch the app on your Android device.
2. Enter the Pi IP address in the `Raspberry Pi host` field.
3. Enter the port number in the `Port` field.
4. The app queries the board state on launch using the saved host and port. After entering
   or changing them, tap **Sync board** to fetch the current state. Tap an LED on the board
   preview to toggle it on the Pi and then refresh the displayed state.

The LEDs shown as lit on the phone reflect the server's latest `monitor` response. If the
network connection or server is not running correctly, the app shows an error and leaves the
current display unchanged.

## Build Instructions

From the project root, build the Android app from source with Gradle:

```bash
./gradlew assembleDebug
```

This produces a debug APK in the `app/build/outputs/apk/debug/` directory.

To install the debug build directly onto a connected Android device:

```bash
./gradlew installDebug
```

To build the full project with the default Gradle lifecycle tasks:

```bash
./gradlew build
```

If you are using Android Studio, you can also open the project in Android Studio and use the standard Run/Build menu to compile and launch the app.

## Usage Notes

- The app is designed for a local home network.
- The Pi must be reachable from the phone over Wi-Fi or another local network connection.
- The app sends one toggle command and then a separate `monitor` request for each LED tap.
  The **Sync board** button sends only the `monitor` request.
- If the server queues a command because another batch is running, the app displays the
  server's busy warning in the status area.
- The physical PumpkinPi board must be running the matching server logic on the Pi side.

## Project Structure

- `app/` — Android app source code
- `gradlew` / `gradlew.bat` — Gradle wrapper for building from source
- `settings.gradle.kts` / `build.gradle.kts` — project configuration

## License

This project is provided as-is for personal/experimental use. Please check the license terms of the 
Raspberry Pi companion scripts and any hardware-specific libraries before using them in production or public deployments.
