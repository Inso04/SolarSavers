■ Dette dokumentet er tiltenkt for personer som skal videreutvikle
appen, sette seg inn i den og fortsette å jobbe med
“kodestil”/praksis som er brukt.
■ Beskriver arkitekturen som er benyttet i appen, gir en overordnet
introduksjon til hvordan prosjektet er strukturert og formidler
arkitekturvalgene som er gjort for videreutvikling.
■ Beskrivelse av hvordan viktige objektorienterte prinsipper som
lav kobling og høy kohesjon samt design patterns som MVVM
og UDF er ivaretatt i løsningen.
■ Beskriv løsningen beregnet på lesere som skal jobbe med drift,
vedlikehold og videreutvikling av løsningen. Beskriv hvilke
teknologier og arkitektur som brukes i løsningen. Beskriv hvilket
API-nivå (Android versjon) dere har valgt, og hvorfor.



# ARCHITECTURE

This markdown file contains the following:

1. [Introduction to the project](#introduction)
2. [General architecture](#general-architecture)
3. [Principles](#principles)
4. [Coding style](#coding-style)
5. [Maintence and further development](#maintence-and-further-development)

<!-- Vurder om dette skal være med eller ikke -->
<!-- For easier evaluation of mandatory bullet points needed in the architecture.md file:

1. [General architecture](#general-architecture)
2. [Principles](#principles)
3. [Further development](#maintence-and-further-development)
4. [API-level](#api-level) -->

## Introduction
SolarSaver is an app contructed to tackle the problem of not having a good overview when figuring out whether or not to install solar panels.

The goal of SolarSaver is to give the user as much information as possible with regards to financial cost, estimate in power savings, e.g.

## General architecture
The architecture of SolarSaver can be devided into two major categories:

1. [Back-end systems (referred to as *data* in the project files)](#back-end-folders-and-files)
2. [Front-end systems (referred to as *ui* in the project files)](#frond-end-folders-and-files)

<br>
Each major category has their own unique sub-rules to how they are to be formatted.

### Back-end folders and files
Back-end folders are **<u>strictly</u>** to be created for screens that require API-calls. If a screen does not require API-calls, it is not to be represented in the data-folder.

Each back-end folder is to be represented by the following architecture:
```
[descriptive name, e.g. 'weather']
|
|
+--> ['datasource']
|        |
|        +--> [datasource-file]
|
|
+--> ['model']
|        |
|        +--> [API-call data class objects]
|
|
+--> ['repository']
         |
         +--> [repository-file]
```

Under no circumstances is this architecture to be deviated from.

### Frond-end folders and files
Front-end folders are less strict when it comes to it's content. Depending on the screen/task at hand, one can create several classes, objects and files under the same folder, or just a single file that is the screen itself.

Each screen is to be represented by its own folder. This standard is not to be deviated from, even if the only file needed for a screen is one file.

The normal formatting of a front-end folder is as follows:
```
[name of screen, without 'screen, e.g. 'finance']
|
|
+--> [nameofscreen.kt, e.g. FinanceScreen.kt]
|
|
+--> [uistate, e.g. FinanceUIState]
|
|
+--> [viewmodel, e.g. FinanceViewModel]
```
Certains screens is not required to have a UIState or viewmodel and can therefor deviate from this standard, by just having the screen.kt-file as the sole content.

#### Exception from front-end rule
In the project there is one exception from the front-end formatting rule: *utils*

utils is a folder where it's content is Composable-files, object, classes, e.g. that is found to be necessary across several files. utils is short for "utilities" and it's content is to be treated as such: Utilities.

The utils folder has no rules for it's content other than to be a folder where common items are to be created, stored and maintained.

### Other (skriv om dette navnet senere)
If a file is created that does not fit the description above, one is to store the file outside the two major categories.

In other words: It is to be created, stored and saved in the same folder as `MainActivity.kt`

## Principles
SolarSaver follows a set of strict principles regarding structure and architecture. These principles are defined below and given their respective descriptions as to why they are being followed.

### Low coupling and high cohesion
From the get-go, it was determined to have a clear structure for the code. The overall file-structure was categorized into front- and back-end, making the project highly organized and easy-to-read. 

Making a "highway" for data flow is also essential for an efficient system. Through low coupling, this is possible by making a set of few key points where data is transfered between levels (e.g. repository and viewmodel).

### MVVM (Model, View, and Viewmodel)
Throughout the code, MVVM has been a key-aspect. By having a datasource, repository, viewmodel and an own screen for displaying data, MVVM makes each part of the code (eg. weatherscreen, financescreen, etc.) clear and firm.

### UDF (Undirectional data flow)
Throughout the code, MVVM has been a key-aspect. By having a datasource, repository, viewmodel and an own screen for displaying data, MVVM makes each part of the code (eg. weatherscreen, financescreen, etc.) clear and firm.

## Coding style
Coding style in this project varies depending on which part you are coding. Again, we follow the two major categories defined previously in *General Architecture*:
1. [Back-end systems](#back-end)
2. [Frond-end systems](#front-end)

### Back-end
One of the key points in coding style for the back-end of the project, is descriptive method names. These names can range from short names, to long names spanning several words long. Examples of longer names is for example `getRegionFromCoordinates()` and `calculateAverage()`.

Alongside method names that describes what the method does, there are also "key words" that explains what kind of method it is. This can be interpreted as a "tag" for the method.

The key word is often the first word in the method's name. The three most used key words are:
- **get** -> Indicates that the method is retrieving something from somewhere (e.g. an API)
- **calculate** -> Signals that the method is doing a mathematical operation. Often it will be finding certain values where there are several variables that are in play, or finding averages
- **convert** -> Tells that the method is used for converting data from one type to another. A spesific example from the project is `convertCoordinatesToAddress()`, where input type is two integers and output is of the type `String?`

It is not compulsary to follow these key words, but it is highly advised to do so, given that these key words signal what the method does and its upmost key functions are.

If there are doubt of which to use or functions that fit several of the key words given above, one is to pick the most fitting key word for the given method that is questioned.

### Front-end
As with back-end, frond-end has its set norms. However, it deviates from the key words-rule and its rule for long, descriptive names.

Frond-end coding style focuses more on effectiveness by keeping variable names shorter, but still descriptive. **(SKRIV HVA SOM SKJER HVIS MAN SKAL HA FLERE VARIABLER AV SAMME TYPE!!!)** 

There are also several norms for universal variables, such as UIStates and ViewModels. For all files, these are to be declared as `uiState` and ``viewModel``, respectivly. Alongside follows the NavController, as ``navController``.

#### ViewModel
As stated, all viewmodels are to be naved ``viewModel`` as inputs. However, there are additional rules to viewmodels that are compulsary and has to be followed strictly.

Each viewmodel is to have the following architecture as a bare minimum. Example is a FinanceViewModel:
```kotlin
class FinanceViewModel : ViewModel() {
    private val _financeRepository: FinanceRepository = FinanceRepository()

    private val _financeUIState = MutableStateFlow(FinanceUIState())
    val financeUIState = _financeUIState.asStateFlow()
}
```

All viewmodels are to follow this architecture. A more general and descriptive architecture is as follows:
```
class *name + 'ViewModel'*: ViewModel() {
    private val _*name*+'Repostitory': *type of repository* = *repository*

    (Other repositories)

    private val _*name*+'UIState': *type of uistate* = MutableStateFlow(*uistate*)
    val _*name*+'UIState': *type of uistate* = _*name*+asStateFlow()
}
```
If one has to declare other repositories, one is to do so with the following two rules:
1. The "main repository" (the repository linked to the screen) is **<u>always</u>** to be declared first
2. All other repositories is to be declared in alphabetical order and without spacing inbetween

It is compulsary for all **private repositories** to start with a "_", to signal that the repository in question is private.


## Maintenance and further development
SolarSaver is a complex project, made up of 4 different APIs and numerous libraries and repositories. Therefor, it is crucial to understand the different components of the project, its role and how it works together with other components.

This section includes:
1. [Documentation](#documentation)
2. [Info about API-level](#api-level)
3. [Brief run-throught of the most important aspects of the code](#brief-run-throught)

### Documentation
To maintain SolarSaver's project files one has to read the following material:

#### Coordinate-calculation
> *API*: https://www.geonorge.no/

#### Finance
> *API*: https://www.hvakosterstrommen.no/strompris-api
>
> *Economical support from the Norwegian Government*: https://www.regjeringen.no/no/tema/energi/regjeringens-stromtiltak/id2900232/?expand=factbox2900261
>
> *Economical support from Enova*: https://www.enova.no/privat/alle-energitiltak/solenergi/solcelleanlegg/

#### Radiation calculations
> *API:* https://joint-research-centre.ec.europa.eu/photovoltaic-geographical-information-system-pvgis_en

#### Weather data
> *API:* https://frost.met.no/index.html

#### Map
> *API*: https://cloud.maptiler.com/auth/widget?next=https://cloud.maptiler.com/maps/
>
> *Maplibre*: https://maplibre.org/ 
>
> *Map repository*: https://github.com/ramani-maps/ramani-maps/tree/main/ramani-maplibre

Althought not required, it is strongly advised to read as much of the documentation as possible to gain a broader view on all components, their task at hand, and how they cooperate and communicate with one another.

### API-level
The API-level used during the project is API 26. SolarSaver is required to run at this API-level as a minimum, due to an implementation in ``FinanceViewModel`` that does not support any lower API-level than API-level 26.

### Brief run-throught
As stated earlier, the project is devided into two major categories: Front-end and back-end. This division will also be used for the run-throught.

#### Back-end
The project is using 4 APIs, one regarding each of the following topics:
- Coordinates/address
- Finance
- Radiation
- Weather

##### Coordinates
Coordinates is used for two major components: Calculating estimated power production by retrieving solar and weather data from given coordinates, and showing the address on a map.

The `CoordinatesRepository` has three methods, which are all used in various degrees in the project:
- `convertAddressToCoordinates()` -> Is used to find coordinates from a given address
- `convertCoordinatesToAddress()` -> Is used to change address if the user wants to click on the map to select the address that way
- `getRegionFromCoordinates()` -> Is used to find the region the address is located. Used across several APIs to retrieve data where a region is needed, e.g. finance API

##### Finance
Data retrieved from the Strømstøtte API is only used in the finance screen. The API operates on daily prices and does not have weekly, monthly or yearly averages. The code only retrieves one element from the API when it calls upon it: *NOK_per_kWh*.

The `FinanceRepository` has two methods, where only one is used:
- `getFinanceDataForDate()` -> Retrieves hour-by-hour energy prices in NOK
- `getAverageFinanceDataForDate()` -> Retrieves hour-by-hour energy prices in NOK, and calculates the average price of the day. **NB!** The method does an API call

##### Radiation
**(Spør Magnus senere om han kan skrive noe kort)**

The `RadiationRepository` has three methods:
- `getRadiationData()` -> Retrieves all radiation data over several years for both summer and winter months
- `getRadiationDataForMonth()` -> Retrieves radiation data for one specific month over several years
- `calculateAverage()` -> A helping method that splits the data into summer months data, winter months data and total (all-year-round) data

##### Weather
**(Spør Magnus senere om han kan skrive noe kort)**

The `WeatherRepository` contains the two following methods:
- `getCurrentWeatherData()` -> Retrieves, calculates and returns average weather data for temperature (in celsius), cloudiness (0-8) and snow on ground level (0-4)
- `getHistoricalAverageWeatherData()` -> Does the same as `getCurrentWeatherData()`, but over a certain timeframe

#### Front-end
The app has a total of 7 screens, alongside utilities used in various degree. 

##### Datascreen


##### FavoriteScreen


##### FinanceScreen
Creates an overview of all financial benefits and estimates. This includes support from the Norwegian government, support from Enova and an estimated savings per month.

For UI-changes, one is to do so in ``FinanceScreen.kt``. **NB:** There are three different possible states that can be found in ``FinanceScreen``:
- Normal (data is shown)
- Loading (data is loading)
- Screen not available (data is not available due to address being outside of Norway)

If one is to change the UI of one of these states, one has to make sure that they are in the correct part of the if-statements.

For back-end and data changes, one is to do so in ``FinanceViewModel.kt``. Certain methods, such as ``setUIState()``, ``runCalculations()`` and ``resetCalculations()`` are **<u>NOT</u>** to be re-written unless one is absolutely sure how to do so. These are helping methods that are linked towards the 

##### LocationScreen
<!-- 
Format:
*Kort oppsummert hva skjermen gjør*
*Hvordan videreutvikle/gjøre maintenance*
 -->

##### ProductionScreen


##### StartScreen
The simplest screen of all screens in the project. The start screen is an introduction screen that has an information button and a start button ("Kom i gang").

To change theme color, change the color of *themeColor*. Be advised: Changing theme color also changes the color of the buttons. The purple secondary color is a hex-color and can be changed in the first column's modifier.

The pentagon logo of SolarSaver is a .png and is therefore not easily changeable.

##### WeatherScreen

##### Utilities
All utilities have their own unique set of abilities and use cases. However, common for each utility is that it is used across several screens, viewmodels e.g.
