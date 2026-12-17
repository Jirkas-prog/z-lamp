# Validation

Date: 2026-12-17. This is a source release; no board or phone was flashed or installed during this verification.

| Component | Result |
| --- | --- |
| Coordinator 2.7.1, XIAO ESP32-C6 | ESP-IDF 5.3.1 build and OTA package validation passed. Image: 662,608 bytes in a 1,572,864-byte slot (58% free). |
| Gateway 2.11.0, original T-Display | ESP-IDF 5.3.1 build and OTA package validation passed. Image: 1,553,584 bytes in a 1,966,080-byte slot (21% free). |
| Host C tests | All 13 CTest suites passed under MSVC, including control, protocol, API, display and update checks. |
| Web simulation | Playwright/Chromium assertions passed, including CS/EN switching and reload, a migrated browser profile without a preference, unchanged user names, both update targets, rejection/cancellation, device removal, startup settings and touch control at 360 px. |
| Display simulation | Production 240 × 135 rendering checked for CS → EN → CS, Czech glyphs, long names/passwords, AP/STA/offline/pairing states and bulb pages. |
| Android 1.7.0 / code 12 | All 8 Robolectric tests passed on API 35, with native phone/tablet rendering in CS/EN. Release build and lint passed (0 errors, 8 warnings). `apksigner verify --verbose --print-certs` passed and matched the existing 1.6.1 signer. `aapt dump badging` confirmed `cz.zlamp`, minSdk 26, code 12 > 11, unchanged permissions and no native ABI libraries. |

## Memory and compatibility

The gateway uses 80,408 bytes of statically allocated DRAM and 125,394 bytes of IRAM; linker regions retain 44,172 and 5,678 bytes respectively. The coordinator uses 98,650 bytes of its combined RAM region, leaving 353,462 bytes. These are linker measurements, not measurements of runtime free heap or radio stability.

Display language is a separate NVS string (`screen_lang`); the existing configuration, light, scene and bond layouts are unchanged. Missing display language defaults to `cs`. Browser preference uses local storage. Android keeps `cs`/`en` in a separate preference and preserves the existing lamp/automation stores. Existing system Bluetooth bonds are not changed by language selection.

The web integration runs against a fictional local API, including rejected/wrong-target update packages and pending off timers. No live HTTP endpoint, serial port, Bluetooth radio or Zigbee network is contacted. Previews are real renders from these simulations with fictional data.

The Android tests exercise first launch, saved-language resource recreation, preserved named scenes/groups/lamp selection, denied Bluetooth permission, Bluetooth off, opt-in service restoration, formatted resource parameters and adaptive/legacy launcher resources. UI previews were inspected at 390 × 844 and 800 × 1280. The optional service test is a simulated start request, not background execution on a Samsung phone.

## Recovery and limits

See the [firmware build/recovery guide](README.md#build-and-configure) and [Android recovery guide](android/README.md#testing-and-recovery). Installation and upgrade on physical boards/phones, BLE reconnection, real notification delivery and runtime memory under radio load were **not** retested. Preserved preferences and signatures are checked in isolation; this is not a physical APK upgrade or uninstall test. No public binary-update channel is introduced.
