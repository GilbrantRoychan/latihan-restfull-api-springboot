# Address API spec


## Create Address

Endpoint: POST /api/contacts/{contact_id}/addresses 

Request Header:
     - X-API-KEY: Token(Mandatory)

Request Body:

```json
{
  "id": "Random_string",
  "street": "123 Main St",
  "city": "Anytown",
  "province": "CA",
  "country": "Indonesia",
  "postal_code": "12345" 
}
```

Response Body (Failed):

```json
{
    "errors": "Contact is not found"
}
```


Response Body:

```json
{
  

  "data": {
    "id": "Random_string",
    "street": "123 Main St",
    "city": "Anytown",
    "province": "CA",
    "country": "Indonesia",
    "postal_code": "12345"
  }
}
```

## Update Address

Endpoint: PUT /api/contacts/{contact_id}/addresses/{address_id}

Request Header:
     - X-API-KEY: Token(Mandatory)


Request Body:

```json
{
    "data": {
      "street": "123 Main St",
      "city": "Anytown",
      "province": "CA",
      "country": "Indonesia",
      "postal_code": "12345"
    }
}
```

Response Body (Failed):

```json
{
    "errors": "Address is not found"
}
```


Response Body:

```json
{
    "data": {
      "id": "Random_string",
      "street": "123 Main St",
      "city": "Anytown",
      "province": "CA",
      "country": "Indonesia",
      "postal_code": "12345"
    }
}
```

## Get Address

Endpoint: GET /api/contacts/{contact_id}/addresses/{address_id}

Request Header:
     - X-API-KEY: Token(Mandatory)



Response Body (Failed):

```json
{
    "error": "Address is not found"
}
```


Response Body:

```json
{
    "data": {
        "id": "Random_string",
        "street": "123 Main St",
        "city": "Anytown",
        "province": "CA",
        "country": "Indonesia",
        "postal_code": "12345"
}
```



## Remove Address

Endpoint: DELETE /api/contacts/{contact_id}/addresses/{address_id}

Request Header:
     - X-API-KEY: Token(Mandatory)


Response Body (Failed):

```json
{
    "error": "Address is not found"
}
```


Response Body:

```json
{
    "data": "Ok"
}
```

## List Address

Endpoint: GET /api/contacts/{contact_id}/addresses

Request Header:
     - X-API-KEY: Token(Mandatory)

Response Body (Failed):
```json
{
    "error": "Contact is not found"
}
```


Response Body:

```json
{
    "data": [
        {
            "id": "Random_string",
            "street": "123 Main St",
            "city": "Anytown",
            "province": "CA",
            "country": "Indonesia",
            "postal_code": "12345"
        },
        {
            "id": "Random_string",
            "street": "456 Elm St",
            "city": "Othertown",
            "province": "NY",
            "country": "Indonesia",
            "postal_code": "67890"
        }
    ]
}
```
