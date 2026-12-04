# Contactes — Pràctica 1C

Aplicació Android desenvolupada per a la **Pràctica 1C** del mòdul **M0489: Programació Multimèdia i Dispositius Mòbils** (DAM).

**Autor:** Younes El Hailoufi Chemakha

---

## Descripció del projecte

Aquesta aplicació és un gestor de contactes desenvolupat en **Kotlin** per a Android. Permet visualitzar una llista dinàmica de contactes, cercar-los en temps real, veure la informació detallada de cada contacte, gestionar permisos de notificació en temps d'execució i carregar dades tant de la xarxa com d'un fitxer de suport local (`contactes.json`).

El projecte compila correctament i implementa totes les funcionalitats requerides amb l'adaptació a l'Edge-to-Edge per a dispositius Android moderns (fins a API 35).

---

## Funcionalitats principals

- **Llistat optimitzat (`RecyclerView`):** Rendiment fluid mitjançant un adaptador personalitzat (`ContacteAdapter`).
- **Cerca dinàmica en temps real:** Filtre instantani de la llista en escriure al cercador (`doAfterTextChanged`).
- **Càrrega de dades asíncrona amb fallback:** Descarrega els contactes de la xarxa i utilitza una còpia local (`assets/contactes.json`) en cas de fallada de connexió.
- **Detall del contacte (`ContacteDetallActivity`):** Visualització de dades completes del contacte seleccionat i opcions d'interacció (trucada, missatge, correu electrònic).
- **Notificacions i permisos en temps d'execució:** Sol·licitud del permís `POST_NOTIFICATIONS` (Android 13+) amb avisos de feedback (`Toast`) en cas de denegació.
- **Disseny adaptatiu:** Disseny amb suport per a mode clar i nocturn (Dark Mode), i insets ajustats per a barres de navegació del sistema (Edge-to-Edge).

---

## Estructura de la solució

```
projecte-base/
├── app/
│   ├── build.gradle.kts                 Configuració del mòdul app
│   ├── proguard-rules.pro
│   └── src/main/
│       ├── AndroidManifest.xml          Permisos i declaració d'activitats
│       ├── assets/contactes.json        Còpia local dels contactes (Fallback)
│       ├── java/cat/institut/dam/contactes/
│       │   ├── MainActivity.kt          Activitat principal (llista, cerca, recàrrega, permisos)
│       │   ├── Contacte.kt              Model de dades de contacte
│       │   ├── ContacteAdapter.kt       Adaptador per al RecyclerView
│       │   ├── ContactesService.kt      Servei de xarxa i fallback d'assets
│       │   ├── ContactesRepository.kt   Repositori de dades i favorits
│       │   ├── ContacteDetallActivity.kt Pantalla de detall del contacte
│       │   ├── Notificacions.kt         Creació de canals i enviament de notificacions
│       │   └── Finestres.kt             Gestió d'insets i Edge-to-Edge
│       └── res/
│           ├── layout/
│           │   ├── activity_main.xml    Interfície principal
│           │   ├── item_contacte.xml    Disseny de cada fila de contacte
│           │   └── activity_detall.xml  Disseny de la pantalla de detall
│           ├── values/                  Textos, colors i temes (mode clar)
│           └── values-night/            Colors i temes (mode fosc)
```

---

## Com executar el projecte

1. Obre **Android Studio** → `File` → `Open` → selecciona aquesta carpeta (`projecte-base/`).
2. Espera que acabi el **Gradle Sync**.
3. Selecciona un emulador o dispositiu Android físic.
4. Prem el botó **Run** (▶) per compilar i instal·lar l'aplicació.

---

## Especificacions tècniques

| Component | Versió / Valor |
|---|---|
| Llenguatge | Kotlin 1.9.24 |
| AGP | 8.6.1 |
| Gradle | 8.7 |
| compileSdk / targetSdk | 35 |
| minSdk | 24 |
| Package | `cat.institut.dam.contactes` |
| Dependència principal | `androidx.recyclerview:recyclerview:1.3.2` |
