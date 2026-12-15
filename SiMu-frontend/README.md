# SiMu client

Server-rendered web client for the SiMu backend (Spring Boot + Thymeleaf + Tailwind CSS).

## Running

The backend has to be up (gateway on :8081). Then:

```bash
./mvnw spring-boot:run
# or
./mvnw clean package && java -jar target/client-1.0.0.jar
```

Open http://localhost:8090.

| Variable | Default | Meaning |
| --- | --- | --- |
| `SERVER_PORT` | 8090 | port of this application |
| `BACKEND_URL` | http://localhost:8081 | backend gateway |
| `BACKEND_CONNECT_TIMEOUT_MS` | 5000 | connect timeout for backend calls |
| `BACKEND_READ_TIMEOUT_MS` | 20000 | read timeout for backend calls |

## What it does

The browser talks only to this application. Tokens are kept in the server-side HTTP session and are
never exposed to JavaScript; every backend call goes through `BackendClient`, which attaches the
access token, renews it with the refresh token when it is about to expire (or when the backend
answers 401) and translates backend error codes into readable messages.

Pages:

| Route | Backend endpoints |
| --- | --- |
| `/signup` | `POST /api/v1/auth/signup` |
| `/signin` | `POST /api/v1/auth/signin`, `GET /api/v1/auth/oauth2/google` |
| `/oauth2/callback` | `POST /api/v1/auth/oauth2/exchange`, `GET /api/v1/auth/me` |
| `/forgot-password` | `POST /api/v1/auth/forgot-password` |
| `/reset-password` | `POST /api/v1/auth/reset-password` |
| `/verify-email` | `POST /api/v1/auth/verify-email` |
| `/logout` | `POST /api/v1/auth/logout` |
| `/home` | `GET /api/v1/music`, `GET /api/v1/me/playlists` |
| `/music/{id}` | `GET /api/v1/music/{id}`, `GET /api/v1/music`, `GET /api/v1/me/playlists`, `POST /api/v1/playlists/{playlistId}/tracks/{musicId}` |
| `/upload` | `POST /api/v1/music` (multipart) |
| `/playlists` | `GET/POST /api/v1/me/playlists`, `GET /api/v1/music` |
| `/playlists/{id}` | `GET /api/v1/playlists/{id}`, `GET /api/v1/music`, `POST /api/v1/playlists/{id}/tracks/{musicId}`, `DELETE /api/v1/playlists/{id}` |
| `/profile` | `GET /api/v1/auth/me`, `GET /api/v1/users`, `DELETE /api/v1/users/me` |

`DELETE` requests are sent from HTML forms through the application, which calls the backend with
the proper HTTP method.

The signing-in page redirects the browser to `GET /api/v1/auth/oauth2/google` on the backend;
Google returns to auth-service, and the browser comes back to `/oauth2/callback` with a one-time
ticket.

## Localization

The interface is available in Russian and English. The language is switched with the `?lang=ru` /
`?lang=en` links in the header and is stored in the HTTP session (default is `ru`). Templates use
`message keys`, backend error codes are translated through `Messages`, and flash notifications in
controllers are taken from `messages_ru.properties` / `messages_en.properties` as well.

To add a language, add `messages_<locale>.properties`; no template changes are required.

## Notes

- Google login needs `GOOGLE_CLIENT_ID/SECRET` on auth-service and
  `OAUTH_FRONTEND_REDIRECT_URI=http://localhost:8090/oauth2/callback` so the callback comes back
  to this client.
- For the links inside verification and reset e-mails, set `APP_PUBLIC_URL=http://localhost:8090`
  on auth-service.
