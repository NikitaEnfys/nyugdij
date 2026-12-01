# Nyugdíj

Személyes Android-alkalmazás apukám nyugdíjas éveinek várásához és megtervezéséhez.

## Jelenlegi állapot

Az első futtatható Android/Jetpack Compose váz elkészült.

Már benne van:

- nyugdíj-visszaszámlálós kezdőlap;
- napi kép helye;
- Motorostúrák lap;
- Projektek lap;
- Bakancslista lap;
- Beállítások képernyő;
- világos/sötét rendszer-téma;
- Gradle wrapper;
- GitHub Actions debug build.

A jelenlegi nyugdíjdátum **mintaérték**. A következő fejlesztési körben DataStore-ba tesszük, így az appból szerkeszthető és tartósan menthető lesz.

## Technológia

- Kotlin
- Jetpack Compose
- Material 3
- minSdk 26 (Android 8.0)
- offline-first felépítés
- később Room + DataStore
- a térképes/routing réteg külön kerül beépítésre

## Helyi fejlesztés

A projekt tervezett helye:

```text
C:\Users\Lili\Documents\Projects\products\nyugdij
```

Frissítés:

```bash
git pull
```

Ezután nyisd meg a projekt gyökérmappáját Android Studióban, várd meg a Gradle Sync-et, majd válassz Android emulátort vagy USB/Wi-Fi debugginggal csatlakoztatott valódi telefont.

## Dokumentáció

- [Termékspecifikáció](docs/PRODUCT_SPEC.md)
- [Architektúra](docs/ARCHITECTURE.md)
