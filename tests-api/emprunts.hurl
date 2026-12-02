POST {{base}}/api/emprunts
{
  "adherent": "A-0002",
  "document": "L-00002"
}
HTTP 201
[Asserts]
header "Content-Type" contains "application/json"
jsonpath "$.adherent" == "A-0002"
jsonpath "$.document" == "L-00002"
jsonpath "$.dateEmprunt" exists
jsonpath "$.dateRetourPrevue" exists

POST {{base}}/api/emprunts
{
  "adherent": "A-0002",
  "document": "L-00002"
}
HTTP 409
[Asserts]
header "Content-Type" contains "application/json"
jsonpath "$.erreur" exists

POST {{base}}/api/emprunts
{
  "adherent": "A-9999",
  "document": "L-00002"
}
HTTP 404
[Asserts]
header "Content-Type" contains "application/json"
jsonpath "$.erreur" exists

POST {{base}}/api/emprunts
{
  "adherent": "A-0002",
  "document": "X-99999"
}
HTTP 404
[Asserts]
header "Content-Type" contains "application/json"
jsonpath "$.erreur" exists

POST {{base}}/api/emprunts
{
  "adherent": "A-0002"
}
HTTP 400
[Asserts]
header "Content-Type" contains "application/json"
jsonpath "$.erreur" exists
