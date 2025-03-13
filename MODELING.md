■ Beskrivelse og diagrammer, vi anbefaler å generere dem med
Mermaid som vist på forelesning. Se kravene til modellering
lenger ned i dette dokumentet. Ha med hvorfor diagrammet er
valgt og hva dere ønsker å med det.


# Klassediagram
```mermaid
classDiagram
%% Class definitions
class RadiationDatasource {
        - HttpClient ktorHttpClient
        + getRadiationForLocation(latitude, longitude) List~MonthlyRadiation~
    }

class RadiationRepository {
        - RadiationDatasource datasource
        + getRadiationData(latitude, longitude) List~Double~
        + getRadiationDataForMonth(latitude, longitude, month) Double
        - calculateAverage(items) List~Double~
    }

%% Class relations
%% ...

```
