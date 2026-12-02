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