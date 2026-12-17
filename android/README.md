# Z-Lamp for Android

[Česky](README.cs.md) · [Firmware and wiring](../README.md) · [Android projects](https://github.com/Jirkas-prog/Jirkas-prog/blob/main/android.md)

**1.7.0 / versionCode 12** · `cz.zlamp` · Android 8.0+ · Bluetooth LE.

The app controls the Z-Lamp gateway over Bluetooth: individual lights, brightness, white temperature, colour wheel, groups, scenes, timers and the IR remote's settings. It has no account, ads, cloud service or internet permission. Network settings and firmware updates open the gateway's website in your browser.

![Offline demo with fictional lights](../docs/previews/android-en-1.7.0.webp)

## Language and first connection

Choose **Čeština** or **English** at first launch. Change this later in **Settings → Application → Language**. The choice is saved on the phone and also applies to app notifications, services and the Quick Settings tile. Android's own permission/pairing dialogs follow system settings. The gateway website and display keep their own language choices.

Tap **Pair**, allow the requested Bluetooth access, select the lamp and accept any Android confirmation. No PIN, distance limit or web pairing window is needed. The gateway accepts one connected phone at a time and remembers up to four phones. If pairing was removed on only one side, remove the obsolete phone Bluetooth entry and pair again.

Use the offline demo to explore the interface without hardware. Demo names deliberately remain the same in both languages: they represent user data, not translated labels.

## Optional background features

- **System reconnection:** on Android 12+, approve a companion-device association so Android can wake the app when the saved lamp returns. Reconnection itself does not switch lights on.
- **Automatic arrival:** measures signal to the gateway. A signal at/above the threshold turns lights on once per connection. Confirmation accepts **0 or more whole seconds**; 0 acts on the first qualifying sample. Longer confirmation requires a continuously strong signal. The separate minimum-disconnect setting avoids repeating after brief dropouts. Leaving does not turn lights off.
- **Evening and night:** uses the phone's local time on arrival. Evening brightness fades logarithmically; night can use one dim bulb with an off timer. It does not dim lights already on continuously.
- **Samsung Clock:** opt-in notification access detects actual alarm ringing within the configured hours and switches selected lights on at the chosen brightness. Snoozing does not extend the light. Notification text is not stored. Start with a short test alarm; phone/Clock versions can affect notification behaviour.
- **Quick Settings tile:** toggles selected lights without opening the app. It does not request an unlock, but lock-screen availability is also controlled by the phone. Unlock once after reboot. Hold the tile to configure it.

Allow notifications for Arrival and set battery usage to Unrestricted when using background features. Android Force stop suspends them until the app is opened again. The app cannot guarantee uninterrupted operation under every phone manufacturer's power-management policy.

## Timers and data

Off timers run in the gateway after the app/browser disconnects. Explicit off timers preserve brightness/colour changes; manual off cancels them. A night-arrival timer is cancelled by manual control of that bulb. Pending off operations resume after the gateway restarts and the bulb reconnects.

Bulb/group/scene settings live in the lamp. Language, favourites and automation preferences live on the phone; Bluetooth bonds are maintained by Android and the gateway. App language changes preserve all of these. Uninstalling removes app-local settings; it does not unpair Zigbee bulbs. Android backup is disabled.

Permissions are limited to Bluetooth/nearby-device access, legacy Location permission for BLE scans on Android 8–11, optional notifications and background/companion operation. Location coordinates are not collected. Notification-listener access is optional and used only for the selected Samsung Clock integration.

## Build and install

This is a **source distribution**. The Store card opens these instructions; there is no verified public APK update feed.

Use **JDK 17**, the included **Gradle 8.9** wrapper, Android SDK **platform 35** and **build-tools 35.0.0**. Set `ANDROID_HOME` and `JAVA_HOME` locally, then:

```sh
cd android
./gradlew testDebugUnitTest lintDebug assembleDebug
```

Windows can use `gradlew.bat` or `tools/build_android.ps1 -Sdk <sdk> -Jdk <jdk> -Gradle <gradle.bat>`. The PowerShell helper stages source into an isolated ASCII path and copies outputs to ignored `build/android/`. Do not commit SDK paths, build outputs or signing material.

Release builds need the **original signing key** to update an existing installation. Supply `ZLAMP_KEYSTORE` and `ZLAMP_STORE_PASSWORD` privately (alias `zlamp`), or use `tools/build_android.ps1 -Release -SigningDirectory <private-directory>`. The helper requires an existing key; `-NewSigningKey` is only for a deliberately new installation identity. Keep a private backup. A new key cannot update an old signed installation without uninstalling it.

Install your verified APK using Android's package installer or `adb install -r <apk>` on your own test device. Before distribution, inspect `aapt dump badging` and `apksigner verify --verbose --print-certs`, compare the signing certificate with the previous APK and require a higher versionCode. Do not publish private signing keys.

## Testing and recovery

Unit/UI simulation tests cover language selection, resource formatting, offline demo, permission/error messages, service startup conditions and launcher resources. Firmware/web checks are described in [VALIDATION.md](../VALIDATION.md). Simulation is not a physical phone/radio test.

If an update cannot install, check package ID, signing certificate and versionCode before uninstalling. Reinstalling a compatible newer build preserves app data. Uninstalling is the recovery route for an intentionally different signing identity and deletes local preferences/favourites. Forgotten lamp selection can be restored by pairing again; bulb data remains in the gateway.

For source terms and component notices, see the [project README](../README.md#use-and-source-notices).
