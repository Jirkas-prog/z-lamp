# Z-Lamp

[Česky](README.cs.md) · [Android app](android/README.md) · [Project catalog](https://github.com/Jirkas-prog/Jirkas-prog/blob/main/catalog.md)

A local Zigbee lighting controller: Seeed Studio XIAO ESP32-C6 coordinator, original TTGO/LILYGO T-Display Wi-Fi/BLE gateway and Android client. Control brightness, white temperature, hue, saturation, groups, scenes and timers without a cloud account.

| Component | Version | Target |
| --- | --- | --- |
| Zigbee coordinator | **2.7.1** | XIAO ESP32-C6 (`esp32c6`) |
| Wi-Fi/BLE gateway | **2.11.0** | Original T-Display, ESP32-D0WD, 1.14-inch ST7789 (`esp32`) |
| Android | **1.7.0**, code 12 | Android 8.0+ (`cz.zlamp`) |

The coordinator has no user interface. The website, gateway display and Android app each have their own saved Czech/English selection. Language changes never rename lights, groups, scenes or Wi-Fi networks. T-Display-S3 uses different hardware and is not supported by this board profile.

![Web controls with fictional lights](docs/previews/web-en-2.11.0.webp)

## Connect and control

Open the gateway's displayed IP address. Its hotspot uses `http://192.168.4.1`; on a normal Wi-Fi network use the address on the display. `.local` discovery depends on the network and phone; the IP is the fallback. The website has no separate password: access is controlled by Wi-Fi/hotspot security. Do not expose it directly to the internet.

Hold GPIO35 for 3 seconds to toggle the hotspot. With it off, the gateway keeps trying saved networks in priority order and never enables the hotspot automatically. A short press wakes/sleeps the display. GPIO0 controls the light preset; holding it for 5 seconds enables Bluetooth and shows pairing help.

In Android, choose **Pair**, select the lamp and accept any Android confirmation. No PIN, web pairing window or signal threshold is required. One phone connects at a time. Zigbee bulb pairing is separate: open the network from the website/app and reset a previously owned bulb using its supported procedure.

<a id="sestavení-a-nastavení"></a>

## Build and configure

Use **ESP-IDF 5.3.1**. Build the coordinator from the repository root and the gateway from `gateway/`; they are different images. Check [main/lamp_config.h](main/lamp_config.h) and [gateway/main/board.h](gateway/main/board.h) before wiring.

| T-Display | XIAO ESP32-C6 | Purpose |
| --- | --- | --- |
| GPIO21 TX | D7 / GPIO17 RX | UART1 commands |
| GPIO22 RX | D6 / GPIO16 TX | UART1 responses |
| GND | GND | Common ground |

The link uses **115200 baud, 8N1, 3.3 V logic**, leaving programming consoles available. Power each board appropriately; do not connect conflicting supply outputs. The optional NEC IR receiver uses GPIO25 data, GPIO26 low-current ground and GPIO27 approximately 3.3 V supply. Use a compatible low-current, demodulating receiver; these GPIOs are not general power rails. No potentiometers are required.

```sh
# ESP-IDF 5.3.1 shell, coordinator:
idf.py set-target esp32c6
idf.py build
# Separate shell inside gateway/, gateway:
idf.py set-target esp32
idf.py build
```

On Windows, `tools/build.ps1 -Board coordinator` and `tools/build.ps1 -Board gateway` build isolated ASCII-path copies. Neither writes hardware unless `-Flash` is explicitly supplied. See [Android build instructions](android/README.md).

## Install, update and recover

This repository distributes **source code**. Both Store cards are links, not automatic APK or firmware download channels. Build your own images; no prebuilt APK update channel is advertised.

Initial setup and recovery use USB with the correct target's generated flash arguments and partition table. Keep the two boards' images separate. For packaging a verified OTA build, run `python tools/package_firmware.py --help`. The website updates the gateway directly and the coordinator over UART, one at a time. Keep both powered. Incomplete transfers do not activate the new image; an unconfirmed boot can roll back to the previous slot.

Back up device NVS and your Android signing key privately before changing partition layouts or recovering a damaged installation. Normal updates preserve settings; flash erasure or Android uninstallation deletes local settings. Never erase NVS as the first troubleshooting step. USB recovery remains available if the website cannot start. These are recovery mechanisms, not a physical recovery test for this release.

## Verification

```sh
cmake -S tests -B build-tests
cmake --build build-tests --config Release
ctest --test-dir build-tests -C Release --output-on-failure
# With Playwright installed for the test environment:
node tests/test_web.cjs
```

[VALIDATION.md](VALIDATION.md) distinguishes builds, simulation and physical checks. Browser tests use a fictional API and never access a real lamp. Android has an explicit offline demo with fictional names.

## Use and source notices

No project-wide redistribution licence is specified in this repository. Check applicable permissions before redistributing source or builds. Third-party components retain their own licences; the bundled bitmap font carries its original notice. Preview provenance is in [store/NOTICE.txt](store/NOTICE.txt). Credentials, device backups and signing keys do not belong in this repository.

[Jirkas-prog projects](https://github.com/Jirkas-prog) · [Home Assistant add-ons](https://github.com/Jirkas-prog/home-assistant-addons)
