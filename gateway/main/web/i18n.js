'use strict';
// Built-in mode descriptions are UI metadata. Saved scene names are never translated.
const ZLampModesEn = [
  ['Smooth rainbow','The whole colour wheel, without white.'],
  ['Colour steps','Six saturated colours change without blending.'],
  ['Colour breathing','Colour dims, brightens and moves to the next hue.'],
  ['Colour flash','Alternates saturated colours and darkness.'],
  ['Disco','Jumps between contrasting colours.'],
  ['Party rhythm','Colour flashes with varying brightness and pauses.'],
  ['Blue and pink','Smooth transitions between two saturated hues.'],
  ['Sunset','Red, orange and purple.'],
  ['Northern lights','Green, cyan and violet.'],
  ['Ocean','Calm changes between blue and cyan.'],
  ['Fire','Warm colours with irregular brightness.'],
  ['Colour chase','A bright light travels through bulbs in the chosen order.'],
  ['Custom palette','Two to eight custom colours in a repeating loop.']
];

const ZLampLanguage = (() => {
  const messages = {"timer_range": ["Zadej 1–1440 minut.", "Enter 1–1440 minutes."],"edit": ["Upravit", "Edit"], "run": ["Spustit", "Run"], "edit_group": ["Upravit skupinu", "Edit group"], "no_action": ["Bez akce", "No action"],
  "w000": [
    "Hue Lamp · vlastní světlo",
    "Hue Lamp · your own light"
  ],
  "w001": [
    "Světlo podle tebe",
    "Light your way"
  ],
  "w002": [
    "Lokální ovládání",
    "Local control"
  ],
  "w003": [
    "Stránky",
    "Pages"
  ],
  "w004": [
    "Světla",
    "Lights"
  ],
  "w005": [
    "Skupiny",
    "Groups"
  ],
  "w006": [
    "Scény",
    "Scenes"
  ],
  "w007": [
    "Ovladač",
    "Remote"
  ],
  "w008": [
    "Nastavení",
    "Settings"
  ],
  "w009": [
    "Aktualizace",
    "Updates"
  ],
  "w010": [
    "TVŮJ PROSTOR",
    "YOUR SPACE"
  ],
  "w011": [
    "Každé světlo má náladu.",
    "Every light has a mood."
  ],
  "w012": [
    "Načítám světla…",
    "Loading lights…"
  ],
  "w013": [
    "＋ Přidat žárovku",
    "＋ Add bulb"
  ],
  "w014": [
    "Párování",
    "Pairing"
  ],
  "w015": [
    "Žárovku nech pod napětím a poblíž XIAO. Pokud je připojená k Hue Bridge, nejdřív ji resetuj pomocí Hue aplikace nebo ovladače. Tady otevřeš síť pro připojení.",
    "Keep the bulb powered and near XIAO. If it is connected to a Hue Bridge, reset it first using the Hue app or remote. Open this network here to let it join."
  ],
  "w016": [
    "Otevřít na 3 minuty",
    "Open for 3 minutes"
  ],
  "w017": [
    "Zavřít párování",
    "Close pairing"
  ],
  "w018": [
    "Zatím tu nejsou žádné žárovky. Začni tlačítkem Přidat žárovku.",
    "No bulbs yet. Start with Add bulb."
  ],
  "w019": [
    "OVLÁDÁNÍ",
    "CONTROLS"
  ],
  "w020": [
    "Co nastavujeme",
    "Control target"
  ],
  "w021": [
    "Všechny žárovky",
    "All bulbs"
  ],
  "w022": [
    "Světlo",
    "Light"
  ],
  "w023": [
    "Zapnout",
    "Turn on"
  ],
  "w024": [
    "Vypnout",
    "Turn off"
  ],
  "w025": [
    "Jas",
    "Brightness"
  ],
  "w026": [
    "Teplota bílé",
    "White temperature"
  ],
  "w027": [
    "Barva",
    "Colour"
  ],
  "w028": [
    "Bílá",
    "White"
  ],
  "w029": [
    "Plná barva",
    "Full colour"
  ],
  "w030": [
    "Barevné kolo. Odstín a sytost lze nastavit také posuvníky níže.",
    "Colour wheel. Hue and saturation can also be adjusted with the sliders below."
  ],
  "w031": [
    "Odstín",
    "Hue"
  ],
  "w032": [
    "Sytost",
    "Saturation"
  ],
  "w033": [
    "Střed kola je bílá zvolené teploty, okraj plně sytá barva. Teplota ovlivňuje příměs bílé, při 100 % sytosti se neuplatňuje. Náhled na obrazovce je orientační.",
    "The centre is white at the selected temperature; the edge is fully saturated colour. Temperature affects the mixed white and has no effect at 100 % saturation. The screen preview is approximate."
  ],
  "w034": [
    "Připraveno",
    "Ready"
  ],
  "w035": [
    "Nastavení zařízení",
    "Device settings"
  ],
  "w036": [
    "Časovač vypnutí",
    "Off timer"
  ],
  "w037": [
    "Odpočet běží v lampě. Telefon i web můžeš odpojit.",
    "The timer runs in the lamp. You can disconnect your phone and browser."
  ],
  "w038": [
    "Žárovky nebo skupina",
    "Bulbs or group"
  ],
  "w039": [
    "Vypnout za (minuty)",
    "Switch off after (minutes)"
  ],
  "w040": [
    "Nastavit časovač",
    "Set timer"
  ],
  "w041": [
    "Zrušit časovač výběru",
    "Cancel timer for selection"
  ],
  "w042": [
    "Nastavení časovače samo nerozsvěcí. Jas a barvu můžeš dál měnit; ruční vypnutí časovač zruší. Po restartu Wi-Fi desky se čekající vypnutí provede hned po obnovení spojení se žárovkou. Časovač skupiny se při uložení vztáhne na její současné žárovky, displej má vlastní uspávání.",
    "Setting a timer does not turn lights on. You can still change brightness and colour; switching off manually cancels the timer. After a Wi-Fi board restart, pending switch-offs run as soon as the bulb reconnects. A group timer applies to the bulbs in that group when saved. The display has its own sleep timer."
  ],
  "w043": [
    "Zavřít nastavení zařízení",
    "Close device settings"
  ],
  "w044": [
    "Zavřít",
    "Close"
  ],
  "w045": [
    "Název zařízení",
    "Device name"
  ],
  "w046": [
    "Uložit název",
    "Save name"
  ],
  "w047": [
    "Zapnuto",
    "On"
  ],
  "w048": [
    "Jas (%)",
    "Brightness (%)"
  ],
  "w049": [
    "Teplota bílé (K)",
    "White temperature (K)"
  ],
  "w050": [
    "Odstín (°)",
    "Hue (°)"
  ],
  "w051": [
    "Sytost (%)",
    "Saturation (%)"
  ],
  "w052": [
    "Použít hodnoty světla",
    "Apply light values"
  ],
  "w053": [
    "Chování žárovky",
    "Bulb behaviour"
  ],
  "w054": [
    "Délka přechodu (s)",
    "Transition duration (s)"
  ],
  "w055": [
    "Podání barev",
    "Colour rendering"
  ],
  "w056": [
    "Nativní rozsah žárovky",
    "Bulb's native gamut"
  ],
  "w057": [
    "Kompatibilní XY / sRGB",
    "Compatible XY / sRGB"
  ],
  "w058": [
    "Nativní režim při 100 % sytosti posílá maximum žárovky. XY použij u světel bez podpory odstínu a sytosti. Přechod platí pro jas a barvu, ne pro samotné zapnutí a vypnutí.",
    "At 100 % saturation, native mode requests the bulb's maximum saturation. Use XY for lights without hue/saturation support. The transition applies to brightness and colour, not to on/off itself."
  ],
  "w059": [
    "Uložit chování",
    "Save behaviour"
  ],
  "w060": [
    "Najít žárovku · 3 s",
    "Identify bulb · 3 s"
  ],
  "w061": [
    "Režim obrazovky, uspávání a jas stavového zobrazení nastavíš v Nastavení → Displej",
    "Configure screen mode, sleep and status brightness in Settings → Display"
  ],
  "w062": [
    "noc.",
    "night."
  ],
  "w063": [
    "Nastavení displeje",
    "Display settings"
  ],
  "w064": [
    "Po běžném zapnutí",
    "After a normal switch-on"
  ],
  "w065": [
    "Platí pro ON po předchozím vypnutí. W, barvy, scény a preset tlačítka mají vlastní hodnoty.",
    "Applies to ON after switching off. W, colours, scenes and the button preset use their own values."
  ],
  "w066": [
    "Zapnout s…",
    "Turn on with…"
  ],
  "w067": [
    "Posledním jasem a barvou",
    "Last brightness and colour"
  ],
  "w068": [
    "Vlastním výchozím nastavením",
    "Custom defaults"
  ],
  "w069": [
    "Převzít současné světlo",
    "Copy current light"
  ],
  "w070": [
    "Uložit běžné zapnutí",
    "Save normal switch-on"
  ],
  "w071": [
    "Po přivedení napájení",
    "After power is supplied"
  ],
  "w072": [
    "Ukládá se přímo do žárovky a funguje i bez ovladače. Výsledek zápisu se ověří přečtením ze žárovky.",
    "Saved directly in the bulb and works without the controller. The write is verified by reading the bulb back."
  ],
  "w073": [
    "Po výpadku elektřiny",
    "After a power cut"
  ],
  "w074": [
    "Neměnit nastavení žárovky",
    "Keep the bulb's settings"
  ],
  "w075": [
    "Zůstat vypnutá",
    "Stay off"
  ],
  "w076": [
    "Obnovit poslední stav včetně ON/OFF",
    "Restore the last state including ON/OFF"
  ],
  "w077": [
    "Zapnout s posledním jasem a barvou",
    "Turn on with last brightness and colour"
  ],
  "w078": [
    "Zapnout s vlastním nastavením",
    "Turn on with custom settings"
  ],
  "w079": [
    "Sytost 0 % použije teplotu bílé. Barevný start Hue používá XY; může se mírně lišit od běžného nativního podání barev. Volba „Neměnit“ ponechá nastavení, které už žárovka má.",
    "0 % saturation uses white temperature. Hue colour startup uses XY and may differ slightly from normal native colour rendering. “Keep” leaves the bulb's existing settings unchanged."
  ],
  "w080": [
    "Uložit do žárovky",
    "Save to bulb"
  ],
  "w081": [
    "Odebrání zařízení",
    "Remove device"
  ],
  "w082": [
    "Odpárování požádá zapnutou žárovku o opuštění sítě. Po jejím potvrzení se odstraní i ze skupin.",
    "Unpairing asks a powered bulb to leave the network. After confirmation, it is also removed from groups."
  ],
  "w083": [
    "Odpárovat žárovku",
    "Unpair bulb"
  ],
  "w084": [
    "Force remove odstraní záznam z ovladače i bez odpovědi. Žárovku na dálku neresetuje; před novým párováním ji může být nutné resetovat.",
    "Force remove deletes the controller's record without a response. It does not reset the bulb remotely; a reset may be needed before pairing again."
  ],
  "w085": [
    "Force remove",
    "Force remove"
  ],
  "w086": [
    "SPOLEČNÁ NÁLADA",
    "A SHARED MOOD"
  ],
  "w087": [
    "Skupiny světel.",
    "Light groups."
  ],
  "w088": [
    "Ovládej několik žárovek jedním pohybem. Přidat můžeš i displej.",
    "Control several bulbs with one gesture. You can include the display too."
  ],
  "w089": [
    "＋ Nová skupina",
    "＋ New group"
  ],
  "w090": [
    "Nová skupina",
    "New group"
  ],
  "w091": [
    "Název",
    "Name"
  ],
  "w092": [
    "Členové skupiny",
    "Group members"
  ],
  "w093": [
    "Uložit skupinu",
    "Save group"
  ],
  "w094": [
    "Zrušit",
    "Cancel"
  ],
  "w095": [
    "Smazat skupinu",
    "Delete group"
  ],
  "w096": [
    "BARVY V POHYBU",
    "COLOURS IN MOTION"
  ],
  "w097": [
    "Scény pro celý prostor.",
    "Scenes for your space."
  ],
  "w098": [
    "12 hotových režimů nebo tvoje vlastní paleta. Barevné cykly jsou vždy bez bílé.",
    "12 built-in modes or your own palette. Colour cycles never include white."
  ],
  "w099": [
    "＋ Nová scéna",
    "＋ New scene"
  ],
  "w100": [
    "Žádná scéna neběží.",
    "No scene is running."
  ],
  "w101": [
    "Ukončit cyklus",
    "Stop cycle"
  ],
  "w102": [
    "Nová scéna",
    "New scene"
  ],
  "w103": [
    "Název scény",
    "Scene name"
  ],
  "w104": [
    "Režim",
    "Mode"
  ],
  "w105": [
    "Jas scény (%)",
    "Scene brightness (%)"
  ],
  "w106": [
    "Výdrž každého kroku (s)",
    "Hold each step (s)"
  ],
  "w107": [
    "Přechod do dalšího kroku (s)",
    "Transition to next step (s)"
  ],
  "w108": [
    "Výdrž + přechod tvoří jeden krok, nejméně 0,5 s. Nulový přechod znamená okamžitou změnu. Poslední barva se vrací k první. Během scény se používá toto časování místo přechodu nastaveného u žárovky.",
    "Hold + transition make one step, at least 0.5 s. A zero transition changes instantly. The last colour returns to the first. Scenes use this timing instead of each bulb's configured transition."
  ],
  "w109": [
    "Tvoje paleta · 2 až 8 barev",
    "Your palette · 2 to 8 colours"
  ],
  "w110": [
    "＋ Přidat barvu",
    "＋ Add colour"
  ],
  "w111": [
    "Barvy jsou plně syté. Měnit můžeš odstín i pořadí; bílá ani šedá se do cyklu nepřidávají.",
    "Colours are fully saturated. Change their hue and order; white and grey are never added to the cycle."
  ],
  "w112": [
    "Světla pro tuto scénu",
    "Lights for this scene"
  ],
  "w113": [
    "Aktuální cíl IR ovladače",
    "Current IR remote target"
  ],
  "w114": [
    "Vlastní seznam a pořadí světel",
    "Custom list and order of lights"
  ],
  "w115": [
    "Každé světlo začne o jeden krok dál",
    "Each light starts one step further along"
  ],
  "w116": [
    "Přidat světlo do scény",
    "Add a light to the scene"
  ],
  "w117": [
    "Přidat světlo",
    "Add light"
  ],
  "w118": [
    "Přidat všechny žárovky",
    "Add all bulbs"
  ],
  "w119": [
    "Všichni stejný krok",
    "Start all at the same step"
  ],
  "w120": [
    "Rozložit podle pořadí",
    "Stagger by order"
  ],
  "w121": [
    "Počáteční krok 1 znamená první barvu. Pro dvě barvy dej první žárovce krok 1 a druhé krok 2: barvy si budou vyměňovat. Vyšší kroky se opakují v cyklu. Šipky určují pořadí světel, také pro režim Barevný běžec.",
    "Starting step 1 means the first colour. For two colours, set the first bulb to step 1 and the second to step 2: they will swap colours. Higher steps wrap around the cycle. Arrows set the light order, including for Colour chase."
  ],
  "w122": [
    "Uložit scénu",
    "Save scene"
  ],
  "w123": [
    "Smazat scénu",
    "Delete scene"
  ],
  "w124": [
    "VŠECHNO PRO IR",
    "EVERYTHING FOR IR"
  ],
  "w125": [
    "Dálkový ovladač.",
    "Remote control."
  ],
  "w126": [
    "Jeho světla, stupně jasu, bílá, scény a naučená tlačítka na jednom místě.",
    "Its lights, brightness steps, white, scenes and learned buttons in one place."
  ],
  "w127": [
    "Infračervený ovladač · 24 tlačítek",
    "Infrared remote · 24 buttons"
  ],
  "w128": [
    "Přijímač: GPIO25 data, GPIO26 zem, GPIO27 napájení přibližně 3,3 V. Vyžaduje přijímač pro 3,3 V s demodulovaným výstupem. Funguje i bez Wi‑Fi. Podporován je protokol NEC.",
    "Receiver: GPIO25 data, GPIO26 ground, GPIO27 approximately 3.3 V power. Requires a 3.3 V receiver with demodulated output. Works without Wi-Fi. Supports the NEC protocol."
  ],
  "w129": [
    "Ovládat světla přes IR",
    "Control lights with IR"
  ],
  "w130": [
    "Světla ovladače",
    "Remote's lights"
  ],
  "w131": [
    "Vyber jednotlivá světla",
    "Select individual lights"
  ],
  "w132": [
    "Uložit IR ovladač",
    "Save IR remote"
  ],
  "w133": [
    "W použije vlastní uložený jas a teplotu bílé. Jas ± má nastavitelnou logaritmickou stupnici; ve scéně mění její celkový jas a nechá ji běžet. U běžné skupiny se jas odvozuje od prvního člena. Barvy a ON mohou probudit vybraný displej.",
    "W uses its saved brightness and white temperature. Brightness ± uses an adjustable logarithmic scale; during a scene it changes overall brightness without stopping the scene. Normal groups take brightness from the first member. Colours and ON can wake a selected display."
  ],
  "w134": [
    "Naučit tlačítka jiného NEC ovladače",
    "Learn buttons from another NEC remote"
  ],
  "w135": [
    "Vyber tlačítko níže a do 20 s stiskni odpovídající tlačítko na ovladači. Při učení se světla nemění; kód se uloží automaticky.",
    "Select a button below and press the corresponding remote button within 20 s. Learning does not change the lights; the code is saved automatically."
  ],
  "w136": [
    "Zrušit učení",
    "Cancel learning"
  ],
  "w137": [
    "Obnovit výchozí kódy",
    "Restore default codes"
  ],
  "w138": [
    "Čtyři efektová tlačítka spustí přiřazené scény pouze pro světla povolená tomuto ovladači. OFF, W nebo volba barvy během scény ovládá její účastníky a ukončí cyklus. Příkaz z webu a preset scénu také ukončí. Scény se po restartu samy nespouštějí. IR nikdy nezapíná hotspot.",
    "The four effect buttons run assigned scenes only on lights allowed for this remote. OFF, W or a colour selection controls scene participants and ends the cycle. Web commands and the preset also stop scenes. Scenes do not resume automatically after a restart. IR never enables the hotspot."
  ],
  "w139": [
    "Co dělají tlačítka ovladače",
    "Remote button actions"
  ],
  "w140": [
    "Bílá · W",
    "White · W"
  ],
  "w141": [
    "Jas bílé (%)",
    "White brightness (%)"
  ],
  "w142": [
    "Jas + / −",
    "Brightness + / −"
  ],
  "w143": [
    "Stupnice",
    "Scale"
  ],
  "w144": [
    "Doporučená od 1 %",
    "Recommended, from 1 %"
  ],
  "w145": [
    "Vlastní jasy jednotlivých kroků",
    "Custom brightness for each step"
  ],
  "w146": [
    "Počet stupňů jasu",
    "Number of brightness steps"
  ],
  "w147": [
    "Změna počtu předvyplní novou stupnici. Ve vlastním režimu pak uprav jednotlivé jasy (1–100 %, vždy vzestupně).",
    "Changing the count fills in a new scale. In custom mode, edit individual brightness levels (1–100 %, always increasing)."
  ],
  "w148": [
    "Násobně odstupňované hodnoty: jemnější změny při nízkém jasu, větší při vysokém. Minimum zůstává rozsvícené; k vypnutí slouží OFF. Držení tlačítka postupuje po stupních.",
    "Multiplicative spacing: finer changes at low brightness and larger changes at high brightness. The minimum stays on; use OFF to switch off. Holding a button moves through the steps."
  ],
  "w149": [
    "Čtyři tlačítka scén",
    "Four scene buttons"
  ],
  "w150": [
    "Scény vytvoříš na kartě Scény. Na ovladačích s jiným potiskem přiřaď fyzické tlačítko pomocí učení IR kódu.",
    "Create scenes on the Scenes tab. For remotes with different labels, assign physical buttons by learning their IR codes."
  ],
  "w151": [
    "Uložit tlačítka",
    "Save buttons"
  ],
  "w152": [
    "BEZ USB KABELU",
    "WITHOUT A USB CABLE"
  ],
  "w153": [
    "Aktualizace desek.",
    "Board updates."
  ],
  "w154": [
    "Každou desku aktualizuj zvlášť. C6 dostane firmware přes propojení UART.",
    "Update each board separately. C6 receives firmware over the UART connection."
  ],
  "w155": [
    "Nainstalované verze",
    "Installed versions"
  ],
  "w156": [
    "Průběh aktualizace",
    "Update progress"
  ],
  "w157": [
    "Zrušit přenos",
    "Cancel transfer"
  ],
  "w158": [
    "Nahrát nový firmware",
    "Upload new firmware"
  ],
  "w159": [
    "Deska",
    "Board"
  ],
  "w160": [
    "T‑Display · Wi‑Fi a web",
    "T‑Display · Wi‑Fi and web"
  ],
  "w161": [
    "XIAO C6 · Zigbee",
    "XIAO C6 · Zigbee"
  ],
  "w162": [
    "Zdroj",
    "Source"
  ],
  "w163": [
    "Soubor z telefonu nebo počítače",
    "File from phone or computer"
  ],
  "w164": [
    "Stáhnout z internetu (HTTPS)",
    "Download from the internet (HTTPS)"
  ],
  "w165": [
    "Balíček firmwaru (.zota)",
    "Firmware package (.zota)"
  ],
  "w166": [
    "HTTPS adresa balíčku",
    "HTTPS package address"
  ],
  "w167": [
    "Použij balíček určený této sestavě. Kontroluje se cílová deska, velikost, SHA‑256 i obraz firmwaru. Přenos do C6 trvá několik minut. Během instalace je ovládání světel pozastavené. Web musí být dostupný ve stejné síti; vzdálený přístup sám nezapíná.",
    "Use a package intended for this setup. Target board, size, SHA-256 and firmware image are checked. Transfer to C6 takes several minutes. Light control pauses during installation. The website must be reachable on the same network; this does not enable remote access."
  ],
  "w168": [
    "Instalovat firmware",
    "Install firmware"
  ],
  "w169": [
    "HTTPS musí vést přímo na soubor (povolena jsou HTTPS přesměrování). Aktualizace se nespouštějí automaticky. Při přerušeném přenosu zůstává původní firmware; během zápisu nech obě desky napájené.",
    "HTTPS must link directly to the file (HTTPS redirects are allowed). Updates never start automatically. An interrupted transfer leaves the original firmware active; keep both boards powered during installation."
  ],
  "w170": [
    "DROBNÁ VYLADĚNÍ",
    "FINISHING TOUCHES"
  ],
  "w171": [
    "Nastavení sestavy.",
    "Setup settings."
  ],
  "w172": [
    "Bluetooth · telefon",
    "Bluetooth · phone"
  ],
  "w173": [
    "Načítám Bluetooth…",
    "Loading Bluetooth…"
  ],
  "w174": [
    "Párování bez PINu je dostupné vždy, když je Bluetooth zapnuté.",
    "PIN-free pairing is always available when Bluetooth is enabled."
  ],
  "w175": [
    "Vypnout Bluetooth",
    "Disable Bluetooth"
  ],
  "w176": [
    "Otevři aplikaci",
    "Open the"
  ],
  "w177": [
    "a stiskni",
    "app and tap"
  ],
  "w178": [
    "Párovat",
    "Pair"
  ],
  "w179": [
    "Klepni na svoji lampu v seznamu.",
    "Tap your lamp in the list."
  ],
  "w180": [
    "Připojení proběhne bez PINu. Případné potvrzení Androidu přijmi.",
    "Connect without a PIN. Accept any Android confirmation."
  ],
  "w181": [
    "Web, tlačítko na desce ani minimální síla signálu nejsou pro párování potřeba. Připojený může být jeden telefon. Ukládají se čtyři telefony; při přidání dalšího se nahradí nejstarší párování.",
    "Pairing does not require the website, a board button or a minimum signal strength. One phone can be connected. Four phones are remembered; adding another replaces the oldest pairing."
  ],
  "w182": [
    "Podržením GPIO0 pět sekund lze zapnout Bluetooth a ukázat nápovědu na displeji. Krátký stisk dál ovládá preset. Bluetooth hotspot nezapíná; během aktualizace firmwaru se dočasně pozastaví.",
    "Hold GPIO0 for five seconds to enable Bluetooth and show help on the display. A short press still controls the preset. Bluetooth does not enable the hotspot; it pauses temporarily during firmware updates."
  ],
  "w183": [
    "Zapomenout všechny telefony",
    "Forget all phones"
  ],
  "w184": [
    "Displej",
    "Display"
  ],
  "w185": [
    "noc",
    "night"
  ],
  "w186": [
    "Krátký stisk GPIO35 zhasne nebo probudí obrazovku. Podržení 3 s přepne hotspot. Uspání displeje Wi‑Fi nemění.",
    "A short press of GPIO35 turns the screen off or wakes it. Hold for 3 s to toggle the hotspot. Display sleep does not affect Wi-Fi."
  ],
  "w187": [
    "Jazyk displeje",
    "Display language"
  ],
  "w188": [
    "Rozsvítit displej po zapnutí desky",
    "Turn the display on at board startup"
  ],
  "w189": [
    "Automaticky zhasnout po (s)",
    "Automatically turn off after (s)"
  ],
  "w190": [
    "120 = dvě minuty. 0 = bez časovače. Platí i pro režim lampičky.",
    "120 = two minutes. 0 = no timer. Also applies to lamp mode."
  ],
  "w191": [
    "Stav a připojení",
    "Status and connection"
  ],
  "w192": [
    "Barevná lampička",
    "Coloured lamp"
  ],
  "w193": [
    "Jas stavové obrazovky (%)",
    "Status screen brightness (%)"
  ],
  "w194": [
    "Spící displej probudíš tlačítkem. Příkaz z webu ani skupiny jej sám nerozsvítí. Fyzické tlačítko presetu jej rozsvítit může. Stavové stránky se střídají automaticky.",
    "Wake a sleeping display using its button. Web and group commands do not wake it automatically. The physical preset button can wake it. Status pages rotate automatically."
  ],
  "w195": [
    "Uložit displej",
    "Save display"
  ],
  "w196": [
    "Preset tlačítka GPIO0",
    "GPIO0 button preset"
  ],
  "w197": [
    "První stisk rozsvítí zvolený cíl do tohoto presetu. Pokud už některý člen svítí, stisk celý cíl zhasne. Funguje i bez Wi‑Fi.",
    "The first press turns the selected target on with this preset. If any member is already on, pressing turns the whole target off. Works without Wi-Fi."
  ],
  "w198": [
    "Cíl tlačítka",
    "Button target"
  ],
  "w199": [
    "Displej vybraný přímo nebo ve skupině se tímto fyzickým tlačítkem také probudí. Jeho časovač zůstává platný.",
    "A display selected directly or through a group also wakes when this physical button is pressed. Its timer still applies."
  ],
  "w200": [
    "Uložit preset",
    "Save preset"
  ],
  "w201": [
    "Síťový název zařízení",
    "Device network name"
  ],
  "w202": [
    "Alias zařízení",
    "Device alias"
  ],
  "w203": [
    "1–32 písmen bez diakritiky, číslic nebo pomlček. Pomlčka nesmí být na začátku ani na konci. Příklad: Z-lamp → http://z-lamp.local. Změna platí po restartu. Název hotspotu se nastavuje zvlášť.",
    "1–32 ASCII letters, digits or hyphens. A hyphen cannot be first or last. Example: Z-lamp → http://z-lamp.local. Takes effect after a restart. The hotspot name is separate."
  ],
  "w204": [
    "Uložit alias",
    "Save alias"
  ],
  "w205": [
    "Známé Wi‑Fi podle priority",
    "Known Wi-Fi networks by priority"
  ],
  "w206": [
    "Hotspot vypneš podržením GPIO35 na 3 s. Deska pak zkouší sítě shora dolů. Když žádná neodpoví, zkouší je dál. Hotspot se sám nezapne.",
    "Hold GPIO35 for 3 s to turn off the hotspot. The board then tries networks from top to bottom. If none responds, it keeps trying. The hotspot never starts automatically."
  ],
  "w207": [
    "＋ Přidat síť",
    "＋ Add network"
  ],
  "w208": [
    "Nejvýše 5 sítí, 2,4 GHz s osobním heslem WPA2/WPA3. Přihlášení účtem (např. eduroam) ani webovým portálem tato verze neumí. Po připojení zůstává v dané síti až do výpadku.",
    "Up to 5 networks, 2.4 GHz with a personal WPA2/WPA3 password. Account login (such as eduroam) and captive portals are not supported. Once connected, it stays on that network until the connection is lost."
  ],
  "w209": [
    "Uložit pořadí sítí",
    "Save network order"
  ],
  "w210": [
    "Ruční hotspot",
    "Manual hotspot"
  ],
  "w211": [
    "Název hotspotu",
    "Hotspot name"
  ],
  "w212": [
    "Heslo hotspotu",
    "Hotspot password"
  ],
  "w213": [
    "Zapíná a vypíná se pouze podržením GPIO35 na 3 s; poslední volba platí i po restartu. Zapnutý hotspot nahradí připojení ke známé Wi‑Fi. Heslo: 8–63 znaků bez diakritiky. Změna názvu a hesla platí po restartu.",
    "Only holding GPIO35 for 3 s toggles it; the last choice survives a restart. The hotspot replaces the known Wi-Fi connection. Password: 8–63 ASCII characters. Name and password changes take effect after a restart."
  ],
  "w214": [
    "Uložit hotspot",
    "Save hotspot"
  ],
  "w215": [
    "Spojení",
    "Connection"
  ],
  "w216": [
    "restart",
    "restart"
  ],
  "w217": [
    "Stavy žárovek se načítají zpět přes Zigbee. Po příkazu může aktualizace několik sekund trvat.",
    "Bulb states are read back over Zigbee. Updating after a command may take several seconds."
  ],
  "w218": [
    "Restartuje se jen T‑Display. Spárované žárovky a uložené skupiny zůstanou zachované.",
    "Only T-Display restarts. Paired bulbs and saved groups are preserved."
  ],
  "w219": [
    "Restartovat T‑Display",
    "Restart T-Display"
  ],
  "w220": [
    "Lokálně. Bez cloudu.",
    "Local. No cloud."
  ],
  "w221": [
    "XIAO neodpovídá. Zkontroluj napájení a propojení TX/RX.",
    "XIAO is not responding. Check power and TX/RX wiring."
  ],
  "w222": [
    "XIAO příkaz nepotvrdilo. Zkontroluj spojení a zkus to znovu.",
    "XIAO did not confirm the command. Check the connection and try again."
  ],
  "w223": [
    "Zkontroluj hodnoty. Heslo Wi‑Fi musí mít 8–63 znaků; názvy nejvýše 32 bajtů.",
    "Check the values. Wi-Fi passwords need 8–63 characters; names allow up to 32 bytes."
  ],
  "w224": [
    "Název musí mít 1–32 bajtů (česká písmena mohou zabírat dva).",
    "The name must contain 1–32 bytes (accented letters may take two)."
  ],
  "w225": [
    "Zadej název a vyber alespoň jedno světlo.",
    "Enter a name and select at least one light."
  ],
  "w226": [
    "Můžeš vytvořit nejvýše 8 skupin.",
    "You can create up to 8 groups."
  ],
  "w227": [
    "Nejsou vybrané žádné žárovky.",
    "No bulbs selected."
  ],
  "w228": [
    "Tento cíl už neexistuje.",
    "This target no longer exists."
  ],
  "w229": [
    "Žárovka už není v síti.",
    "The bulb is no longer on the network."
  ],
  "w230": [
    "Alias musí mít 1–32 písmen bez diakritiky, číslic nebo pomlček; pomlčka nesmí být první ani poslední.",
    "An alias needs 1–32 ASCII letters, digits or hyphens; a hyphen cannot be first or last."
  ],
  "w231": [
    "Příkaz se nepodařil.",
    "The command failed."
  ],
  "w232": [
    "Vlastní výběr žárovek",
    "Custom bulb selection"
  ],
  "w233": [
    "Tato funkce vyžaduje nový firmware v XIAO C6.",
    "This feature requires newer XIAO C6 firmware."
  ],
  "w234": [
    "Žárovka příkaz nepřijala. Podrobnost je ve stavu spojení.",
    "The bulb did not accept the command. See the connection status for details."
  ],
  "w235": [
    "Žárovka nepotvrdila odpárování. Zůstává v seznamu. Zapni její napájení a zkus to znovu, nebo použij Force remove.",
    "The bulb did not confirm unpairing and remains listed. Power it on and retry, or use Force remove."
  ],
  "w236": [
    "Žárovka odmítla odpárování. Zůstává v seznamu.",
    "The bulb rejected unpairing and remains listed."
  ],
  "w237": [
    "Barevná plocha displeje je dekorativní lampička. Je-li displej uspaný, probuď jej bočním tlačítkem.",
    "The display's coloured surface is a decorative lamp. Wake a sleeping display using its side button."
  ],
  "w238": [
    "Posuvníky ukazují poslední požadované hodnoty. Karta světla ukazuje stav načtený ze žárovky.",
    "Sliders show the last requested values. The light card shows the state read from the bulb."
  ],
  "w239": [
    "Posuvníky nejsou průměrem skupiny. Změna odešle pouze daný parametr všem vybraným členům.",
    "Sliders do not show a group average. A change sends only that parameter to all selected members."
  ],
  "w240": [
    "Obrazovka je vzhůru",
    "Screen is awake"
  ],
  "w241": [
    "Obrazovka spí · probuď tlačítkem",
    "Screen asleep · wake with button"
  ],
  "w242": [
    "Zigbee · ",
    "Zigbee · "
  ],
  "w243": [
    "Nedostupná · ",
    "Unavailable · "
  ],
  "w244": [
    "Odpárovávám…",
    "Unpairing…"
  ],
  "w245": [
    "Odpárování selhalo",
    "Unpairing failed"
  ],
  "w246": [
    "Offline",
    "Offline"
  ],
  "w247": [
    "Čeká na stav",
    "Waiting for state"
  ],
  "w248": [
    "Spí",
    "Asleep"
  ],
  "w249": [
    "Stavový režim",
    "Status mode"
  ],
  "w250": [
    "Svítí · ",
    "On · "
  ],
  "w251": [
    "Zhasnuto",
    "Off"
  ],
  "w252": [
    "Nastavení: ",
    "Settings: "
  ],
  "w253": [
    "Ještě žádné skupiny. Vytvoř si třeba „Večer“ nebo „Pracovna“.",
    "No groups yet. Create one such as “Evening” or “Study”."
  ],
  "w254": [
    "Ovládat",
    "Control"
  ],
  "w255": [
    " · ovládání světla",
    " · light control"
  ],
  "w256": [
    "Aktivní: {0} · http://{1}.local{2}",
    "Active: {0} · http://{1}.local{2}"
  ],
  "w257": [
    " · Nový alias čeká na restart.",
    " · New alias awaits a restart."
  ],
  "w258": [
    "Zigbee připojeno",
    "Zigbee connected"
  ],
  "w259": [
    "XIAO je nedostupné",
    "XIAO is unavailable"
  ],
  "w260": [
    "{0} z {1} žárovek svítí{2}",
    "{0} of {1} bulbs on{2}"
  ],
  "w261": [
    " bez aktuálního stavu",
    " without current state"
  ],
  "w262": [
    "Síť je otevřená · zbývá {0} s",
    "Network open · {0} s remaining"
  ],
  "w263": [
    "Připojení nové žárovky",
    "Connect a new bulb"
  ],
  "w264": [
    "Hotspot: {0} · {1}",
    "Hotspot: {0} · {1}"
  ],
  "w265": [
    "Hotspot vypnutý · {0}",
    "Hotspot off · {0}"
  ],
  "w266": [
    "hledám známé Wi‑Fi",
    "searching known Wi-Fi"
  ],
  "w267": [
    "žádné uložené Wi‑Fi",
    "no saved Wi-Fi"
  ],
  "w268": [
    "Hotspot zapnutý",
    "Hotspot on"
  ],
  "w269": [
    "Hotspot se zapíná",
    "Starting hotspot"
  ],
  "w270": [
    "Hotspot vypnutý. Bez automatického zapínání.",
    "Hotspot off. No automatic activation."
  ],
  "w271": [
    "XIAO: {0}. Zařízení na hotspotu: {1}.{2}{3}",
    "XIAO: {0}. Hotspot clients: {1}.{2}{3}"
  ],
  "w272": [
    "připojeno, Zigbee kanál ",
    "connected, Zigbee channel "
  ],
  "w273": [
    "bez spojení",
    "disconnected"
  ],
  "w274": [
    " Poslední chyba: ",
    " Last error: "
  ],
  "w275": [
    "Spojení přerušeno",
    "Connection lost"
  ],
  "w276": [
    "Čekám na připojení…",
    "Waiting for connection…"
  ],
  "w277": [
    "Odesílám změnu…",
    "Sending change…"
  ],
  "w278": [
    "Příkaz přijat · čekám na stav žárovky",
    "Command accepted · waiting for bulb state"
  ],
  "w279": [
    "Změnu se nepodařilo odeslat",
    "Could not send the change"
  ],
  "w280": [
    "Běžné zapnutí uložené.",
    "Normal switch-on saved."
  ],
  "w281": [
    "Požadavek přijat. Sleduj potvrzení žárovky.",
    "Request accepted. Watch for the bulb's confirmation."
  ],
  "w282": [
    "Nastavení žárovky ponecháno.",
    "Bulb settings left unchanged."
  ],
  "w283": [
    "Zařízení bylo odebráno i ze skupin.",
    "Device also removed from groups."
  ],
  "w284": [
    "Vestavěná obrazovka T‑Display",
    "Built-in T-Display screen"
  ],
  "w285": [
    "Výrobce zatím nenačten",
    "Manufacturer not read yet"
  ],
  "w286": [
    "model zatím nenačten",
    "model not read yet"
  ],
  "w287": [
    "Čekám na potvrzení odpárování (nejvýše 15 s)…",
    "Waiting for unpairing confirmation (up to 15 s)…"
  ],
  "w288": [
    "Zařízení je dostupné",
    "Device is available"
  ],
  "w289": [
    "Zařízení je offline. Poslední známé hodnoty mohou být zastaralé.",
    "Device is offline. Last known values may be outdated."
  ],
  "w290": [
    "Nastavení po napájení se tímto ovladačem nemění.",
    "This controller is not changing power-on settings."
  ],
  "w291": [
    "Čekám na zápis a zpětné ověření…",
    "Waiting for write and read-back verification…"
  ],
  "w292": [
    "Potvrzeno: nastavení přečtené ze žárovky odpovídá.",
    "Confirmed: settings read from the bulb match."
  ],
  "w293": [
    "Nastavení není potvrzené. Některé hodnoty se mohly zapsat; po vyřešení chyby ulož znovu.",
    "Settings are not confirmed. Some values may have been written; resolve the error and save again."
  ],
  "w294": [
    "Uložená volba čeká na ověření po připojení žárovky.",
    "Saved choice awaits verification when the bulb connects."
  ],
  "w295": [
    "Název uložený.",
    "Name saved."
  ],
  "w296": [
    "Hodnoty odeslané.",
    "Values sent."
  ],
  "w297": [
    "Chování žárovky uložené.",
    "Bulb behaviour saved."
  ],
  "w298": [
    "Žárovka dostala požadavek na identifikaci na 3 sekundy.",
    "A 3-second identification request was sent to the bulb."
  ],
  "w299": [
    "Vynuceně odstranit „{0}“ z ovladače a skupin? Žárovka se tím nemusí odpárovat; před dalším párováním může potřebovat reset.",
    "Force remove “{0}” from the controller and groups? This may not unpair the bulb; it may need a reset before pairing again."
  ],
  "w300": [
    "Odpárovat „{0}“? Po potvrzení žárovky se odstraní z ovladače a skupin.",
    "Unpair “{0}”? After confirmation, it will be removed from the controller and groups."
  ],
  "w301": [
    "Odstranění přijato. Čekám na seznam zařízení.",
    "Removal accepted. Waiting for the device list."
  ],
  "w302": [
    "Požadavek odeslán. Čekám na potvrzení žárovky.",
    "Request sent. Waiting for bulb confirmation."
  ],
  "w303": [
    "Stiskni {0} na ovladači · {1} s",
    "Press {0} on the remote · {1} s"
  ],
  "w304": [
    "vybrané tlačítko",
    "the selected button"
  ],
  "w305": [
    "Scéna: {0} · jas {1} %",
    "Scene: {0} · brightness {1} %"
  ],
  "w306": [
    "Efekt: vypnutý",
    "Effect: off"
  ],
  "w307": [
    "Právě běží: {0} · jas {1} %",
    "Running: {0} · brightness {1} %"
  ],
  "w308": [
    "Poslední příjem: {0} · {1} · před {2} s",
    "Last received: {0} · {1} · {2} s ago"
  ],
  "w309": [
    "nenamapováno",
    "unmapped"
  ],
  "w310": [
    "Zatím žádný platný IR kód.",
    "No valid IR code yet."
  ],
  "w311": [
    "bez kódu",
    "no code"
  ],
  "w312": [
    "Naučit ",
    "Learn "
  ],
  "w313": [
    "Obnovit výchozí mapu 24 tlačítek? Naučené kódy se přepíšou.",
    "Restore the default 24-button map? Learned codes will be replaced."
  ],
  "w314": [
    "Síť se otevírá pro párování.",
    "Opening the network for pairing."
  ],
  "w315": [
    "Skupina uložená.",
    "Group saved."
  ],
  "w316": [
    "Smazat tuto skupinu? Žárovky zůstanou spárované.",
    "Delete this group? Bulbs will remain paired."
  ],
  "w317": [
    "Vyber alespoň jedno světlo pro ovladač.",
    "Select at least one light for the remote."
  ],
  "w318": [
    "Světla ovladače uložená.",
    "Remote's lights saved."
  ],
  "w319": [
    "Alias uložený. V síti a na displeji se použije po restartu T‑Display.",
    "Alias saved. The network and display will use it after restarting T-Display."
  ],
  "w320": [
    "Nastavení displeje uložené.",
    "Display settings saved."
  ],
  "w321": [
    "Hotspot uložený. Název a heslo použiješ restartem T‑Display.",
    "Hotspot saved. Restart T-Display to use the name and password."
  ],
  "w322": [
    "Pořadí sítí uložené. Při vypnutém hotspotu začíná nové hledání; spojení se může přerušit.",
    "Network order saved. With the hotspot off, a new search starts; the connection may be interrupted."
  ],
  "w323": [
    "Preset tlačítka uložený.",
    "Button preset saved."
  ],
  "w324": [
    "Priorita {0}",
    "Priority {0}"
  ],
  "w325": [
    "Název sítě",
    "Network name"
  ],
  "w326": [
    "Heslo",
    "Password"
  ],
  "w327": [
    "Nahoru",
    "Move up"
  ],
  "w328": [
    "Dolů",
    "Move down"
  ],
  "w329": [
    "Odebrat",
    "Remove"
  ],
  "w330": [
    "Restartovat T‑Display a použít uložené nastavení Wi‑Fi?",
    "Restart T-Display and apply the saved Wi-Fi settings?"
  ],
  "w331": [
    "Restart za dvě sekundy. Hotspot zůstane v posledním ručně zvoleném stavu.",
    "Restarting in two seconds. The hotspot keeps its last manual setting."
  ],
  "w332": [
    "Zkontroluj bílou, počet stupňů a přiřazené scény.",
    "Check white settings, step count and assigned scenes."
  ],
  "w333": [
    "Zkontroluj název, časování, paletu a světla scény. Jeden krok musí trvat alespoň 0,5 s.",
    "Check the scene name, timing, palette and lights. Each step must last at least 0.5 s."
  ],
  "w334": [
    "Scéna nemá žádné světlo. Uprav její seznam.",
    "The scene has no lights. Edit its list."
  ],
  "w335": [
    "Tato scéna už neexistuje.",
    "This scene no longer exists."
  ],
  "w336": [
    "Některé světlo scény už není spárované. Uprav seznam světel.",
    "A scene light is no longer paired. Edit the light list."
  ],
  "w337": [
    "Můžeš uložit nejvýše 8 scén.",
    "You can save up to 8 scenes."
  ],
  "w338": [
    "Seznam světel se během startu změnil. Spusť scénu znovu.",
    "The light list changed during startup. Start the scene again."
  ],
  "w339": [
    "Neplatné výchozí nastavení.",
    "Invalid startup settings."
  ],
  "w340": [
    "Počkej na načtení vlastností žárovky.",
    "Wait for the bulb's properties to load."
  ],
  "w341": [
    "Tato žárovka nepodporuje barevný start Hue.",
    "This bulb does not support Hue colour startup."
  ],
  "w342": [
    "Předchozí zápis ještě probíhá.",
    "The previous write is still in progress."
  ],
  "w343": [
    "Žárovka tento atribut nepodporuje.",
    "The bulb does not support this attribute."
  ],
  "w344": [
    "Žárovka zápis odmítla.",
    "The bulb rejected the write."
  ],
  "w345": [
    "Přečtené hodnoty nesouhlasí.",
    "Read-back values do not match."
  ],
  "w346": [
    "Žárovka vrátila neplatnou hodnotu.",
    "The bulb returned an invalid value."
  ],
  "w347": [
    "Žárovka včas neodpověděla.",
    "The bulb did not respond in time."
  ],
  "w348": [
    "{0} % · výdrž {1} s · přechod {2} s",
    "{0} % · hold {1} s · transition {2} s"
  ],
  "w349": [
    "Světla podle cíle IR ovladače",
    "Lights follow the IR remote target"
  ],
  "w350": [
    "Chybí světla",
    "Lights missing"
  ],
  "w351": [
    "Upravit scénu",
    "Edit scene"
  ],
  "w352": [
    "Barva {0}",
    "Colour {0}"
  ],
  "w353": [
    "Vyber barevný odstín. Bílá a šedá do cyklu nepatří.",
    "Choose a hue. White and grey are not part of the cycle."
  ],
  "w354": [
    "Počáteční krok: ",
    "Starting step: "
  ],
  "w355": [
    "Počáteční krok",
    "Starting step"
  ],
  "w356": [
    "{0} světlo {1}",
    "{0} light {1}"
  ],
  "w357": [
    "Výdrž a přechod musí dohromady trvat alespoň 0,5 s.",
    "Hold and transition must total at least 0.5 s."
  ],
  "w358": [
    "Vyber alespoň jedno světlo.",
    "Select at least one light."
  ],
  "w359": [
    "Scéna uložená. Tlačítku ji přiřadíš na kartě Ovladač.",
    "Scene saved. Assign it to a button on the Remote tab."
  ],
  "w360": [
    "Smazat tuto scénu? Její tlačítka zůstanou bez přiřazení.",
    "Delete this scene? Its buttons will become unassigned."
  ],
  "w361": [
    "Vlastní kroky musí mít rostoucí celé jasy od 1 do 100 %.",
    "Custom steps need increasing whole brightness percentages from 1 to 100 %."
  ],
  "w362": [
    "Bílá, stupně jasu a tlačítka scén uložené.",
    "White, brightness steps and scene buttons saved."
  ],
  "w363": [
    "Ověřuji čas pro zabezpečené spojení…",
    "Checking time for a secure connection…"
  ],
  "w364": [
    "Stahuji firmware přes HTTPS…",
    "Downloading firmware over HTTPS…"
  ],
  "w365": [
    "Přenáším firmware…",
    "Transferring firmware…"
  ],
  "w366": [
    "Ověřuji celý obraz firmwaru…",
    "Verifying the complete firmware image…"
  ],
  "w367": [
    "Čekám na potvrzení nového firmwaru C6…",
    "Waiting for new C6 firmware to confirm startup…"
  ],
  "w368": [
    "Aktualizace dokončena a nový firmware potvrdil start.",
    "Update complete; the new firmware confirmed startup."
  ],
  "w369": [
    "Aktualizace se nedokončila.",
    "The update did not finish."
  ],
  "w370": [
    "Právě probíhá aktualizace.",
    "An update is in progress."
  ],
  "w371": [
    "Vyber cílovou desku.",
    "Select a target board."
  ],
  "w372": [
    "Balíček patří jiné desce.",
    "The package belongs to a different board."
  ],
  "w373": [
    "Neplatný balíček .zota.",
    "Invalid .zota package."
  ],
  "w374": [
    "Velikost balíčku nesouhlasí.",
    "Package size does not match."
  ],
  "w375": [
    "Zadej platnou HTTPS adresu balíčku.",
    "Enter a valid HTTPS package address."
  ],
  "w376": [
    "Stažení selhalo. Ověř přímou HTTPS adresu, přístup k internetu a certifikát serveru.",
    "Download failed. Check the direct HTTPS address, internet access and server certificate."
  ],
  "w377": [
    "Nepodařilo se ověřit čas pro HTTPS. Zkus soubor nebo dostupnou internetovou síť.",
    "Could not verify time for HTTPS. Try a file or a working internet connection."
  ],
  "w378": [
    "Přenos zrušen. Původní firmware zůstává aktivní.",
    "Transfer cancelled. Original firmware remains active."
  ],
  "w379": [
    "Přenos byl přerušen. Původní firmware zůstává aktivní.",
    "Transfer interrupted. Original firmware remains active."
  ],
  "w380": [
    "Kontrolní součet nesouhlasí. Firmware se neaktivoval.",
    "Checksum mismatch. Firmware was not activated."
  ],
  "w381": [
    "Obraz firmwaru není platný.",
    "Invalid firmware image."
  ],
  "w382": [
    "Nejdřív počkej 30 sekund na ověření právě spuštěného firmwaru.",
    "Wait 30 seconds for the running firmware to verify its startup first."
  ],
  "w383": [
    "Chybí OTA oddíl nebo se firmware nevejde. Je potřeba kabelová příprava desky.",
    "An OTA partition is missing or the firmware does not fit. Prepare the board over USB first."
  ],
  "w384": [
    "Nový firmware C6 nepotvrdil start. Zkontroluj spojení a zobrazenou verzi; mohl se vrátit předchozí firmware.",
    "New C6 firmware did not confirm startup. Check the connection and displayed version; the previous firmware may have been restored."
  ],
  "w385": [
    "C6 nepotvrdila přepnutí. Neodpojuj ji; zkontroluj verzi po restartu.",
    "C6 did not confirm switching. Keep it powered and check its version after restart."
  ],
  "w386": [
    "Firmware už byl předán ke spuštění. Přenos už nelze zrušit.",
    "Firmware has already been handed over for startup. The transfer can no longer be cancelled."
  ],
  "w387": [
    " · ověřuje start",
    " · verifying startup"
  ],
  "w388": [
    "verze nezjištěna",
    "version unknown"
  ],
  "w389": [
    " · OTA nedostupné",
    " · OTA unavailable"
  ],
  "w390": [
    "Připraveno.",
    "Ready."
  ],
  "w391": [
    "Aktualizace dokončena. Nový firmware potvrdil úspěšný start.",
    "Update complete. New firmware confirmed a successful startup."
  ],
  "w392": [
    "Ověření vypršelo. Zkontroluj uvedenou verzi a spojení desek.",
    "Verification timed out. Check the displayed version and board connection."
  ],
  "w393": [
    "Čekám na restart a potvrzení nové verze…",
    "Waiting for restart and version confirmation…"
  ],
  "w394": [
    "Čekám na opětovné spojení po restartu…",
    "Waiting to reconnect after restart…"
  ],
  "w395": [
    "Aktualizace není připravená.",
    "The update is not ready."
  ],
  "w396": [
    "Nejdřív zapni Bluetooth.",
    "Enable Bluetooth first."
  ],
  "w397": [
    "Nepodařilo se uložit nastavení Bluetooth.",
    "Could not save Bluetooth settings."
  ],
  "w398": [
    "Bluetooth je dočasně pozastavené.",
    "Bluetooth is temporarily paused."
  ],
  "w399": [
    "Bluetooth se nepodařilo zastavit. Firmware se nenainstaloval; zkus restart T‑Display.",
    "Bluetooth could not stop. Firmware was not installed; try restarting T-Display."
  ],
  "w400": [
    "Pozastavuji Bluetooth před aktualizací…",
    "Pausing Bluetooth before the update…"
  ],
  "w401": [
    "Pozastavené během aktualizace",
    "Paused during update"
  ],
  "w402": [
    "Vypnuté",
    "Disabled"
  ],
  "w403": [
    "Telefon připojen",
    "Phone connected"
  ],
  "w404": [
    "Ověřuji telefon",
    "Verifying phone"
  ],
  "w405": [
    "Připravené k připojení",
    "Ready to connect"
  ],
  "w406": [
    "Spouštím Bluetooth",
    "Starting Bluetooth"
  ],
  "w407": [
    "{0} · {1} · uložené telefony {2}/4{3}",
    "{0} · {1} · saved phones {2}/4{3}"
  ],
  "w408": [
    "Párování bez PINu je dostupné vždy. V aplikaci stiskni Párovat a vyber lampu.",
    "PIN-free pairing is always available. Tap Pair in the app and select the lamp."
  ],
  "w409": [
    "Bluetooth je vypnuté.",
    "Bluetooth is disabled."
  ],
  "w410": [
    "Zapnout Bluetooth",
    "Enable Bluetooth"
  ],
  "w411": [
    "Volná RAM: {0} KiB · největší blok: {1} KiB · minimum od startu: {2} KiB",
    "Free RAM: {0} KiB · largest block: {1} KiB · minimum since startup: {2} KiB"
  ],
  "w412": [
    "Zapomenout všechna párování telefonů? V telefonu pak odeber starý záznam Z-lamp a spáruj ho znovu. Žárovky zůstanou spárované.",
    "Forget all phone pairings? Remove the old Z-lamp entry on your phone, then pair again. Bulbs will remain paired."
  ],
  "w413": [
    "Čeká na potvrzení vypnutí",
    "Waiting for switch-off confirmation"
  ],
  "w414": [
    "Žádný časovač neběží.",
    "No timers are running."
  ],
  "w415": [
    "Časovač uložen v lampě.",
    "Timer saved in the lamp."
  ],
  "w416": [
    "Zadej dobu nejvýše 24 hodin.",
    "Enter a duration up to 24 hours."
  ],
  "w417": [
    "Vyber Zigbee žárovky. Displej má vlastní uspávání.",
    "Select Zigbee bulbs. The display has its own sleep timer."
  ],
  "w418": [
    "Časovač se nepodařilo uložit do lampy.",
    "Could not save the timer in the lamp."
  ]
};
  let language = 'cs';
  try { if (localStorage.getItem('zlamp.language') === 'en') language = 'en'; } catch (_) {}
  const query = new URLSearchParams(location.search).get('language');
  if (query === 'cs' || query === 'en') language = query;
  function text(key, ...args) {
    const message = messages[key];
    if (!message) throw new Error('Missing translation: ' + key);
    return message[language === 'en' ? 1 : 0].replace(/\{(\d+)\}/g, (_, i) => String(args[Number(i)]));
  }
  document.documentElement.lang = language;
  for (const element of document.querySelectorAll('[data-i18n]')) element.textContent = text(element.dataset.i18n);
  for (const attribute of ['aria-label', 'placeholder', 'title']) {
    for (const element of document.querySelectorAll('[data-i18n-' + attribute + ']')) {
      element.setAttribute(attribute, text(element.getAttribute('data-i18n-' + attribute)));
    }
  }
  const picker = document.getElementById('web-language');
  picker.value = language;
  picker.addEventListener('change', () => {
    const next = picker.value;
    const url = new URL(location.href);
    try { localStorage.setItem('zlamp.language', next); url.searchParams.delete('language'); }
    catch (_) { url.searchParams.set('language', next); }
    if (url.href === location.href) location.reload();
    else location.replace(url.href);
  });
  return {text, language};
})();
