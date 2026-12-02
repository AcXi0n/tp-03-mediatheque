GET {{base}}/api/documents?titre=jardin
HTTP 200
[Asserts]
header "Content-Type" contains "application/json"
jsonpath "$" isCollection
jsonpath "$" count <= 20
jsonpath "$[0].code" exists
jsonpath "$[0].titre" exists
jsonpath "$[0].type" exists
jsonpath "$[0].disponible" exists
[Captures]
code_document: jsonpath "$[0].code"

GET {{base}}/api/documents/{{code_document}}
HTTP 200
[Asserts]
header "Content-Type" contains "application/json"
jsonpath "$.code" == {{code_document}}

GET {{base}}/api/documents?titre=ab
HTTP 400
[Asserts]
header "Content-Type" contains "application/json"
jsonpath "$.erreur" exists

GET {{base}}/api/documents/X-99999
HTTP 404
[Asserts]
header "Content-Type" contains "application/json"
jsonpath "$.erreur" exists

GET {{base}}/api/documents?titre=germinal
HTTP 200
[Asserts]
header "Content-Type" contains "application/json"
jsonpath "$" isCollection
jsonpath "$" count == 0
duration < 300
