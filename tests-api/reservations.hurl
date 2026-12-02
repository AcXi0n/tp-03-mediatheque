POST {{base}}/api/reservations
{
  "adherent": "A-0002",
  "document": "L-00001"
}
HTTP 201
[Asserts]
header "Content-Type" contains "application/json"
jsonpath "$.adherent" == "A-0002"
jsonpath "$.document" == "L-00001"
jsonpath "$.statut" == "EN_ATTENTE"
jsonpath "$.dateReservation" exists
jsonpath "$.dateLimiteRetrait" == null

POST {{base}}/api/reservations
{
  "adherent": "A-0002",
  "document": "L-00001"
}
HTTP 409
[Asserts]
header "Content-Type" contains "application/json"
jsonpath "$.erreur" exists

POST {{base}}/api/reservations
{
  "adherent": "A-0002",
  "document": "L-00002"
}
HTTP 409
[Asserts]
header "Content-Type" contains "application/json"
jsonpath "$.erreur" exists

POST {{base}}/api/reservations
{
  "adherent": "A-9999",
  "document": "L-00001"
}
HTTP 404
[Asserts]
header "Content-Type" contains "application/json"
jsonpath "$.erreur" exists

POST {{base}}/api/reservations
{
  "adherent": "A-0002",
  "document": "X-99999"
}
HTTP 404
[Asserts]
header "Content-Type" contains "application/json"
jsonpath "$.erreur" exists

GET {{base}}/api/adherents/A-0002/reservations
HTTP 200
[Asserts]
header "Content-Type" contains "application/json"
jsonpath "$" isCollection
jsonpath "$[0].adherent" == "A-0002"
jsonpath "$[0].document" == "L-00001"

GET {{base}}/api/adherents/A-9999/reservations
HTTP 404
[Asserts]
header "Content-Type" contains "application/json"
jsonpath "$.erreur" exists
