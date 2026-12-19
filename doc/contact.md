# Contact API spec

## Create Contact
Endpoint: POST /api/contacts

Request Header:
-X-API-TOKEN: Token (mandatory)

Request Body:
```json
{
  "firstName": "John",
  "lastName": "Doe",
  "email": "john.doe@example.com",
  "phone": "1234567890"
}
```

Response Body (Success):
```json
{
  "data": {
    "id": "rando-string",
    firstName": "John",
    "lastName": "Doe",
    "email": "john.doe@example.com",
    "phone": "1234567890"
  }
}

```

Response Body (Failed):
```json
{
  "errors": "Invalid request data"
}
```


## Update Contact
Endpoint: PUT /api/contacts/{id}

Request Header:
-X-API-TOKEN: Token (mandatory)

Request Body:
```json
{
  "firstName": "John",
  "lastName": "Doe",
  "email": "john.doe@example.com",
  "phone": "1234567890"
}
```

Response Body (Success):
```json
{
  "data": {
    "id": "rando-string",
    firstName": "John",
    "lastName": "Doe",
    "email": "john.doe@example.com",
    "phone": "1234567890"
  }
}

```

Response Body (Failed):
```json
{
  "errors": "Invalid request data"
}
```


## Get Contact
Endpoint: GET /api/contacts/{id}

Request Header:
-X-API-TOKEN: Token (mandatory)



Response Body (Success):
```json

{
  "data": {
    "id": "rando-string",
    firstName": "John",
    "lastName": "Doe",
    "email": "john.doe@example.com",
    "phone": "1234567890"
  }
}
```

Response Body (Failed):
```json
{
  "errors": "Contact not found"
}
```


## Search Contact
Endpoint: GET /api/contacts

Reqeust Parameters:
- name : "string, contact name firstname or lastname, using like Query (optional)"
- phone: "string, contact phone number, using like Query (optional)"
- email: "string, contact email, using like Query (optional)"
- page: "integer, page number, default 0 (optional)"
- size: "integer, page size, default 10 (optional)"

Request Header:
-X-API-TOKEN: Token (mandatory)

Response Body (Success):
```json
{
  "data": [
    {
      "id": "rando-string",
      firstName": "John",
      "lastName": "Doe",
      "email": "john.doe@example.com",
      "phone": "1234567890"
    }
  ],
    "page": {
      "currentPage": 0,
        "size": 10,
        "totalElements": 1,
        "totalPages": 1,
      
    }
}
```

Response Body (Failed):


## Remove Contact
Endpoint: DELETE /api/contacts/{id}


Request Header:
-X-API-TOKEN: Token (mandatory)
 

Response Body (Success):
```json
{
  "data": "OK"
}
```

Response Body (Failed):
```json
{
"errors": "Contact not found"
}

```



