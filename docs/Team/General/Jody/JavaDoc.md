#  UserController.java – REST API Controller

Deze controller beheert de registratie en login van gebruikers via REST-endpoints. JWT wordt gebruikt voor authenticatie.

##  Endpoints

### `POST /users/register`

Registreert een nieuwe gebruiker.

####  Voorwaarden
- Het e-mailadres mag nog niet in gebruik zijn.
- Het wachtwoord moet minimaal 8 tekens lang zijn en voldoen aan een sterk wachtwoordpatroon:
    - bevat hoofdletters
    - bevat kleine letters
    - bevat cijfers
    - bevat speciale tekens

####  Request Body (JSON)
```json
{
  "email": "user@example.com",
  "password": "SterkW8woord!",
  "name": "Gebruikersnaam"
}
```

---

#  PartyController.java – Verkiezingsdata via REST API

Deze controller biedt endpoints om politieke partijen, stemmen per jaar, en woonplaatsen op te vragen. De data komt uit verkiezingsresultaten en is bedoeld voor presentatie en analyse.



##  Endpoints

### `GET /national/parties`

Geeft een lijst van partijen met het aantal stemmen.

####  Optionele Query Parameter:
- `level` _(default = "2023")_: Specificeer het niveau of jaar waarvoor stemmen worden opgehaald.

####  Response:
```json
[
  {
    "id": "XYZ",
    "partyName": "Partij Voorbeeld",
    "votes": 123456
  }
]
