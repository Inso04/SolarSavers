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
    else Failed
        DataSource->>Repository: Return coordinates 0, 0
    end
    Repository->>App: Returns a list of latitude & longitude coordinates

    App->>Repository: getRadiationData()
    Repository->>DataSource: getRadiationForLocation()
    DataSource->>Api: Calls on re.jrc.ec.europa.eu with given coordinates
    Api->>DataSource: Returns radiation from coordinates
    alt Success
        DataSource->>Repository: Returns a list of monthly radiation
    else Failed
        DataSource->>Repository: Returns an empty list
    end
    Repository->>Repository: calculateAverage()
    Repository->>App: Returns a list of average radiation for overall, summer & winter

    App->>Repository: getHistoricalAverageWeatherData()
    Repository->>DataSource: getLocationInfo()
    DataSource->>Api: Calls on frost.met.no with given coordinates, timeframe & elements
    Api->>DataSource: Returns a list of location info
    alt Success
        DataSource->>Repository: Returns "data" value (includes "source" values)
    else Failed
        DataSource->>Repository: Returns an empty list
    end
    Repository->>DataSource: getObservations()
    DataSource->>Api: Calls on frost.met.no with given ids, timeframe & elements
    Api->>DataSource: Returns a two-dimensional list with observation info
    alt Success
        DataSource->>Repository: Return a list of observationInfo-items
    else Failed
        DataSource->>Repository: Returns an empty list
    end
    Repository->>App: Returns a list of average temp, cloud & snow data
    
    App->>App: Calculates power production based on radiation & weather data 
    
    %% Add more to the alternative flows
    alt Success
        App->>Bruker: Shows expected power production

    else Failed
        App->>Bruker: Show error message
    end
```

# Aktivitetsdiagram
```mermaid
flowchart LR;
%%flowchart TB; 

    Start((Start))
    SAddress([Gives Address])
    SRoof([Gives Roof mesurements])
    Info([Print kwH production for address])

    continue{Continue?}

    End((End))

    Start-->SAddress
    SAddress-->SRoof
    SRoof-->continue
    continue--YES-->Info
    continue--NO-->End
    Info-->End
```
