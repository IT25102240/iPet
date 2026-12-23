# iPet API

Spring Boot 3 API for running the `cnn-v2` ONNX model, recording prediction metadata, and serving aggregate results. The server never writes uploaded images to storage.

## Local configuration

Copy `.env.example` to `.env` and set the Azure SQL connection details, an allowlist of exact browser origins, and a random `IP_HASH_SALT` of at least 32 characters. The application reads environment variables; it does not load `.env` files itself.

Run the API from this directory:

```powershell
.\mvnw.cmd verify
.\mvnw.cmd spring-boot:run
```

Flyway owns all schema changes. `V1` creates the model and prediction tables; `V2` seeds `cnn-v2` using the metrics in `src/main/resources/model/model_metadata.json`. Hibernate validates the schema and does not create or update it.

## Endpoints

| Method | Path | Purpose |
| --- | --- | --- |
| POST | `/api/v1/predictions` | Multipart field `image`; classify and record metadata |
| POST | `/api/v1/predictions/{id}/feedback` | Record one `{ "correct": true }` response |
| GET | `/api/v1/predictions?page=0&size=20&verdict=Cat` | Recent paged results; no photos |
| GET | `/api/v1/stats/summary` | Totals, average latency, and feedback agreement |
| GET | `/api/v1/stats/daily?days=30` | Upload counts per UTC day |
| GET | `/api/v1/stats/confidence` | Prediction counts in ten confidence bins |
| GET | `/api/v1/model` | Active model metrics |
| GET | `/actuator/health/liveness` | Database-independent process liveness |

OpenAPI JSON is at `/api-docs`; Swagger UI is at `/swagger-ui.html`.

The binary model returns `pDog`. Dog is selected at `threshold + 0.15`, Cat at `threshold - 0.15`, and the intervening range is NotSure. Confidence is `max(pDog, 1 - pDog)`. The model is not a non-pet detector. Its `cnn-v2` cat recall is 0.36, so results should be treated as an educational estimate, not a reliable pet identifier.

The HTTP multipart part is named `image`. The bundled ONNX graph declares its tensor input as `input` (rather than the name in the brief), so the classifier discovers and uses the graph's single declared input name. The checked-in parity script also normalizes the pixel values to `[0,1]`; the classifier follows that verified model contract, despite the brief describing normalization inside the model.

Uploads are limited to JPEG/PNG, 2 MB, and 2,000 pixels per side. Requests are limited to 20 POSTs per minute per HMAC-SHA-256 client-address hash. Only the image SHA-256, byte size, prediction values, response time, salted client hash, and optional feedback are stored.
