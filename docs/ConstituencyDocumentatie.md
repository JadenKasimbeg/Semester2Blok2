# ConstituencyController.java – REST API Controller

Deze controller beheert het ophalen van kiesdistrictdata (Constituency) via REST-endpoints.

## Endpoints

### `GET /constituency`

Haalt alle constituencies (kiesdistricten) op uit de database.

#### Response
- `200 OK` met een lijst van alle constituencies als JSON.

#### Voorbeeld Response (200 OK)
```json
[
  {
    "electionCategory": "Parlementair",
    "registeredName": "Partij A",
    "contestName": "Amsterdam",
    "validPartyVotes": 12000,
    "electionName": "Tweede Kamerverkiezing 2023",
    "electionIdentifier": "NL-2023-PARL",
    "affiliationIdentifier": 101,
    "contestIdentifier": 301,
    "validCandidateVotes": 11500,
    "electionDate": "2023-11-22",
    "candidateIdentifier": 501
  }
]
```

## `GET /constituency/contest/{contestName}`

Haalt alle constituencies op voor een specifieke contest (bijv. regio/stad).

### Parameters
- `contestName` (path): naam van het contestgebied, zoals `"Amsterdam"` of `"Rotterdam"`.

### Response
- `200 OK` met alle bijbehorende constituencies als JSON.

### Voorbeeld Request

### Voorbeeld Response (200 OK)
```json
[
  {
    "electionCategory": "TK_2023",
    "registeredName": "Partij A",
    "contestName": "Amsterdam",
    "validPartyVotes": 12000,
    "electionName": "Tweede Kamerverkiezing 2023",
    "electionIdentifier": "NL-2023-PARL",
    "affiliationIdentifier": 10,
    "contestIdentifier": 2,
    "validCandidateVotes": 11500,
    "electionDate": "2023-11-22",
    "candidateIdentifier": 50
  }
]
```
## Service en Model Klassen

### `ConstituencyService.java`

Deze serviceklasse bevat de businesslogica voor het opslaan en ophalen van constituencies.

- Biedt methoden om alle constituencies op te halen of te filteren op `contestName`.
- Kan data opslaan of initialiseren vanuit een `DutchElectionTransformer`.

---

### `Constituency.java`

Entiteit die een kiesdistrict representeert in de database.

- Bevat velden als `contestName`, `validPartyVotes`, `electionName`, enzovoorts.
- Wordt gemapt naar de database tabel `constituency`.
- Beheert onder andere stemtotalen en identifiers voor kandidaten en partijen.

---

### `ConstituencyRepository.java`

Interface die de database operaties voor constituencies regelt via Spring Data JPA.

- Extends `JpaRepository<Constituency, Long>` en biedt standaard CRUD-functionaliteit.
- Biedt ook de methode `getByContestName(String contestName)` om te filteren op contestgebied.
