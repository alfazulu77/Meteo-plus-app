<p align="center"><img src="images/icon.png" width="120" alt="Meteo+"></p>

<h1 align="center">Meteo+</h1>

<p align="center">
<b>🇮🇹 <a href="#-italiano">Italiano</a> · 🇬🇧 <a href="#-english">English</a></b>
</p>

<p align="center">
<img src="images/rain.jpg" width="200"> <img src="images/storm.jpg" width="200"> <img src="images/snow.jpg" width="200"> <img src="images/night.jpg" width="200">
</p>

---

## 🇮🇹 Italiano

**Meteo+** è un'app meteo per Android **senza pubblicità, senza account e gratuita**, con sfondo e **animazioni che seguono il tempo reale** e **widget animati** per la schermata home.
I dati arrivano da [Open-Meteo](https://open-meteo.com): sono gratuiti e non serve nessuna chiave API.

### Funzioni

- 🌡️ **Meteo attuale**: temperatura, condizioni, massima e minima del giorno.
- 🕒 **Prossime 24 ore**: da scorrere, con la probabilità di pioggia ora per ora.
- 📅 **Prossimi 7 giorni**: barre delle temperature; **tocca un giorno** per vedere pioggia, vento, UV, alba e tramonto.
- 📊 **Dettagli**: temperatura percepita, umidità e punto di rugiada, vento e raffiche, indice UV, pioggia di oggi, pressione, visibilità, qualità dell'aria, alba e tramonto con la durata del giorno.
- 🌧️ **Animazioni meteo**: pioggia, pioviggine, neve, grandine, temporale con lampi e fulmini, nuvole che scorrono, nebbia, sole con raggi e stelle (anche cadenti) di notte. Si fermano da sole quando l'app non è in primo piano.
- 📍 **Località**: posizione GPS e tutte le città che vuoi, con la ricerca. Scorri a destra e a sinistra per passare dall'una all'altra.
- 🌍 **11 fornitori meteo** in un menu a scomparsa: Automatico, ItaliaMeteo ARPAE, ECMWF, DWD ICON, MeteoSvizzera, Météo-France, UK Met Office, MET Norway, NOAA GFS, GEM, JMA. Se un fornitore non copre la tua zona, l'app passa da sola su Automatico. Con **Personalizzato** puoi inserire a mano il codice di qualsiasi modello Open-Meteo (es. `icon_d2`).
- ⚙️ **Impostazioni**: °C o °F; vento in km/h, m/s o nodi; sfondo dinamico; animazioni attivabili.
- 📴 **Funziona offline** con gli ultimi dati scaricati.

<p align="center">
<img src="images/details.jpg" width="220"> <img src="images/cities.jpg" width="220"> <img src="images/settings.jpg" width="220">
</p>

### Widget

<p align="center"><img src="images/widgets.jpg" width="420"></p>

Quattro widget, in ordine dal più grande:

| Widget | Contenuto |
|---|---|
| **1 Grande 4×3** | Meteo attuale, prossime 5 ore e prossimi 4 giorni |
| **2 Medio 4×2** | Meteo attuale, massima e minima, prossime 5 ore |
| **3 Piccolo 2×1** | Icona, temperatura e località |
| **4 Mini 1×1** | Icona e temperatura |

- **Animati** come l'app (12 fotogrammi per ogni tipo di meteo), con **durata a scelta**: 5 s, 10 s, 30 s, 1 min, 5 min o sempre. A schermo spento si fermano da soli.
- **Sfondo** a scelta: colorato secondo il meteo, semitrasparente o trasparente.
- Si aggiornano **ogni 30 minuti** e quando torni alla home; usano la località, il fornitore e le unità dell'app.

Per aggiungerli: tieni premuto sulla schermata home → **Widget** → **Meteo+**.

### Installazione

1. Apri la pagina delle **[Releases](../../releases)** dal telefono.
2. Scarica l'ultimo file **`Meteo-plus-x.y.apk`**.
3. Aprilo e consenti l'installazione da questa fonte, se Android te lo chiede.
4. Al primo avvio concedi il permesso della posizione (oppure aggiungi le città a mano).

Ogni versione è **firmata con la stessa chiave**, quindi si installa sopra la precedente senza perdere città, impostazioni e widget.

**Requisiti:** Android 8 o superiore.

### Compilazione

L'APK viene compilato in automatico da **GitHub Actions** a ogni modifica e pubblicato nelle Releases.
La chiave di firma non è nel codice: sta nei segreti del repository (`KEYSTORE_BASE64`, `KEYSTORE_PASSWORD`, `KEY_ALIAS`, `KEY_PASSWORD`).

Per compilare sul PC: Node.js 24+, Android Studio, poi `npm install`, `npx cap sync android` e Build APK. I dettagli sono in [`LEGGIMI.txt`](LEGGIMI.txt).

**Tecnologia:** app in un unico `index.html` dentro **Capacitor 9**; widget nativi in **Java**; dati **Open-Meteo**; nomi delle località da OpenStreetMap.

### Home Assistant

Meteo+ esiste anche come card per le plance di Home Assistant: **[meteo-plus-card](https://github.com/alfazulu77/meteo-plus-card)**.

### Privacy

Nessun account, nessuna pubblicità, nessun tracciamento. Le città e le impostazioni restano sul telefono. L'app contatta solo Open-Meteo (previsioni) e OpenStreetMap (nome della posizione GPS).

---

## 🇬🇧 English

**Meteo+** is a weather app for Android, **free, with no ads and no account**, with a background and **animations that follow the real weather** and **animated home screen widgets**.
Data comes from [Open-Meteo](https://open-meteo.com): it is free and no API key is needed.

> The app's interface is in Italian.

### Features

- 🌡️ **Current weather**: temperature, conditions, today's high and low.
- 🕒 **Next 24 hours**: scrollable, with the chance of rain for each hour.
- 📅 **Next 7 days**: temperature bars; **tap a day** to see rain, wind, UV, sunrise and sunset.
- 📊 **Details**: feels-like temperature, humidity and dew point, wind and gusts, UV index, today's rain, pressure, visibility, air quality, sunrise and sunset with day length.
- 🌧️ **Weather animations**: rain, drizzle, snow, hail, thunderstorms with flashes and lightning bolts, drifting clouds, fog, sun rays by day and twinkling (and shooting) stars by night. They pause automatically when the app is not in the foreground.
- 📍 **Locations**: GPS position and as many cities as you like, with search. Swipe left and right to switch between them.
- 🌍 **11 weather providers** in a drop-down menu: Auto, ItaliaMeteo ARPAE, ECMWF, DWD ICON, MeteoSwiss, Météo-France, UK Met Office, MET Norway, NOAA GFS, GEM, JMA. If a provider doesn't cover your area, the app falls back to Auto on its own. With **Custom** you can type the code of any Open-Meteo model (e.g. `icon_d2`).
- ⚙️ **Settings**: °C or °F; wind in km/h, m/s or knots; dynamic background; animations on or off.
- 📴 **Works offline** with the last downloaded data.

### Widgets

Four widgets, from the largest:

| Widget | Content |
|---|---|
| **1 Large 4×3** | Current weather, next 5 hours and next 4 days |
| **2 Medium 4×2** | Current weather, high and low, next 5 hours |
| **3 Small 2×1** | Icon, temperature and location |
| **4 Mini 1×1** | Icon and temperature |

- **Animated** like the app (12 frames for each kind of weather), with a **duration of your choice**: 5 s, 10 s, 30 s, 1 min, 5 min or always. They stop by themselves when the screen is off.
- **Background** of your choice: colored by the weather, semi-transparent or transparent.
- They update **every 30 minutes** and when you go back to the home screen, using the app's location, provider and units.

To add them: long-press the home screen → **Widgets** → **Meteo+**.

### Installation

1. Open the **[Releases](../../releases)** page on your phone.
2. Download the latest **`Meteo-plus-x.y.apk`** file.
3. Open it and allow installs from this source if Android asks.
4. On first launch, grant the location permission (or add cities by hand).

Every version is **signed with the same key**, so it installs over the previous one without losing cities, settings or widgets.

**Requirements:** Android 8 or later.

### Building

The APK is built automatically by **GitHub Actions** on every change and published in the Releases.
The signing key is not in the code: it lives in the repository secrets (`KEYSTORE_BASE64`, `KEYSTORE_PASSWORD`, `KEY_ALIAS`, `KEY_PASSWORD`).

To build on your PC: Node.js 24+, Android Studio, then `npm install`, `npx cap sync android` and Build APK. Details (in Italian) are in [`LEGGIMI.txt`](LEGGIMI.txt).

**Technology:** the app is a single `index.html` inside **Capacitor 9**; native **Java** widgets; **Open-Meteo** data; place names from OpenStreetMap.

### Home Assistant

Meteo+ is also available as a card for Home Assistant dashboards: **[meteo-plus-card](https://github.com/alfazulu77/meteo-plus-card)**.

### Privacy

No account, no ads, no tracking. Cities and settings stay on the phone. The app only contacts Open-Meteo (forecasts) and OpenStreetMap (name of the GPS location).

---

<p align="center">Weather data by <a href="https://open-meteo.com">Open-Meteo.com</a> (CC BY 4.0)</p>
