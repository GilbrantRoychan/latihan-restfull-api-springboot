# user API spec

## Register User

-Endpoint: `POST /api/users

Request Body:

```json
{
  "username": "string",
  "password": "string",
  "name": "string",
}
```
Response Body (Success):

```json
{
  "data": "Ok",
  
}
```

Response Body (Failed):

```json
{
  "error": "Username must not blank, ???"
}
```



## Login User

-Endpoint: `POST /api/auth/login

Request Body:

```json
{
  "username": "string",
  "password": "string"
}
```
Response Body (Success):

```json
{
  "token": "TOKEN",
  "expiredAt": 1212323 // miliseconds
  
}
```

Response Body (Failed, 401 Unauthorized):

```json
{
  "error": "Username or password invalid, ???"
}
```


## Get User

-Endpoint: `GET /api/user/current

Request Header:
-X-API-Token: TOKEN ( mandatory )

Response Body (Success):

```json
{
 "data": {
   "username": "string",
   "name": "string"
 }
  
}
```

Response Body (Failed, 401 Unauthorized):

```json
{
  "error": "unauthorized "
}
```

## Update User

-Endpoint: `PATCH /api/user/current

Request Header:
-X-API-Token: TOKEN ( mandatory )
 

Request Body:

```json
{

  "name": "string", //put only if you want to update the name
  "password": "string", // put only if you want to update the password
}
```


Response Body (Success):

```json
{
 "data": {
   "username": "string",
   "name": "string"
 }
  
}
```

Response Body (Failed, 401 Unauthorized):

```json
{
  "error": "unauthorized "
}
```


## Logout User

-Endpoint: `DELETE /api/user/logout

Request Header:
-X-API-Token: TOKEN ( mandatory )


Response Body (Success):

```json
{
 "data": "Ok"
}
```

Response Body (Failed, 401 Unauthorized):

```json
{
  "error": "unauthorized "
}
```