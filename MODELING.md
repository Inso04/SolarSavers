■ Beskrivelse og diagrammer, vi anbefaler å generere dem med
Mermaid som vist på forelesning. Se kravene til modellering
lenger ned i dette dokumentet. Ha med hvorfor diagrammet er
valgt og hva dere ønsker å med det.

# Sekvensdiagram
```mermaid
sequenceDiagram
    actor Bruker
    participant App
    participant Repository
    participant DataSource
    participant Api

    Bruker->>App: Fill in address
    Bruker->>App: Fill in area, angle & direction for roof
    Bruker ->>App: Click on "next" button

    App->>Repository: convertAddressToCoordinates()
    Repository->>DataSource: convertAddressIntoCoordinates()
    DataSource->>Api: Calls on geonorge.no with given address
    Api->>DataSource: Returns address coordinates

    alt Success
        DataSource->>Repository: Returns address coordinates
        Repository->>App: Returns a list of latitude & longitude coordinates

        App->>Repository: getRadiationData()
        Repository->>DataSource: getRadiationForLocation()
        DataSource->>Api: Calls on re.jrc.ec.europa.eu with given coordinates
        Api->>DataSource: Returns radiation from coordinates

        alt Success
            DataSource->>Repository: Returns a list of monthly radiation
            Repository->>Repository: calculateAverage()
            Repository->>App: Returns a list of average radiation for overall, summer & winter

            App->>Repository: getHistoricalAverageWeatherData()
            Repository->>DataSource: getLocationInfo()
            DataSource->>Api: Calls on frost.met.no with given coordinates, timeframe & elements
            Api->>DataSource: Returns a list of location info
            
            alt Success
                DataSource->>Repository: Returns "data" value (includes "source" values)
                Repository->>DataSource: getObservations()
                DataSource->>Api: Calls on frost.met.no with given ids, timeframe & elements
                Api->>DataSource: Returns a two-dimensional list with observation info

                alt Success
                    DataSource->>Repository: Return a list of observationInfo-items
                    Repository->>App: Returns a list of average temp, cloud & snow data
                    App->>App: Calculates power production based on radiation & weather data 
                    App->>Bruker: Shows expected power production
                    
                else IllegalArgumentException
                    DataSource->>Repository: Throws an IllegalArgumentException
                    Repository->>App: Throws an IllegalArgumentException
                    App->>Bruker: Snackbar pop-up with error message
                else Exception
                    DataSource->>Repository: Throws an exception
                    Repository->>App: Throws an exception
                    App->>Bruker: Snackbar pop-up with error message
                end

            else IllegalArgumentException
                DataSource->>Repository: Throws an IllegalArgumentException
                Repository->>App: Throws an IllegalArgumentException
                App->>Bruker: Snackbar pop-up with error message
            else Exception
                DataSource->>Repository: Throws an exception
                Repository->>App: Throws an exception
                App->>Bruker: Snackbar pop-up with error message
            end

        else IllegalArgumentException
            DataSource->>Repository: Throws an IllegalArgumentException
            Repository->>App: Throws an IllegalArgumentException
            App->>Bruker: Snackbar pop-up with error message
        else Exception
            DataSource->>Repository: Throws an exception
            Repository->>App: Throws an exception
            App->>Bruker: Snackbar pop-up with error message
        end

    else IllegalArgumentException
        DataSource->>Repository: Throws an IllegalArgumentException
        Repository->>App: Throws an IllegalArgumentException
        App->>Bruker: Snackbar pop-up with error message
    else Exception
        DataSource->>Repository: Throws an exception
        Repository->>App: Throws an exception
        App->>Bruker: Snackbar pop-up with error message
    end
```

# Aktivitetsdiagram
```mermaid
flowchart LR
%%flowchart TB
    Start((Start))
    Address([Fill in address])
    Roof([Fill in area, angle & direction for roof])
    AddrToCoord([Convert address to coordinates])

    getRad([Get radiation data])
    getWeather([Get historical weather data])
    calculate([Calculate power production])

    Info([Show expected power production])

    Snack1([Show Snackbar with 'Invalid Address'])
    Snack2([Show Snackbar with 'Error fetching radiation data'])
    Snack3([Show Snackbar with 'Error fetching weather data'])

    Button{Click on 'Beregn estimert energi' button}
    ConSuccess{Is conversion successful?}
    RadSuccess{Is radiation data successful?} 
    WeatherSuccess{Is weather data successful?} 

    End((End))

    Start-->Address
    Address-->Roof
    Roof-->Button
    Button-->AddrToCoord

    AddrToCoord-->ConSuccess
    ConSuccess-- YES -->getRad
    ConSuccess-- NO -->Snack1

    getRad-->RadSuccess
    RadSuccess-- YES -->getWeather
    RadSuccess-- NO -->Snack2

    getWeather-->WeatherSuccess
    WeatherSuccess-- YES -->calculate
    WeatherSuccess-- NO -->Snack3

    calculate-->Info

    Snack1-->End
    Snack2-->End
    Snack3-->End
    Info-->End
```
