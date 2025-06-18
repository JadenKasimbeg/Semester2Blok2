# PostController.java – REST API Controller

Deze controller beheert het aanmaken en ophalen van posts. Authenticatie gebeurt via JWT.

## Endpoints

### `POST /posts`

Maakt een nieuwe post aan gekoppeld aan de geauthenticeerde gebruiker.

#### Voorwaarden
- De gebruiker moet een geldige JWT-token meesturen in de Authorization header.
- Authorization header is verplicht.
- De gebruiker moet bestaan in de database.
- De post data moet in de request body als JSON worden meegegeven.
- Alleen het veld `content` is vereist in de body. Velden `user`, `timestamp` en `id` worden automatisch beheerd.

#### Request Headers
- `Authorization` (string): JWT-token in de vorm `Bearer <token>`

#### Request Body (JSON)
```json
{
  "content": "Dit is de inhoud van mijn post"
}
```

### `GET /posts`

Haalt alle posts op uit de database.

#### Voorwaarden
- Optioneel: authenticatie kan vereist zijn afhankelijk van implementatie (in jouw geval lijkt het open).

#### Response
- `200 OK` met een lijst van posts als JSON.
- `204 No Content` als er geen posts zijn.

#### Voorbeeld Request

#### Voorbeeld Response (200 OK)
```json
[
  {
    "id": 123,
    "content": "Dit is de inhoud van mijn post",
    "timestamp": "2025-06-16T14:35:20",
    "user": {
      "id": 45,
      "username": "johndoe"
    }
  },
  {
    "id": 124,
    "content": "Nog een andere post",
    "timestamp": "2025-06-17T09:12:05",
    "user": {
      "id": 46,
      "username": "janedoe"
    }
  }
]
```

## Service en Model Klassen

### `PostService.java`

Deze serviceklasse bevat de businesslogica voor posts. Hij handelt het opslaan en ophalen van posts af via de `PostRepository`.  
- Valideert dat een post een gebruiker heeft voordat deze opgeslagen wordt.  
- Biedt methoden om alle posts op te halen.

### `Post.java`

Entiteit die een post representeert in de database.  
- Bevat velden voor `id`, `content`, `timestamp` en een relatie naar de `User` die de post heeft aangemaakt.  
- Timestamp wordt automatisch gezet bij aanmaak.  
- Wordt gemapt naar de database tabel `posts`.

### `PostRepository.java`

Interface die de database operaties voor posts regelt via Spring Data JPA.  
- Extends `JpaRepository<Post, Long>` en biedt daarmee standaard CRUD-functionaliteit.

#### Voorbeelden 
```json

{
  "id": 123,
  "content": "Dit is de inhoud van mijn post",
  "timestamp": "2025-06-16T14:35:20",
  "user": {
    "id": 45,
    "username": "johndoe"
  }
}
```
```json
{
  "error": "Unauthorized",
  "message": "JWT token ontbreekt of is ongeldig"
}

```