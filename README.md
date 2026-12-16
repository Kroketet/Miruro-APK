This project was made with Claude

# Miruro APK

Een kleine Android-app (WebView) die miruro.tv opent zonder browserinterface.

- Normale app met eigen icoon, geen adresbalk of tabs
- Login, cookies en localStorage blijven bewaard
- Advertentie-/trackingnetwerken worden geblokkeerd (hostlijst in `MainActivity.java`)
- Popups zonder klik worden genegeerd
- Navigatie is beperkt tot `miruro.tv` en `anilist.co` (voor inloggen); andere links worden geblokkeerd
- Fullscreen video en de terugknop werken

## APK bouwen

### Optie A: GitHub (geen installatie nodig)
1. Maak een nieuwe (private) repository op github.com en upload de inhoud van deze map, inclusief de map `.github`.
2. Open het tabblad **Actions** en start **Build APK** (of wacht tot die na de upload vanzelf draait).
3. Download na ongeveer 3 minuten het artifact **miruro-apk**. Daarin zit `app-debug.apk`.

### Optie B: Android Studio
1. Open deze map in Android Studio (Gradle sync laten afronden).
2. Kies **Build > Build Bundle(s) / APK(s) > Build APK(s)**.
3. De APK staat in `app/build/outputs/apk/debug/app-debug.apk`.

## Installeren op je Samsung
1. Zet de APK op je telefoon (kabel, Drive, e-mail).
2. Open het bestand en sta "Installeren van onbekende apps" toe wanneer Android erom vraagt.
3. Open **Miruro** en log één keer in.

## Aanpassen
Alles staat bovenin `app/src/main/java/nl/mijnapp/miruro/MainActivity.java`:
- `ALLOWED_HOSTS`: domeinen waar de app naartoe mag navigeren. Voeg een domein toe als een login of pagina niet laadt.
- `BLOCKED_HOSTS`: advertentiedomeinen die worden geblokkeerd. Zie je nog een advertentie, voeg dan het domein toe.
- `START_URL`: startpagina.

## Beperkingen
- Dit is een hostgebaseerde filter, geen volledige adblocker. Advertenties die vanaf miruro.tv zelf of vanuit de videospeler komen, of ongebruikelijke domeinen, kunnen er doorheen komen.
- Navigatie in iframes (zoals videospelers) wordt niet geblokkeerd, anders werkt de speler niet. Alleen de hoofdpagina wordt beperkt.
- De debug-APK is geschikt voor eigen gebruik. Updates installeer je door de nieuwe APK eroverheen te zetten.
