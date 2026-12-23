# Psalmverzen met bladmuziek

**Psalmverzen met bladmuziek** is een Android-app voor muzikanten en iedereen die graag psalmen en gezangen zingt met tekst en noten in één rustige, leesbare weergave.

![App Icoon](app/src/main/ic_launcher-playstore.png)

Bekijk de [Android-app in de Play Store](https://play.google.com/store/apps/details?id=nl.psalmbladmuziek.app) of de [Web versie Psalmverzen](https://psalmverzen.adriaanva.workers.dev/).

Deze README beschrijft de huidige projectversie. Nieuwe Android-functies kunnen nog ontbreken in de gepubliceerde Play Store-versie.

## Belangrijkste Kenmerken

### 🎵 Bladmuziek & Tekst in één oogopslag
Lees de tekst en de noten tegelijkertijd. De app is geoptimaliseerd voor leesbaarheid op mobiele apparaten, zodat je de tekst en noten op 1 scherm kan zien.

### 🔍 Zoom & Schaalbaarheid
Dankzij de ondersteuning voor knijpgebaren (pinch-to-zoom) kun je zowel de bladmuziek als de tekst traploos vergroten of verkleinen. Of je nu een groot tablet of een kleine telefoon gebruikt, de weergave past zich altijd aan jouw voorkeur aan.

### 🎹 Transponeren
Moeite met een te hoge of lage toonsoort? Transponeer de bladmuziek eenvoudig een aantal halve tonen omhoog of omlaag. De noten en de bijbehorende tekst schalen automatisch mee.

### ▶️ Mini-speler
Beluister de melodie direct in het bladmuziekscherm via de afspeelknop in de bovenbalk. In de vierstemmige weergaven speelt de app alle vier de gegenereerde stemmen; in de andere weergaven klinkt de melodie. De speler werkt live zonder losse audiobestanden.
- **Play/Stop in de bovenbalk:** start of stop de melodie met één tik.
- **Transpositie inbegrepen:** wat je ziet na transponeren, hoor je ook terug.
- **Meerdere verzen:** bij gestapelde verzen speelt de app ze achter elkaar af met een korte adempauze.
- **Klankkeuze:** kies uit gesimuleerde orgelregisters.
- **Tempo-instelling:** regel de afspeelsnelheid van 50% tot 150%.

### 🔎 Zoeken
Zoek snel door alle psalm- en gezangverzen. De resultaten tonen direct de regel waarin de match voorkomt, zodat je meteen ziet waarom een vers gevonden is.

### 📚 Meerdere verzen (long-press)
Houd in het bladmuziekscherm het verslabel ingedrukt om meerdere verzen van dezelfde psalm of hetzelfde gezang te selecteren. Handig voor doorlopend zingen of (af)spelen van meerdere verzen achter elkaar.

### ⚙️ Uitgebreide Configuratie
Personaliseer de app volledig naar jouw wens via het instellingenmenu:
- **Weergavemodi:** kies uit tekst met noten, alleen tekst, alleen noten, tekst met akkoorden, beide met akkoorden of vierstemmig, met of zonder tekst tussen de balken. De gewone vierstemmige zetting is bedoeld voor de eenvoudige organist om met twee handen te bespelen. 'Vierstemmig discant' en 'Vierstemmig discant & tekst' zijn bedoeld voor het spelen met pedaal, waarbij de melodie desgewenst als uitkomende stem (cantus firmus) op een apart klavier kan worden gespeeld. In de discant/pedaalzetting blijven alt en tenor binnen één octaaf; de pedaalbas volgt bij voorkeur de akkoordgrondtoon in een lager register.
- **Gitaarakkoorden en vierstemmigheid:** de app genereert begeleiding bij de melodie. De vierstemmige zetting behoudt de melodie in de sopraan; tijdens het afspelen kleuren alle vier de stemmen mee. De gitaarbegeleiding geeft de voorkeur aan eenvoudige grepen en minder akkoordwisselingen, zonder capo of basomkeringen. De vierstemmige zetting transponeert mee; gitaarakkoorden worden voor de gekozen toonhoogte opnieuw berekend. Dit zijn automatische voorstellen, geen overgenomen of muzikaal gecontroleerde arrangementen. Ze kunnen fouten bevatten en speelbaarheid is niet gegarandeerd; de informatieknop geeft hierover uitleg. Waar geen zetting mogelijk is verschijnt een melding. De PDF bevat alleen melodienoten en tekst, niet de gegenereerde begeleiding.
- **Psalmberijmingen:** wissel tussen de volgende berijmingen 1773 (oude berijming), Datheen, Revius en Marnix; 1773 is de standaard. Alle vier gebruiken dezelfde Geneefse melodieën.
- **Ritme:** toon de melodieën ritmisch of iso-ritmisch.
- **Bovenbalk-knop (portret):** kies tussen delen en afspelen; in de liggende stand zijn beide knoppen zichtbaar.
- **Afspeelinstellingen:** stel tempo en klank van de melodie-speler in.
- **Donker Thema:** Ondersteuning voor een donker thema, inclusief een speciale 'bladmuziek donker' modus waarbij bladmuziek op een witte achtergrond blijft.
- **Tekstinstellingen:** grote letters, regelafbreking toestaan, tekstuitlijning (links, gecentreerd, vullend), twee zinnen op één regel en optionele rusttekens.
- **Scherm aan laten:** Voorkom dat je scherm uitgaat terwijl je aan het zingen of spelen bent.
- **Bètafuncties:** Schriftliederen, Liederen en Psalters zijn afzonderlijk in te schakelen via Over de bètafuncties. De weergaven met gitaarakkoorden en vierstemmigheid zijn altijd beschikbaar onder Weergave; de informatieknop en waarschuwing over automatisch gegenereerde zettingen blijven daarbij zichtbaar.

### 📱 Gebruiksgemak
- **Snel Navigeren:** Veeg horizontaal om direct naar het vorige of volgende vers te springen.
- **Vers-Matrix:** Een handig raster om snel tussen verschillende verzen van een psalm te schakelen.
- **PDF delen:** Deel of print het huidige vers als A4-PDF met alleen notenbalk en tekst.
- **Psalm Categorieën:** Tik op de titel 'Psalmen en gezangen' om de 150 psalmen te filteren op een van 35 categorieën, ingedeeld in Psalterindeling, Bijbels/literair, Thema en Gebruik. Tik op ⓘ voor een uitgebreide toelichting per categorie.
- **Volledig Scherm:** Dubbeltik op de muziek of tekst om alle balken te verbergen en de volledige focus op de muziek te leggen.

## Webversie
De [Web versie Psalmverzen](https://psalmverzen.adriaanva.workers.dev/) bevat **alleen de basisfunctionaliteit** en is beperkter dan de Android-app: psalmen en enige gezangen met tekst en melodienoten, zoeken en weergave-instellingen. Afspelen, PDF delen, gitaarakkoorden, vierstemmige zettingen en bètabundels zijn niet beschikbaar in de webversie.

De informatieknop ⓘ in de bovenbalk toont in het overzicht uitleg over het Psalmenboek. Bij een individuele psalm of enig gezang toont hij de achtergrondinformatie van het lied, met aanklikbare verwijzingen naar de Bijbeltekst. De knop is beschikbaar in de verskeuze en bij de bladmuziek, wanneer het lied een toelichting bevat.

De webversie biedt psalmen en enige gezangen met tekst en noten, zonder afspelen of bètafuncties. Via het driepuntjesmenu kies je het thema (systeem, licht of donker), tekstuitlijning, twee zinnen op één regel en scherm aan laten. Het notenblad blijft standaard licht, ook bij een donker thema. Met 'Bladmuziek donker bij donker thema' laat je het notenblad het donkere thema volgen. Bij bladmuziek worden twee regels alleen gecombineerd als ze binnen de beschikbare breedte passen. Deze voorkeuren worden per browser onthouden. Scherm aan laten werkt alleen via HTTPS in browsers die dit ondersteunen en alleen tijdens het lezen; de browser kan dit onderbreken, bijvoorbeeld bij energiebesparing.

Tekstgrootte, notenbalk en toonsoort zijn boven het vers aan te passen door terug naar boven te scrollen. Knijpen past de grootte aan. Vegen en de navigatieknoppen gaan vanaf het eerste vers naar het laatste vers van de vorige psalm, en vanaf het laatste vers naar het eerste vers van de volgende psalm. Bij Psalm 1 en Psalm 150 stopt de navigatie aan de buitenste grens. Het instellingenmenu bevat links naar de [Android-app in de Play Store](https://play.google.com/store/apps/details?id=nl.psalmbladmuziek.app) en de [GitHub-projectpagina](https://adriaanva.github.io/Psalmverzen/).

Op iPhone en iPad kun je de webversie via Safari aan het beginscherm toevoegen: **Delen → Zet op beginscherm → Voeg toe**. Zet 'Open als webapp' aan als die optie verschijnt. Via het eigen icoon opent Psalmverzen als webapp, zonder App Store-installatie of account. Voor nog niet eerder geopende inhoud is internet nodig; offline toegang is afhankelijk van wat de browser heeft opgeslagen.

## Screenshots

| **1. Psalmen en gezangen** | **2. Tekst en noten** |
|:---:|:---:|
| ![Psalmen en gezangen](screenshots/store/01_alle.png) | ![Tekst en noten](screenshots/store/02_meeschalen.png) |
| **3. Toonsoort aanpassen** | **4. Melodie afspelen** |
| ![Toonsoort aanpassen](screenshots/store/03_pas.png) | ![Melodie afspelen](screenshots/store/04_luister.png) |
| **5. Berijming kiezen** | **6. Zoeken** |
| ![Berijming kiezen](screenshots/store/05_kies.png) | ![Zoeken](screenshots/store/06_zoek.png) |
| **7. PDF delen** | **8. Achtergrondinformatie** |
| ![PDF delen](screenshots/store/07_deel.png) | ![Achtergrondinformatie](screenshots/store/08_achtergrond.png) |
| **9. Schermvullend lezen** | **10. Vierstemmig (projectversie)** |
| ![Schermvullend lezen](screenshots/store/09_schermvullend.png) | ![Vierstemmige Psalm 100](screenshots/raw/psalm100_four_part.png) |
| **11. Gitaarakkoorden (projectversie)** | **12. Webapp op iPhone en iPad** |
| ![Psalm 100 met gitaarakkoorden](screenshots/raw/psalm100_guitar_chords.png) | ![Webapp op iPhone en iPad](screenshots/apple_webapp_status.png) |

## Ontwikkeling
Dit project is gebouwd met de volgende Android-technieken:
- **Kotlin** voor app-logica, instellingen, navigatie en contentselectie.
- **View-gebaseerde Android UI** met AppCompat/Material-componenten.
- **Eigen SVG-renderer in een WebView** voor de dynamische bladmuziekweergave. De app gebruikt hiervoor compacte JSON-assets met melodie- en tekstdata.
- **Gebundelde content-assets** voor psalmen, gezangen, meerdere psalmberijmingen en gedeelde melodieën.

## Licentie
Dit project is bedoeld voor persoonlijk- en gemeenschapsgebruik. Neem gerust contact op via de GitHub-pagina, persoonlijk contact of middels een Play Store review voor toevoegingen of verbeter suggesties.
