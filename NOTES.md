# Notes MED-302

- Écart trouvé : `POST /api/reservations` retournait `200` lorsqu'une réservation était refusée, alors que le contrat exige `409 Conflict` pour une règle métier refusée.
- Correction : `ServeurApi.reserver()` retourne désormais `409` avec un corps `{"erreur": ...}`.
