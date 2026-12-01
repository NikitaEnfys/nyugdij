# Technical architecture

## Javasolt stack

- **Kotlin**
- **Jetpack Compose** UI
- **Material 3**
- **Navigation Compose**
- **ViewModel + StateFlow**
- **Room** helyi adatbázis
- **DataStore** egyszerű beállításokhoz
- **Coil** képekhez
- térkép és routing külön modulban / absztrakció mögött

## Szerkezeti cél

Kezdetben egyetlen Android app modul elég. Nem kell túl korán több Gradle-modulra bontani.

Javasolt package-struktúra:

```text
com.nikitaenfys.nyugdij
├── MainActivity.kt
├── NyugdijApp.kt
├── navigation/
├── ui/
│   ├── home/
│   ├── tours/
│   ├── projects/
│   ├── bucketlist/
│   ├── settings/
│   └── theme/
├── data/
│   ├── local/
│   │   ├── database/
│   │   ├── dao/
│   │   └── entity/
│   ├── repository/
│   └── preferences/
├── domain/
│   ├── model/
│   └── util/
└── map/
```

## Adattárolás

### Room

Room-ba kerüljenek a felhasználó által létrehozott és változó adatok:

- Tour
- TourStop
- Accommodation
- Project
- ProjectTask
- BucketListItem

### DataStore

DataStore-ba kerüljenek a kisméretű app-beállítások:

- retirementDate
- displayName
- defaultFuelConsumption
- defaultFuelPrice
- currency
- theme

### Napi képek

Az első verzióban az APK `res/drawable` vagy `assets` részébe kerülhetnek.

A napi kép kiválasztása legyen determinisztikus a dátum alapján, így az alkalmazás újraindítása nem változtatja meg az aznapi képet.

## Adatmodellek – első vázlat

### Tour

- id
- title
- description
- startDate
- endDate
- status
- fuelConsumption
- fuelPrice
- notes
- createdAt
- updatedAt

### TourStop

- id
- tourId
- orderIndex
- name
- category
- latitude
- longitude
- address
- plannedDateTime
- estimatedCost
- url
- phone
- notes
- completed

### Project

- id
- title
- description
- category
- priority
- status
- plannedStartDate
- targetDate
- estimatedCost
- actualCost
- notes

### ProjectTask

- id
- projectId
- title
- completed
- orderIndex

### BucketListItem

- id
- title
- description
- category
- location
- priority
- completed
- completedDate
- notes

## UI-állapot

Képernyőnként külön ViewModel legyen. A composable-ok lehetőleg állapotot kapjanak és eseményeket jelezzenek vissza, közvetlen adatbázis-kezelés nélkül.

## Térkép

A térképes szolgáltatót ne építsük be közvetlenül minden képernyőbe. Legyen külön `map` réteg, hogy később szolgáltatót lehessen cserélni.

A routing szolgáltatás feladata:

- pontokból útvonal létrehozása;
- polyline visszaadása;
- teljes távolság;
- opcionálisan menetidő.

A benzinköltség számítása ne a map providertől függjön.

## Verzió 1 fejlesztési sorrend

1. Android projekt + navigáció + theme
2. Kezdőlap + visszaszámláló
3. DataStore beállítások
4. napi kép
5. Room alapok
6. Projektek CRUD
7. Bakancslista CRUD
8. Motorostúra adatmodell + CRUD
9. túramegállók
10. térkép
11. routing
12. benzinköltség
13. útvonalanimáció
14. export / backup
15. release APK
