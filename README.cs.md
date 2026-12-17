# Z-Lamp

[English](README.md) · [Android](android/README.cs.md) · [Katalog projektů](https://github.com/Jirkas-prog/Jirkas-prog/blob/main/catalog.cs.md)

Lokální ovladač Zigbee světel: koordinátor Seeed Studio XIAO ESP32-C6, původní TTGO/LILYGO T-Display jako brána Wi-Fi/BLE a klient pro Android. Ovládá jas, teplotu bílé, odstín, sytost, skupiny, scény a časovače bez cloudového účtu.

| Součást | Verze | Cíl |
| --- | --- | --- |
| Koordinátor Zigbee | **2.7.1** | XIAO ESP32-C6 (`esp32c6`) |
| Brána Wi-Fi/BLE | **2.11.0** | Původní T-Display, ESP32-D0WD, ST7789 1,14″ (`esp32`) |
| Android | **1.7.0**, kód 12 | Android 8.0+ (`cz.zlamp`) |

Koordinátor nemá uživatelské rozhraní. Web, displej brány a Android mají každý vlastní uloženou volbu češtiny/angličtiny. Přepnutí nepřejmenovává světla, skupiny, scény ani sítě Wi-Fi. Profil není určen pro T-Display-S3 s jiným zapojením.

![Web s fiktivními světly](docs/previews/web-cs-2.11.0.webp)

## Připojení a ovládání

Web otevřete na IP adrese z displeje. Hotspot používá `http://192.168.4.1`; v běžné Wi-Fi použijte zobrazenou adresu této sítě. Dostupnost `.local` závisí na síti a telefonu, IP je náhradní cesta. Web nemá samostatné heslo: přístup chrání Wi-Fi nebo heslo hotspotu. Nevystavujte jej přímo internetu.

Podržení GPIO35 na 3 sekundy přepne hotspot. Při vypnutém hotspotu brána opakovaně zkouší uložené sítě podle priority a hotspot sama nezapne. Krátký stisk uspí/probudí displej. GPIO0 ovládá preset světla; podržení na 5 sekund zapne Bluetooth a zobrazí nápovědu párování.

V Androidu zvolte **Párovat**, vyberte lampu a přijměte případné systémové potvrzení. PIN, otevření párování na webu ani určitá síla signálu nejsou potřeba. Připojit lze jeden telefon současně. Párování Zigbee žárovek je samostatné: otevřete síť z webu/aplikace; dříve připojenou žárovku resetujte podporovaným postupem.

## Sestavení a nastavení

Použijte **ESP-IDF 5.3.1**. Koordinátor se sestavuje v kořeni, brána v `gateway/`; jde o různé obrazy. Před zapojením zkontrolujte [main/lamp_config.h](main/lamp_config.h) a [gateway/main/board.h](gateway/main/board.h).

| T-Display | XIAO ESP32-C6 | Účel |
| --- | --- | --- |
| GPIO21 TX | D7 / GPIO17 RX | Příkazy UART1 |
| GPIO22 RX | D6 / GPIO16 TX | Odpovědi UART1 |
| GND | GND | Společná zem |

Propojení používá **115200 baud, 8N1 a logiku 3,3 V**. Programovací konzole zůstávají volné. Desky vhodně napájejte; nepropojujte vzájemně napájecí výstupy. Volitelný NEC IR přijímač používá GPIO25 data, GPIO26 zem pro malý odběr a GPIO27 napájení přibližně 3,3 V. Musí jít o kompatibilní přijímač s demodulovaným výstupem a malým odběrem; GPIO nejsou obecné napájecí výstupy. Potenciometry nejsou potřeba.

```sh
# Prostředí ESP-IDF 5.3.1, koordinátor:
idf.py set-target esp32c6
idf.py build
# Samostatné prostředí ve složce gateway/, brána:
idf.py set-target esp32
idf.py build
```

Ve Windows použijte `tools/build.ps1 -Board coordinator` a `tools/build.ps1 -Board gateway`. Vytvářejí oddělené kopie v cestě bez diakritiky a bez výslovného `-Flash` do desek nezapisují. Android popisuje [android/README.cs.md](android/README.cs.md).

## Instalace, aktualizace a obnova

Repozitář poskytuje **zdrojové kódy**. Obě karty Storu jsou odkazy, nikoli kanály přímé automatické distribuce APK nebo firmwaru. Obrazy je potřeba sestavit; projekt neinzeruje aktualizace hotového APK.

První instalace a obnova používají USB, vygenerované argumenty zápisu a tabulku oddílů správné desky. Obrazy nezaměňujte. Balíček OTA z ověřeného sestavení připravíte podle `python tools/package_firmware.py --help`. Web aktualizuje bránu přímo a koordinátor přes UART, každou desku zvlášť. Nechte obě napájené. Nedokončený přenos neaktivuje nový obraz; nepotvrzený start může obnovit předchozí oddíl.

Před změnou oddílů nebo opravou poškozené instalace soukromě zazálohujte NVS zařízení a podpisový klíč Androidu. Běžná aktualizace zachovává nastavení; vymazání flash nebo odinstalace Androidu místní nastavení odstraní. Nezačínejte řešení chyby smazáním NVS. Když web nenaběhne, zůstává obnova přes USB. Jde o popis mechanismů, nikoli o potvrzení fyzického testu obnovy této verze.

## Ověření

```sh
cmake -S tests -B build-tests
cmake --build build-tests --config Release
ctest --test-dir build-tests -C Release --output-on-failure
# S Playwrightem pro testovací prostředí:
node tests/test_web.cjs
```

[VALIDATION.md](VALIDATION.md) rozlišuje sestavení, simulaci a fyzické testy. Webový test používá fiktivní API a skutečné lampy neoslovuje. Android obsahuje offline ukázku s fiktivními názvy.

## Podmínky a původ součástí

Repozitář neuvádí jednotnou licenci pro další distribuci projektu. Před šířením zdrojů nebo sestavení ověřte příslušná oprávnění. Součásti třetích stran mají vlastní licence; bitmapový font zachovává původní oznámení. Původ náhledů je v [store/NOTICE.txt](store/NOTICE.txt). Přihlašovací údaje, zálohy zařízení ani podpisové klíče do repozitáře nepatří.

[Projekty Jirkas-prog](https://github.com/Jirkas-prog) · [Doplňky Home Assistant](https://github.com/Jirkas-prog/home-assistant-addons)
