■ Beskrivelse og diagrammer, vi anbefaler å generere dem med
Mermaid som vist på forelesning. Se kravene til modellering
lenger ned i dette dokumentet. Ha med hvorfor diagrammet er
valgt og hva dere ønsker å med det.

# Sekvensdiagram
```mermaid
sequenceDiagram
    actor Bruker
    participant App
    participant Api

    Bruker->>App: Fill in address
    Bruker->>App: Fill in area, angle & direction for roof
    Bruker ->>App: Click on "next" button
    App->>Api: getRadiationData()
    App->>Api: getCurrentWeatherdata()
    App->>Api: getHistoricalAverageWeatherData()
    
    alt Suksess
        Api->>Api: Weather data is returned
        Api->>App: kW/month & average temp/month is returned
        App->>Bruker: Shows expected power production
    else feil
        Api->>App: Error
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
