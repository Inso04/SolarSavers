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

**General architecture**<br>
(Skal jeg i det hele tatt skrive noe her...?)

**Principles**<br>
*Low coupling (& high cohesion?)*: From the get-go, it was determined to have a clear structure for the code. The overall file-structure was categorized into front- and back-end, making the project highly organized and easy-to-read. Making a "highway" for data flow is also essential for an efficient system.

*High cohesion*: ...

*MVVM*: Throughout the code, MVVM has been a key-aspect. By having a datasource, repository, viewmodel and an own screen for displaying data, MVVM makes each part of the code (eg. weatherscreen, financescreen, etc.) clear and firm.

*UDF*: By outlining the code by making sure that states flow "down" and events flow "up", UDF (Unidirectional data flow) is upheld. For every bit of code in SolarSaver, when a state is changed, a signal (state) is sent downwards in the code. This will trigger a new event, which is sent in return (upwards in the code).

**Further development**<br>
The ideal API required for the project is API 36. The reason for this is because of a function used in ``FinancialViewModel`` for retrieving the current date.
