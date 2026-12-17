# Changelog

## Gateway 2.11.0 / Android 1.7.0 — 2026-12-17

The Zigbee coordinator remains **2.7.1**. Firmware and Android are independent source releases in the same repository.

- Add English and Czech controls, messages and language settings to the gateway website and Android app. Each interface saves its own choice without renaming user lights, groups or scenes.
- Add a separate display-language setting and short translated T-Display status/pairing messages. Czech accents now render in the bitmap font.
- Add Android first-run language selection, a language control reachable before pairing, translated Arrival/alarm/tile messages and adaptive launcher artwork with a legacy fallback.
- Preserve the existing lamp configuration layout and Android package/signing identity. Display language uses a new NVS key; existing installations default to Czech. Android profiles without a saved language show the chooser.
- Document separate coordinator/gateway versions, build and recovery paths in English and Czech. Store cards remain source links, with no automatic APK or firmware installation channel.

See [VALIDATION.md](VALIDATION.md) for builds, simulation results and untested hardware behaviour.
