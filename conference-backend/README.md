# Conference Backend : Spring Boot REST + H2 + Swagger (pour un front Angular)

Backend **monolithique RESTful** Spring Boot qui gère deux entités : **Conference** et **Organizer**.
Il est prêt à être appelé par un front Angular lancé sur `http://localhost:4200` (CORS configuré côté backend).

| Élément | Valeur |
|---|---|
| Java | 17+ |
| Spring Boot | 3.5.6 |
| Base de données | H2 en mémoire (rechargée à chaque démarrage avec `data.sql`) |
| Documentation | springdoc-openapi (Swagger UI) |
| Port | 8080 |

---

## ▶️ Démarrage

```bash
mvn spring-boot:run
```
(ou lancer `ConferenceBackendApplication` depuis IntelliJ / Eclipse / VS Code)

| URL | Rôle |
|---|---|
| http://localhost:8080/swagger-ui.html | Swagger UI (tester l'API) |
| http://localhost:8080/v3/api-docs | Contrat OpenAPI au format JSON |
| http://localhost:8080/h2-console | Console H2 : JDBC URL `jdbc:h2:mem:conferencedb`, user `sa`, mot de passe vide |

Tests d'intégration (API, règles métier, CORS, Swagger) : `mvn test`

---

## 🧩 Modèle

```mermaid
erDiagram
    CONFERENCE }o--o{ ORGANIZER : "organisée par"
    CONFERENCE {
        bigint id PK
        string title
        string description
        date conference_date
        int nbr_max
        int nbr_reservation
        string picture
    }
    ORGANIZER {
        bigint id PK
        string name
        string email UK
        string picture
        string university
    }
```

Relation **ManyToMany** : une conférence a plusieurs organisateurs, un organisateur peut organiser plusieurs conférences
(table de jointure `conference_organizer`, côté propriétaire : `Conference`).

Le JSON renvoyé correspond **exactement** aux classes Angular :

```typescript
export class Organizer {
  id!: number;
  name!: string;
  email!: string;
  picture!: string;      // ex : /images/organizers/o1.jpg
  university!: string;
}

export class Conference {
  id!: number;
  title!: string;
  description!: string;
  date!: string;         // format yyyy-MM-dd, ex : "2027-02-10"
  nbrMax!: number;
  nbrReservation!: number;
  picture!: string;      // ex : /images/conferences/c1.jpg
  organizers!: Organizer[];
}
```

> Les champs `picture` sont de simples **chemins** : les images sont servies par le front Angular
> (dossier `public/images/...` avec Angular 17+, ou `src/assets/images/...` avec `/assets/images/...` comme chemin).

---

## 📚 Endpoints

### Organizers : `/api/organizers`
| Méthode | URL | Description |
|---|---|---|
| GET | /api/organizers | Liste des organisateurs |
| GET | /api/organizers/{id} | Un organisateur |
| POST | /api/organizers | Créer (201 + en-tête `Location`) |
| PUT | /api/organizers/{id} | Modifier |
| DELETE | /api/organizers/{id} | Supprimer (204) ; il est d'abord retiré de ses conférences |
| GET | /api/organizers/{id}/conferences | Conférences d'un organisateur |

### Conferences : `/api/conferences`
| Méthode | URL | Description |
|---|---|---|
| GET | /api/conferences?title= | Liste triée par date, recherche optionnelle par titre |
| GET | /api/conferences/{id} | Une conférence avec ses organisateurs |
| POST | /api/conferences | Créer (201 + en-tête `Location`) |
| PUT | /api/conferences/{id} | Modifier (remplace aussi la liste des organisateurs) |
| DELETE | /api/conferences/{id} | Supprimer (204) |
| POST | /api/conferences/{id}/reservations | Réserver une place (`nbrReservation + 1`) |
| DELETE | /api/conferences/{id}/reservations | Annuler une réservation (`nbrReservation - 1`) |
| PUT | /api/conferences/{id}/organizers/{organizerId} | Ajouter un organisateur existant |
| DELETE | /api/conferences/{id}/organizers/{organizerId} | Retirer un organisateur |

### Exemple : créer une conférence
Les organisateurs doivent exister ; **seul leur `id` est lu** :
```json
POST /api/conferences
{
  "title": "Angular Signals",
  "description": "Atelier pratique",
  "date": "2027-06-01",
  "nbrMax": 50,
  "picture": "/images/conferences/c5.jpg",
  "organizers": [ { "id": 1 }, { "id": 3 } ]
}
```
`nbrReservation` est facultatif (0 par défaut). La réponse contient les organisateurs complets.

### Règles métier et codes d'erreur
| Cas | Code |
|---|---|
| Champ obligatoire manquant (`title`, `date`, `nbrMax`, `name`, `email`), email invalide, `nbrMax < 1` | 400 (+ détail par champ dans `errors`) |
| `nbrReservation > nbrMax`, organisateur sans `id`, date pas au format `yyyy-MM-dd` | 400 |
| Conférence ou organisateur introuvable | 404 |
| Email d'organisateur déjà utilisé (insensible à la casse) | 409 |
| Réservation sur une conférence complète / annulation alors que `nbrReservation = 0` | 409 |

Erreurs au format JSON **RFC 7807** (`ProblemDetail`) :
```json
{ "type": "about:blank", "title": "Conflit", "status": 409,
  "detail": "La conférence \"Microservices with Spring Cloud\" est complète",
  "instance": "/api/conferences/2/reservations" }
```

---

## 🌐 CORS : pourquoi et comment

Le front (`http://localhost:4200`) et l'API (`http://localhost:8080`) n'ont **pas la même origine** (le port diffère).
Sans configuration, le navigateur bloque les réponses de l'API avec l'erreur
*« has been blocked by CORS policy: No 'Access-Control-Allow-Origin' header »*.

La classe `common/config/CorsConfig.java` autorise l'origine du front sur `/api/**`
(méthodes GET, POST, PUT, PATCH, DELETE, OPTIONS ; tous les en-têtes ; en-tête `Location` exposé).
Pour les requêtes avec un corps JSON, le navigateur envoie d'abord une requête **preflight `OPTIONS`**, à laquelle Spring répond automatiquement.

Pour autoriser une autre origine (ex. un front déployé), modifier `application.properties` :
```properties
app.cors.allowed-origins=http://localhost:4200,https://mon-front.example.com
```

---

## 🅰️ Côté Angular (rappel)

```typescript
// app.config.ts
export const appConfig: ApplicationConfig = {
  providers: [provideRouter(routes), provideHttpClient()]
};

// conference.service.ts
@Injectable({ providedIn: 'root' })
export class ConferenceService {
  private apiUrl = 'http://localhost:8080/api/conferences';
  private http = inject(HttpClient);

  getAll(title?: string): Observable<Conference[]> {
    const params = title ? { params: { title } } : {};
    return this.http.get<Conference[]>(this.apiUrl, params);
  }
  getById(id: number): Observable<Conference> { return this.http.get<Conference>(`${this.apiUrl}/${id}`); }
  create(c: Partial<Conference>): Observable<Conference> { return this.http.post<Conference>(this.apiUrl, c); }
  update(id: number, c: Partial<Conference>): Observable<Conference> { return this.http.put<Conference>(`${this.apiUrl}/${id}`, c); }
  delete(id: number): Observable<void> { return this.http.delete<void>(`${this.apiUrl}/${id}`); }
  reserve(id: number): Observable<Conference> { return this.http.post<Conference>(`${this.apiUrl}/${id}/reservations`, {}); }
}
```

---

## 🗂️ Structure

```
src/main/java/com/awd/conference
├── ConferenceBackendApplication.java
├── common/
│   ├── config/      CorsConfig (CORS pour Angular), OpenApiConfig (Swagger)
│   └── exception/   GlobalExceptionHandler, ResourceNotFoundException, ConflictException, BadRequestException
├── conference/      controller/ dto/ entity/ mapper/ repository/ service/
└── organizer/       controller/ dto/ entity/ mapper/ repository/ service/
src/main/resources
├── application.properties   H2, JPA, CORS, Swagger
└── data.sql                 4 organisateurs, 4 conférences (dont une complète) et leurs liens
```

---

Projet préparé pour le module **Applications Web Distribuées (AWD)** : ESPRIT.
