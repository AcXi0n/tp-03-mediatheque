# Notes MED-302

- Écart trouvé : `POST /api/reservations` retournait `200` lorsqu'une réservation était refusée, alors que le contrat exige `409 Conflict` pour une règle métier refusée.
- Correction : `ServeurApi.reserver()` retourne désormais `409` avec un corps `{"erreur": ...}`.

# Notes MED-304

| Nombre d'usagers | Mesure | P95 (ms) | Débit (requêtes/s) |
|---|---|---|---|
| 1 | Avant correction | 94.45 | 15.02 |
| 20 | Avant correction | 1068.00 | 19.19 |
| 1 | Après correction | 7.00 | 142.05 |
| 20 | Après correction | 11.00 | 472.81 |

# Notes MED-305

- CORS : remplacement de l'origine `*` par l'origine unique autorisée dans `docs/API.md`. Une réponse refuse désormais toute origine non autorisée.
- `Content-Security-Policy` : ajoutée pour interdire tout contenu actif non autorisé et l'encapsulation dans une frame.
- `X-Content-Type-Options: nosniff` : ajouté pour empêcher les navigateurs d'interpréter un contenu JSON avec un autre type.
- `X-Frame-Options: DENY` : ajouté pour bloquer l'affichage de l'API dans une frame.
- `Cache-Control: no-store` : ajouté afin d'éviter la mise en cache de réponses portant des données personnelles ou métier.
- `Referrer-Policy: no-referrer` : ajouté pour ne pas divulguer l'adresse de l'API dans les référents sortants.
- `Permissions-Policy` : ajoutée pour désactiver les fonctionnalités navigateur géolocalisation, caméra et microphone inutiles pour l'API.
- `.zap/rules.tsv` : initialement vide. Les alertes ZAP seront ignorées uniquement après inspection du rapport, avec une justification dans ce fichier et une entrée ci-dessous.
- **CSP: Failure to Define Directive with No Fallback** : corrigé en déclarant explicitement `base-uri 'none'`, `form-action 'none'`, `object-src 'none'` et `frame-ancestors 'none'`, sans rechercher d'ignorance ZAP.
- **Cross-Origin-Embedder-Policy Header Missing or Invalid** : corrigé avec `Cross-Origin-Embedder-Policy: require-corp`.
- **Cross-Origin-Opener-Policy Header Missing or Invalid** : corrigé avec `Cross-Origin-Opener-Policy: same-origin`.
- **Cross-Origin-Resource-Policy Header Missing or Invalid** : corrigé avec `Cross-Origin-Resource-Policy: same-origin`. Cette API JSON n'est pas conçue pour servir des ressources embarquées depuis d'autres origines.
- **Non-Storable Content** : aucune exception ajoutée à ZAP. Le diagnostic est cohérent avec `Cache-Control: no-store`; il est informatif et protège les réponses métier contre la mise en cache.