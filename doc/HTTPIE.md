# HTTPIE

## Ping

```sh
http http://localhost:8080/ping
```
## Version
```sh
http GET http://localhost:8080/version \
        X-API-KEY:api_I6OEGnt10XZYWKM7
```
## Stadisctic
```sh
http POST :8080/stadistic \
        X-API-KEY:api_I6OEGnt10XZYWKM7 \
        userId=123 \
        userName="Jorge Luis" \
        application="My Application" \
        details:='[{"statusCode": 200, "userAgent": "Test", "ip": "0.0.0.0", "value": "Not value"}]'
```