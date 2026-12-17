# Z-Lamp pro Android

[English](README.md) · [Firmware a zapojení](../README.cs.md) · [Projekty Android](https://github.com/Jirkas-prog/Jirkas-prog/blob/main/android.cs.md)

**1.7.0 / versionCode 12** · `cz.zlamp` · Android 8.0+ · Bluetooth LE.

Aplikace ovládá bránu Z-Lamp přes Bluetooth: jednotlivá světla, jas, teplotu bílé, barevné kolo, skupiny, scény, časovače a nastavení IR ovladače. Nemá účet, reklamy, cloud ani oprávnění přístupu k internetu. Síť a aktualizace firmwaru otevře na webu brány v prohlížeči.

![Offline ukázka s fiktivními světly](../docs/previews/android-cs-1.7.0.webp)

## Jazyk a první připojení

Při prvním spuštění vyberte **Čeština** nebo **English**. Později volbu změníte v **Nastavení → Aplikace → Jazyk**. Ukládá se v telefonu a používají ji také oznámení, služby a dlaždice. Systémové dialogy oprávnění/párování používají jazyk Androidu. Web a displej brány mají vlastní volbu.

Klepněte na **Párovat**, povolte přístup k Bluetooth, vyberte lampu a přijměte případné systémové potvrzení. PIN, určitá vzdálenost ani otevření párování na webu nejsou potřeba. Brána obsluhuje jeden telefon současně a pamatuje si čtyři. Při smazání párování jen na jedné straně odstraňte starý záznam v Bluetooth telefonu a spárujte znovu.

Offline ukázka umožňuje prohlédnout rozhraní bez hardwaru. Fiktivní názvy v ukázce jsou v obou jazycích stejné: představují uživatelská data.

## Volitelné funkce na pozadí

- **Systémové připojování:** od Androidu 12 schválíte doprovodné zařízení; Android může aplikaci probudit při návratu uložené lampy. Samotné připojení nerozsvěcí.
- **Automatický příchod:** měří signál k bráně a při dosažení prahu jednou za spojení rozsvítí. Potvrzení lze nastavit na **0 a více celých sekund**. Nula reaguje na první vyhovující měření, vyšší hodnota vyžaduje silný signál po celou dobu. Samostatná minimální doba odpojení omezuje opakování po krátkém výpadku. Odchod nezhasíná.
- **Večer a noc:** používá místní čas telefonu při příchodu. Večer jas klesá logaritmicky, v noci může svítit jedna tlumená žárovka s časovačem. Nejde o nepřetržité stmívání již rozsvícených světel.
- **Hodiny Samsung:** po povolení přístupu k oznámením rozpoznává skutečné zvonění v nastaveném rozmezí a rozsvítí vybraná světla zvoleným jasem. Odložení neprodlužuje svícení. Text oznámení se neukládá. Začněte krátkým zkušebním budíkem; chování se může lišit podle telefonu a verze Hodin.
- **Dlaždice horní lišty:** přepíná vybraná světla bez otevření aplikace. Nevyžaduje odemčení, dostupnost lišty však řídí také telefon. Po restartu telefon jednou odemkněte. Podržením dlaždice otevřete nastavení.

Pro Příchod povolte oznámení a pro funkce na pozadí nastavte baterii na Bez omezení. Vynucené ukončení Androidem je přeruší do dalšího otevření aplikace. Nelze zaručit nepřerušený provoz při všech úsporných opatřeních výrobců telefonů.

## Časovače a data

Časovače vypnutí běží v bráně i po odpojení aplikace/webu. Samostatný časovač zachovává změny jasu/barvy, ruční vypnutí jej zruší. Noční příchodový časovač ruční ovládání dané žárovky zruší. Čekající vypnutí se po restartu brány provede po obnovení spojení se žárovkou.

Nastavení žárovek, skupin a scén je v lampě. Jazyk, oblíbené barvy a automatizace jsou v telefonu, párovací klíče spravují Android a brána. Přepnutí jazyka je nemění. Odinstalace smaže místní data aplikace, neodpáruje Zigbee žárovky. Záloha Androidu je vypnutá.

Oprávnění zahrnují Bluetooth/blízká zařízení, oprávnění polohy pro BLE hledání na Androidu 8–11 a volitelná oznámení, služby na pozadí a doprovodné zařízení. Souřadnice se nesbírají. Přístup k oznámením je volitelný a používá se jen pro zvolenou integraci Hodin Samsung.

## Sestavení a instalace

Jde o **distribuci zdrojů**. Karta Storu otevírá tento návod; neexistuje ověřený veřejný kanál aktualizací APK.

Použijte **JDK 17**, přiložený wrapper **Gradle 8.9**, Android SDK **platform 35** a **build-tools 35.0.0**. Místně nastavte `ANDROID_HOME` a `JAVA_HOME`:

```sh
cd android
./gradlew testDebugUnitTest lintDebug assembleDebug
```

Ve Windows lze použít `gradlew.bat` nebo `tools/build_android.ps1 -Sdk <sdk> -Jdk <jdk> -Gradle <gradle.bat>`. PowerShell skript používá oddělenou cestu bez diakritiky a výstupy kopíruje do ignorované složky `build/android/`. Cesty SDK, výstupy a podpisové údaje necommitujte.

Aktualizace stávající instalace vyžaduje **původní podpisový klíč**. Soukromě nastavte `ZLAMP_KEYSTORE` a `ZLAMP_STORE_PASSWORD` (alias `zlamp`) nebo použijte `tools/build_android.ps1 -Release -SigningDirectory <soukromá-složka>`. Skript vyžaduje existující klíč. `-NewSigningKey` použijte jen pro záměrně novou identitu instalace. Klíč soukromě zálohujte; nový klíč nenahradí původní při aktualizaci bez odinstalace.

Ověřené APK nainstalujte systémovým instalátorem nebo `adb install -r <apk>` na vlastní testovací zařízení. Před distribucí ověřte `aapt dump badging`, `apksigner verify --verbose --print-certs`, shodu podpisového certifikátu s minulým APK a vyšší versionCode. Soukromé klíče nezveřejňujte.

## Testování a obnova

Simulační testy pokrývají výběr jazyka, formátování prostředků, offline ukázku, chyby/oprávnění, podmínky startu služeb a ikony. Firmware a web popisuje [VALIDATION.md](../VALIDATION.md). Simulace není testem fyzického telefonu a rádia.

Pokud aktualizace nejde nainstalovat, před odinstalací ověřte ID balíčku, certifikát a versionCode. Kompatibilní novější sestavení zachová data. Odinstalace je cesta pro záměrnou změnu podpisové identity a odstraní místní nastavení i oblíbené barvy. Zapomenutý výběr lampy lze obnovit párováním; data žárovek zůstávají v bráně.

Podmínky zdrojů a oznámení součástí jsou v [hlavním návodu](../README.cs.md#podmínky-a-původ-součástí).
