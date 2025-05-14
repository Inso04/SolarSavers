■ Beskrivelse og diagrammer, vi anbefaler å generere dem med
Mermaid som vist på forelesning. Se kravene til modellering
lenger ned i dette dokumentet. Ha med hvorfor diagrammet er
valgt og hva dere ønsker å med det.


# Sekvensdiagram
Requirements: 
- The user has a working phone with internet/wifi
- The address written during the diagram exists in Norway
- The app is "fresh", meaning no favorites added
- The user knows the area and degree for the roof, and estimated power usage

```mermaid
sequenceDiagram
    actor Bruker
    participant App
    participant Repository
    participant DataSource
    participant Api

## Start screen
    Bruker->>App: Click "Kom i gang" button

## Location screen
    Bruker->>App: Fill in address
    Bruker->>App: Click on keyboard done button
    App->>Repository: convertAddressToCoordinates()
    Repository->>DataSource: convertAddressIntoCoordinates()
    DataSource->>Api: Calls on geonorge.no with given address
    Api->>DataSource: Returns address coordinates
    DataSource->>Repository: Returns address coordinates
    Repository->>App: Returns a list of latitude & longitude coordinates
    Bruker->>App: Click "Ferdig" button

## Radiation repo
    App->>Repository: getRadiationData()
    Repository->>DataSource: getRadiationForLocation()
    DataSource->>Api: Calls on re.jrc.ec.europa.eu with given coordinates
    Api->>DataSource: Returns radiation from coordinates
    DataSource->>Repository: Returns a list of monthly radiation
    DataSource->>Repository: Returns a list of monthly radiation
    Repository->>Repository: calculateAverage()
    Repository->>App: Returns a list of average radiation for overall, summer & winter

## Weather repo
    App->>Repository: getHistoricalAverageWeatherData()
    Repository->>DataSource: getLocationInfo()
    DataSource->>Api: Calls on frost.met.no with given coordinates, timeframe & elements
    Api->>DataSource: Returns a list of location info
    DataSource->>Repository: Returns "data" value (includes "source" values)
    Repository->>DataSource: getObservations()
    DataSource->>Api: Calls on frost.met.no with given ids, timeframe & elements
    Api->>DataSource: Returns a two-dimensional list with observation info
    DataSource->>Repository: Return a list of observationInfo-items
    Repository->>App: Returns a list of average temp, cloud & snow data

## Data screen
    Bruker->>App: Fill in area, angle & direction for roof
    Bruker ->>App: Click on "next" button

## Production screen
    App->>App: Calculates power production based on radiation & weather data 
    App->>Bruker: Shows expected power production

## Finance screen
    Bruker->>App: Clicks on finance screen button on bottombar
    Bruker->>App: Writes estimated energy consumption
    App->>Bruker: Shows estimated saving, energy- and enova support

## Weather screen
Bruker->>App: Clicks on weather screen button on bottombar
App->>Bruker: Shows todays cloud-, radiation-, snowlevel and temp
```

# Aktivitetsdiagram
Requirements: 
- The user has a working phone with internet/wifi
- The address written during the diagram exists in Norway
- The app is "fresh", meaning no favorites added
- The user knows the area and degree for the roof, and estimated power usage
```mermaid
flowchart TB
    Start((Start))

    Address([Fill in address])
    Roof([Fill in area, angle & direction for roof])
    Finance([Fill inn estimated power usage])
    AddrToCoord([Convert address to coordinates])

    getRad([Get radiation data])
    getWeather([Get historical weather data])
    calculate([Calculate power production])

    PowerInfo([Show expected power production])
    FinanceInfo([Show expected saving and support])
    WeatherInfo([Show expected weather today])

    Snack1([Show Snackbar with 'Invalid Address'])
    Snack2([Show Snackbar with 'Error fetching radiation data'])
    Snack3([Show Snackbar with 'Error fetching weather data'])

    Startbutton{Click on 'Kom i gang' button}
    Donebutton{Click on keyboard's done button}
    RadButton{Click on 'Beregn estimert energi' button}
    FinanceButton{Click on finance button on bottombar}
    WeatherButton{Click on weather button on bottombar}

    ConSuccess{Is conversion successful?}
    RadSuccess{Is radiation data successful?} 
    WeatherSuccess{Is weather data successful?} 

    End((End))

    Start-->Startbutton
    Startbutton-->Address
    Address-->Donebutton
    Donebutton-->AddrToCoord
    AddrToCoord-->ConSuccess
    
    ConSuccess-- YES -->Roof
    ConSuccess-- NO -->Snack1
    Roof-->RadButton
    RadButton-->getRad

    getRad-->RadSuccess
    RadSuccess-- YES -->getWeather
    RadSuccess-- NO -->Snack2

    getWeather-->WeatherSuccess
    WeatherSuccess-- YES -->calculate
    WeatherSuccess-- NO -->Snack3

    calculate-->PowerInfo
    PowerInfo-->FinanceButton
    FinanceButton-->Finance
    Finance-->FinanceInfo

    FinanceInfo-->WeatherButton
    WeatherButton-->WeatherInfo

    Snack1-->End
    Snack2-->End
    Snack3-->End
    WeatherInfo-->End
```

# Klassediagram
Klassediagrammene er her for at utviklere skal ha oversikt over hvilke klasser vi har i appen og sammenhengene mellom dem.
## Activities
```mermaid
classDiagram
direction LR
    %% UI Layer - Activities
    class MainActivity {
        +onCreate(savedInstanceState: Bundle)
    }
```

## Data
```mermaid
classDiagram
direction LR
%% Class definitions

    %% UI Layer -  ViewModels
    class DataViewModel {
        -_weatherRepository: WeatherRepository
        -_radiationRepository: RadiationRepository
        -solarPowerJob: Job?
        -favouriteDao: FavouriteDao
        -resViewModel: ResultViewModel
        -_dataUIState: MutableStateFlow<DataUIState>
        +dataUIState: StateFlow<DataUIState>
        +setPosition(latitude: Double, longitude: Double)
        +updateStatesFromFavorites(area: String, degrees: String, direction: Name)
        +onButtonClick()
        +setAddressAndFav(address: String, fav: Boolean)
        -calculateSolarPower()
        -getOneYearTimeFrame(): String
        -setSnackBarMessage(msg: String)
        +onChangedNickName(): Boolean
        +clearErrorMessage()
        +updateNicknameDialog()
        +updateNickame(name: String)
        +clearSnackBarMessage()
        +updateArea(value: String)
        +updateDegrees(value: String)
        +updateDirection(value: Name)
        +zoomIn()
        +zoomOut()
        +showDialog()
        +hideDialog()
        +setOnline(value: Boolean)
        +resetUIState()
    }
    class FavouriteScreenViewModel {
        -dataViewModel: DataViewModel
        -_uiState: MutableStateFlow<FavouriteUIState>
        +uiState: StateFlow<FavouriteUIState>
        -favouriteDao: FavouriteDao
        +setFavouriteToEdit(favorite: Favourite?)
        +setFavouriteToDelete(favorite: Favourite?)
        +updateFavourites()
        +onChosenFavourite(fav: Favourite)
        +setEditDialog(value: Boolean)
        +onChangedLabel(oldLabel: String, newLabel: String)
        +onDeleteFavourite(fav: Favourite)
        +onInputChange(nickname: String)
        +setOnline(value: Boolean)
        +setSnackBarMessage(value: String?)
        +setShowInfoDialog(value: Boolean)
    }
    class FinanceViewModel {
        -_financeRepository: FinanceRepository
        -coordinateRepository: CoordinateRepository
        -_financeUIState: MutableStateFlow<FinanceUIState>
        +financeUIState: StateFlow<FinanceUIState>
        -_financeUIStateGetter: FinanceUIState
        -_dailyDataList: List<Double>
        +setUIState(lat: Double, lon: Double, kwh: Double)
        +runCalculations()
        -findDailyCost(year: Int, month: Int, day: Int, area: String)
        +calculateGovernmentalSupport()
        +calculateEnovaSupport()
        +calculateEstimatedSavingsPerMonth()
        +resetUIState()
        +setPower(power: String)
        +showDialog()
        +hideDialog()
        +setSnackBarMessage(value: String?)
        +setOnline(value: Boolean)
    }
    class LocationScreenViewModel {
        -_coordinateRepository: CoordinateRepository
        -_locationUIState: MutableStateFlow<LocationUIState>
        +locationUIState: StateFlow<LocationUIState>
        +onAddressChange(newString: String)
        +onAddressCommitted()
        +onCoordinateChange(coordinate: LatLng)
        +zoomIn()
        +zoomOut()
        -setCameraPosition(target: LatLng?, zoom: Double?)
        -isValidAddress(address: String): Boolean
        -setSnackBarMessage(msg: String?)
        +setFav(bool: Boolean)
        +clearSnackBarMessage()
        +showDialog()
        +hideDialog()
        +setOnline(value: Boolean)
    }
    class ProductionScreenViewModel {
        -_productionUIState: MutableStateFlow<ProductionUIState>
        +productionUIState: StateFlow<ProductionUIState>
        +setUIState(lat: Double, lon: Double, powerProd: Double, roofArea: Double, direction: Name, radiation: Double)
        -setSnackBarMessage(msg: String?)
        +calculateNumPanels(area: Double)
        +calculatePerPanel(incomingEnergy: Double)
        +setAffectDegree(direction: Name)
        +zoomIn()
        +zoomOut()
        +clearSnackBarMessage()
        +showDialog()
        +hideDialog()
        +setOnline(value: Boolean)
        +resetUIState()
    }
    class ResultViewModel {
        -weatherViewModel: WeatherViewModel
        -financeViewModel: FinanceViewModel
        -productionViewModel: ProductionScreenViewModel
        +setAllUIStatesAndCallFunctions(lat: Double, lon: Double, cluod: Double, Snow: Double, Radiation: Double, powerProd: Double, roofArea: Double, roofDirection: Name)
        +resetUIStates()
    }
    class WeatherViewModel {
        -_weatherUIState: MutableStateFlow<WeatherUIState>
        +weatherUIState: StateFlow<WeatherUIState>
        +setUIState(cloud: Double, snow: Double, temperature: Double, radiation: Double)
        +showDialog()
        +hideDialog()
        +calculateSnowLevel(): String
        +calculateCloudLevel(): String
        +calculateRadiationLevel(): String
        +setOnline(value: Boolean)
        +resetUIState()
        -setSnackBarMessage(msg: String?)
    }

    %% UI Layer - States
    class DataUIState {
        +address: String 
        +expectedPowerProduction: Double 
        +incomingSolarEnergy: Double 
        +temperature: Double 
        +roofArea: String 
        +roofDegrees: String 
        +roofDirection: Name 
        +snackBarMessage: String? 
        +latitude: Double 
        +longitude: Double 
        +cloud: Double 
        +snow: Double 
        +zoom: Double 
        +showDialog: Boolean 
        +errorMessage: String? 
        +nickname: String 
        +isFavourited: Boolean 
        +jobFinished: Boolean 
        +showNicknameDialog: Boolean 
        +hasInternet: Boolean
    }
    class FavouriteUIState {
        +favorites: List<Favourite>
        +labelInput: String
        +showDialog: Boolean
        +showEditDialog: Boolean
        +snackbarMessage: String?
        +showInfoDialog: Boolean
        +itemToEdit: Favourite?
        +itemToDelete: Favourite?
        +hasInternet: Boolean
    }
    class FinanceUIState {
        +dailyDataList: List<Double>
        +savingsPerMonth: Double
        +governmentalSupport: Double
        +enovaSupport: Int
        +lat: Double
        +lon: Double
        +finished: Boolean
        +power: String
        +showDialog: Boolean
        +snachBarMessage: String?
        +hasInternet: Boolean
        +kWhPerMonth: Double
        +area: String
        +internationalPointer: Boolean
    }
    class LocationUIState {
        +address: String
        +coordinate: LatLng?
        +cameraPosition: CameraPosition
        +hasLocation: Boolean
        +snackBarMessage: String?
        +showDialog: Boolean
        +isFavorited: Boolean
        +hasInternet: Boolean
    }
    class ProductionUIState {
        +expectedPowerProduction: Double
        +roofDirection: Name
        +snackBarMessage: String?
        +latitude: Double
        +longitude: Double
        +zoom: Double
        +showDialog: Boolean
        +affectDegree: AffectDegree
        +numPanels: Int
        +perPanel: Int
        +isOnline: Boolean
    }
    class WeatherUIState {
        +cloud: Double
        +temperature: Double
        +snow: Double
        +radiation: Double
        +radiationSummer: Double
        +radiationWinter: Double
        +showDialog: Boolean
        +snackBarMessage: String?
        +hasInternet: Boolean
    }

    %% UI Layer - Utils
    class AffectDegree {
        <<enumeration>>
        +GOOD
        +OKAY
        +BAD
    }
    class PriceArea {
        <<enumeration>>
        +NO1
        +NO2
        +NO3
        +NO4
        +NO5
        +fetchName(): String
    }
    class InformationCardList {
        +informationList: List~List~Any?~~
        +forFavorites(): InformationCardList
    }
    class Direction {
        <<enumeration>>
        +NORTH
        +SOUTH
        +EAST
        +WEST
        +fetchName(): String
    }
    class Name {
        <<Interface>>
        +fetchName(): String
    }

    %% Data Layer - Repositories
    class CoordinateRepository {
        -datasource: GeoNorgeDatasource
        +convertAddressToCoordinates(address: String,): LatLng?
        +convertCoordinatesToAddress(lat: Double, lon: Double): String?
        +getRegionFromCoordinates(lat: Double, lon: Double): String?
    }
    class FavouriteDao {
        <<Interface>>
        +getAll(): List<Favourite>
        +findByName(nickname: String): Favourite?
        +insertAll(vararg favourites: Favourite)
        +delete(favourite: Favourite)
        +updateNickname(oldNickName: String, newNickName: String)
    }
    class FinanceRepository {
            -_datasource: FinanceDataSource
            +getFinanceDataForDate(year: Int, month: Int, day: Int, area: String): List<Double>
            +getAverageFinanceDataForDate(year: Int, month: Int, day: Int, area: String): List<Double>
        }
    class RadiationRepository {
        -datasource: RadiationDatasource
        +getRadiationData(latitude: Double, longitude: Double): List<Double>
        +getRadiationDataForMonth(latitude: Double, longitude: Double, month: Int): Double
        -calculateAverage(items: List<MonthlyRadiation>): List<Double>
    }
    class WeatherRepository {
        -datasource: FrostDatasource
        +getCurrentWeatherData(longitude: Double, latitude: Double): List<Double>
        +getHistoricalAverageWeatherData(longitude: Double, latitude: Double, timeframe: String): List<Double>
    }

    %% Data Layer - Datasources
    class GeoNorgeDatasource {
        -ktorHttpClient: HttpClient
        +convertAddressIntoCoordinates(address: String): AddressInfo
        +updateNickname(oldNickName: String, newNickName: String)
        +fun getRegionFromCoordinates(lat: Double, lon: Double): RegionInfo
    }
    class AppDatabase {
            <<Abstract>>
            +favouriteDao(): FavouriteDao*
        }
    class FinanceDataSource {
            -ktorHttpClient: HttpClient
            +getFinanceDataForDate(year: String, month: String, day: String, area: String): List<FinanceInfo>
        }
    class RadiationDatasource {
        -ktorHttpClient: HttpClient
        +getRadiationForLocation(latitude: Double, longitude: Double): List<MonthlyRadiation>
    }
    class FrostDatasource {
        -clientId: String
        -clientPassword: String
        -ktorHttpClient: HttpClient
        +getLocationInfo(longitude: Double, latitude: Double, timeframe: String): List<LocationInfo>
        +getObservations(ids: List<String>, timeframe: String): List<ObservationInfo>
    }

    %% DataLayer - Model (data classes)
    class AddressOutput {
        +addresses: List<AddressMeta>
    }

    class AddressMeta {
        +representation: AddressInfo
    }

    class AddressInfo {
        +lat: Double,
        +lon: Double
    }

    class CoordinateOutput {
        +addresses: List<CoordinateInfo>
    }

    class CoordinateInfo {
        +addressText: String
    }

    class RegionOutput {
        +addresses: List<RegionInfo>
    }

    class RegionInfo {
        +municipality: String
    }
    class Favourite {
        +nickname: String,
        +address: String,
        +lat: Double,
        +lon: Double,
        +area: String,
        +degrees: String,
        +direction: String,
    }
    class FinanceInfo {
        +NOK_per_kWh: Double,
        +EUR_per_kWh: Double,
        +EXR: Double,
        +time_start: String,
        +time_end: String
    }
    class FinanceInfoList {
        +financeInfoList: List<FinanceInfo>
    }
    class RadiationOutputs {
        +outputs: Outputs
    }
    class Outputs {
        +monthly: List<MonthlyRadiation>
    }
    class MonthlyRadiation {
        +year: Int,
        +Month: Int,
        +radiation: Double,
    }
    class MetaDataLocation {
        +data List<LocationInfo>
    }
    class LocationInfo {
        +id: String
    }
    class OutputObservation {
        +data: List<ObservationMetaData>
    }
    class ObservationMetaData {
        +Observations: List<ObservationInfo>
    }
    class ObservationInfo {
        elementId: String
        +value: Double
    }

   %% Class Relations
    %% UI Layer - ViewModels to the left
    ResultViewModel "1" --> "1" FinanceViewModel
    ResultViewModel "1" --> "1" ProductionScreenViewModel
    ResultViewModel "1" --> "1" WeatherViewModel

    DataViewModel "1" --* "1" WeatherRepository
    DataViewModel "1" --* "1" RadiationRepository
    DataViewModel "1" --> "1" FavouriteDao
    DataViewModel "1" --> "1" ResultViewModel
    DataViewModel "1" --* "1" DataUIState

    FavouriteScreenViewModel "1" --> "1" DataViewModel
    FavouriteScreenViewModel "1" --* "1" FavouriteUIState
    FavouriteScreenViewModel "1" --> "1" FavouriteDao

    FinanceViewModel "1" --* "1" FinanceRepository
    FinanceViewModel "1" --* "1" CoordinateRepository
    FinanceViewModel "1" --* "1" FinanceUIState

    LocationScreenViewModel "1" --* "1" CoordinateRepository
    LocationScreenViewModel "1" --* "1" LocationUIState

    ProductionScreenViewModel "1" --* "1" ProductionUIState

    WeatherViewModel "1" --* "1" WeatherUIState

    %% UI Layer - States to the left
    DataUIState "1" --> "1" Name

    FavouriteUIState "1" --* "*" Favourite
    Favourite "1" --> "1" Name

    ProductionUIState "1" --> "1" Name
    ProductionUIState "1" --> "1" AffectDegree

    %% Data Layer - Repositories to the left
    CoordinateRepository "1" --* "1" GeoNorgeDatasource

    FinanceRepository "1" --* "1" FinanceDataSource

    RadiationRepository "1" --* "1" RadiationDatasource

    WeatherRepository "1" --* "1" FrostDatasource

    %% Data Layer - Model Classes
    AddressOutput "1" --* "*" AddressMeta
    AddressMeta "1" --* "*" AddressInfo

    CoordinateOutput "1" --* "*" CoordinateInfo

    RegionOutput "1" --* "*" RegionInfo

    Favourite "1" --> "1" Direction

    FinanceInfoList "1" --* "*" FinanceInfo

    RadiationOutputs "1" --* "*" Outputs
    Outputs "1" --* "*" MonthlyRadiation

    MetaDataLocation "1" --* "*" LocationInfo
    OutputObservation "1" --* "*" ObservationMetaData
    ObservationMetaData "1" --* "*" ObservationInfo

    %% Enums
    Direction --|> Name
    PriceArea --|> Name
```
# Use case-diagram
Use case-diagram hjelper utviklere med å forstå kravene og gir en visuell oversikt over systemets funksjonalitet og hvordan brukere interagerer med det.
``` mermaid
graph TD
    A[Homeowner] -->|Uses| B(Estimate Solar Power Production)
    B --> C[Enter Address and Roof Details]
    B --> D[View Estimated Energy Output]
    B --> E[Fetch Coordinates from Address]
    B --> F[Retrieve Radiation Data]
    B --> G[Get Weather Data]
    B --> H[Calculate Net Radiation]
    B --> I[Calculate Power Production]
    A --> J(Manage Favorite Estimates)
    J --> K[Save Estimate to Favorites]
    J --> L[View Favorite Estimates]
```
``` mermaid
graph TD
    A[Homeowner] -->|Uses| B(Use Location Picker)
    A -->|Uses| C(View Weather Trends)
    A -->|Uses| D(View Finance Info)
    A -->|Uses| E(View Detailed Data)
    A -->|Uses| F(Save to Favorites)
    A -->|Uses| G(View Saved Estimates)
    A -->|Uses| H(Open Estimate Details)

```
# Use case-beskrivelse 
Use case-beskrivelse hjelper utviklere med å forstå systemets funksjonelle krav og gir en detaljert beskrivelse av hvordan brukere interagerer med systemet.

Brukstilfelle: Estimering av solenergiproduksjon for en boligeiendom

Navn: Anslå solenergiproduksjon
actor: Huseier (bruker)
Mål: Å estimere forventet månedlig solenergiproduksjon for en gitt eiendom, og kunne lagre og utforske resultatene (f.eks. favoritter, vær- og finansdata).

Forutsetninger (preconditions):
   •	Brukeren har en enhet med SolarSaver-appen installert (Android-basert, gitt koden).
   •	Appen har internettilgang for å hente data fra eksterne APIer (GeoNorge, PVGIS, Frost).
   •	Brukeren kjenner sin adresse og grunnleggende takdetaljer (areal, vinkel, retning).

Hovedscenario for suksess:

1.	Start appen:
   •    Brukeren åpner SolarSaver-appen. Startskjermen vises.

2.	Skriv inn adresse:
   •	Brukeren skriver inn adresse.
   •	De fyller inn takareal, takvinkel og velger himmelretning.

3.	Start beregning:
   •	Brukeren trykker på knappen "Beregn estimert energi".
   •	Appen henter koordinater via GeoNorge, stråling via PVGIS og værdata via Frost.

4.	Justering og beregning:
   •	Appen justerer strålingsdata basert på værforhold.
   •	Deretter beregnes månedlig strømproduksjon.

5.	Vis resultat
   .    Resultater vises, inkludert innkommende stråling og estimert kWh-produksjon.

6.	Lagre som favoritt
   .    Brukeren kan trykke "Legg til favoritt" for å lagre beregningen lokalt i Room-database.

7.   Se favoritter
   .    Brukeren åpner Favoritter-skjermen.
   .    En liste over lagrede estimater vises; brukeren kan åpne detaljer.

8.   Utforsk tilleggdata (valgfritt)
    .   Brukeren kan se detaljerte værdata (Vær-skjerm).
    .   Utforske økonomisk informasjon (Finans-skjerm).
    .   Bruke kart for å velge adresse visuelt.

Postbetingelser (Postconditions):
   •	Brukeren får se estimert solenergi og kan lagre eller gjenbruke data senere.
   •    Favoritter er lagret lokalt og tilgjengelig.
   •    Ekstern data om vær og økonomi er tilgjengelig.

Unntak:
   •    Ugyldig input (f.eks. feil adresse) kan gi standardverdier.
   •    Dersom APIer er utilgjengelige, kan null- eller reserveverdier vises.
   •    Tegn som Æ, Ø og Å kan føre til feil ved visse oppslag.
