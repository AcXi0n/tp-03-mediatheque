# API de la médiathèque - contrat v1

Rédigé par Inès Morel, pour l'équipe du portail web de la ville. Ce document fait
foi : si l'API ne fait pas ce qui est écrit ici, c'est l'API qui a tort.

## Démarrer l'API

```bash
./mvnw package -DskipTests
java -jar target/mediatheque-api.jar
```

L'API écoute sur le port **8080** (ou sur celui de la variable d'environnement
`PORT`). Les données sont en mémoire : elles repartent de zéro à chaque démarrage.

## Règles communes

- Le portail de la ville est servi depuis `https://portail.ville-les-tilleuls.example`.
  C'est le seul site qui appelle l'API depuis un navigateur.
- Les corps de requête et de réponse sont en JSON, encodés en UTF-8.
- Une erreur renvoie toujours un corps `{"erreur": "message lisible"}`, avec le code
  HTTP qui correspond :

| Code | Quand |
|---|---|
| `400 Bad Request` | La requête est mal formée : JSON invalide, champ manquant, paramètre trop court |
| `404 Not Found` | L'adhérent, le document ou la ressource n'existe pas |
| `409 Conflict` | La demande est bien formée, mais une règle métier la refuse (quota atteint, document déjà emprunté…) |

Le portail s'appuie sur ces codes pour afficher le bon message : il ne lit pas le
texte de l'erreur.

## Endpoints

### `GET /health`

État de l'API. Réponse `200` : `{"status": "UP"}`

### `GET /api/documents?titre=...`

Recherche dans le catalogue par titre, sans tenir compte des majuscules ni des
accents. Au plus **20** résultats.

- `titre` doit faire au moins 3 caractères, sinon `400`.
- Réponse `200`, une liste (éventuellement vide) :

```json
[
  { "code": "L-00001", "titre": "Les Misérables", "type": "LIVRE", "disponible": false }
]
```

**Exigence de performance** : le portail affiche les résultats pendant la frappe.
La recherche doit répondre en **moins de 300 ms**, y compris le samedi, quand une
vingtaine d'usagers cherchent en même temps.

### `GET /api/documents/{code}`

Un document. Réponse `200` (même format qu'un élément de la recherche), ou `404`.

### `POST /api/emprunts`

Emprunter un document.

```json
{ "adherent": "A-0002", "document": "L-00002" }
```

- `201 Created` : l'emprunt est enregistré.

```json
{ "adherent": "A-0002", "document": "L-00002", "dateEmprunt": "2026-11-26", "dateRetourPrevue": "2026-12-17" }
```

- `404` : adhérent ou document inconnu.
- `409` : emprunt refusé (document déjà emprunté, quota atteint).

### `POST /api/reservations`

Réserver un document (règles : [SPEC_RESERVATION.md](SPEC_RESERVATION.md)).

```json
{ "adherent": "A-0002", "document": "L-00001" }
```

- `201 Created` : la réservation est enregistrée, en attente.

```json
{ "adherent": "A-0002", "document": "L-00001", "statut": "EN_ATTENTE", "dateReservation": "2026-11-26", "dateLimiteRetrait": null }
```

- `404` : adhérent ou document inconnu.
- `409` : réservation refusée (document disponible en rayon, déjà réservé par cet
  adhérent, quota atteint…).

### `GET /api/adherents/{numero}/reservations`

Les réservations d'un adhérent, tous statuts confondus. Réponse `200`, une liste au
même format que ci-dessus, ou `404` si l'adhérent est inconnu.

## Données de démonstration

Chargées à chaque démarrage.

| Adhérent | Nom | Catégorie |
|---|---|---|
| `A-0001` | Mme Dupont | Adulte |
| `A-0002` | M. Petit | Adulte |
| `A-0003` | Mme Leroy | Adulte |
| `E-0001` | Léa Martin | Enfant |
| `S-0001` | Hugo Bernard | Étudiant |

| Document | Titre | Au démarrage |
|---|---|---|
| `L-00001` | Les Misérables | emprunté par Mme Dupont (`A-0001`) |
| `L-00002` | Le Petit Prince | disponible |
| `B-00001` | Astérix chez les Bretons | emprunté par Hugo Bernard (`S-0001`) |
| `V-00001` | Le Voyage de Chihiro | disponible |

Plus environ 100 000 documents générés (« Le jardin des étoiles, tome 1 », etc.).
