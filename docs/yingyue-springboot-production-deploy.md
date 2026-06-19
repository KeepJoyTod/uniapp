# Spring Boot Production Deploy Notes

Required production environment variables:

- `YY_CLIENT_PHOTO_TOKEN_SECRET`
- `YY_CLIENT_ORDER_TOKEN_SECRET`

`backend/src/main/resources/application.yml` reads these values for
`client-photo.token-secret` and `client-order.token-secret`.
