# HTTPIE

## Ping

```sh
http http://localhost:8080/ping
```
## Version
```sh
http GET http://localhost:8080/version \
        X-API-KEY:my-secret-token
```
## Stadisctic
```sh
http POST :8080/stadistic \
        X-API-KEY:my-secret-token \
        userId=123 \
        userName="Jorge Luis" \
        application="My Application" \
        details:='[{"statusCode": 200, "userAgent": "Test", "ip": "0.0.0.0", "value": "Not value"}]'
```