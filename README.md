# CivicSignal

**A community reporting platform for Pune.** Residents can publish a street-level problem with a photo and map pin, then follow its status from their profile. Administrators review reports and update their status.

[Open CivicSignal](https://civicsignal-pune.onrender.com/) · [Explore the map](https://civicsignal-pune.onrender.com/map.html) · [Swagger UI](https://civicsignal-pune.onrender.com/swagger-ui/index.html) · [OpenAPI JSON](https://civicsignal-pune.onrender.com/v3/api-docs)

![CivicSignal community feed with report photos and status filters](docs/screenshots/feed.jpg)

## How a report moves through CivicSignal

1. **Browse** the public feed by keyword or status. The map displays reports that include coordinates.
2. **Verify** your email with a six-digit Neon Auth code, then create a password and sign in.
3. **Report** an issue with a category, description and location. A photo and GPS pin are optional. Published coordinates and photos are public.
4. **Track** your submissions under My reports. Administrators can mark reports as under review, in progress, resolved or rejected.
5. **Contact PMC** if needed. The website prepares a draft for you to review and send in your email app. CivicSignal is independent of Pune Municipal Corporation. A report or email does not create a municipal ticket.

## Architecture

```mermaid
flowchart TD
    UI["Browser · HTML, Tailwind CSS and JavaScript"] -->|HTTPS| Security
    UI -->|Map tiles via Leaflet| OSM["OpenStreetMap"]
    subgraph Render["Render · Java 17 and Spring Boot"]
        Security["Spring Security · session, roles and CSRF"] --> API["REST controllers"]
        API --> Accounts["Account and verification services"]
        API --> Reports["Issue service"]
        API --> Uploads["Photo uploads"]
        API -.-> Docs["springdoc · OpenAPI and Swagger UI"]
    end
    Accounts -->|Email OTP| Auth["Neon Auth"]
    Accounts -->|JPA| DB[("Neon PostgreSQL")]
    Reports -->|JPA| DB
    Uploads -->|JDBC · bytea| DB
```

Spring Security authenticates passwords with BCrypt. Neon Auth verifies email ownership during signup. The verification is tied to the email and browser session and must be used within ten minutes.

| Data | Storage and access |
| --- | --- |
| Accounts | `app_users` stores password hashes and roles. The verified owner address receives the admin role at registration. |
| Reports | `issues` stores the current status, optional coordinates and a photo URL. Public responses omit the reporter email. |
| Photos | `civic_images` stores image bytes. Owners can view their uploads. Photos attached to published reports become public. |

## Screenshots

| Issue map | Email verification |
| --- | --- |
| [![Pune report marker on OpenStreetMap](docs/screenshots/map.jpg)](docs/screenshots/map.jpg) | [![Account creation with email verification](docs/screenshots/signup.jpg)](docs/screenshots/signup.jpg) |

Map data © [OpenStreetMap contributors](https://www.openstreetmap.org/copyright).

## API guide

[Swagger UI](https://civicsignal-pune.onrender.com/swagger-ui/index.html) documents all 18 operations. Interactive requests are limited to GET on the public site. Use a local database for write tests.

![CivicSignal API documentation grouped by feature](docs/screenshots/api.jpg)

| Task | Endpoint | Access |
| --- | --- | --- |
| Browse by status | `GET /api/issues?status=REPORTED` | Public |
| Get report details | `GET /api/issues/{id}` | Public |
| Check current account | `GET /api/auth/me` | Signed in |
| View personal reports | `GET /api/issues/mine` | Signed in |
| Upload a photo | `POST /api/uploads` | Signed in |
| Publish an issue | `POST /api/issues` | Signed in |
| Edit or remove a report | `PUT` or `DELETE /api/issues/{id}` | Admin |

### Try a public request

```bash
curl --fail --silent --show-error 'https://civicsignal-pune.onrender.com/api/issues?status=REPORTED'
```

### Test a write locally

Use a client that retains cookies, such as Postman. Request `GET /api/auth/csrf` and copy the response's `token` into the `X-CSRF-TOKEN` header for writes. Keep the same session cookie. Log in with `POST /api/auth/login` using your email and password, then refresh the token. To upload an image, use multipart field `file` and copy the returned `url` into `imageUrl`.

Example JSON for `POST /api/issues` against a local test database

```json
{
  "title": "Loose paving slab by a crossing",
  "description": "One slab lifts when stepped on. Please inspect the pedestrian crossing.",
  "category": "Public spaces",
  "location": "Test crossing, Pune",
  "reporterName": "Local tester",
  "sendToPmc": false
}
```

## Run locally

Use Java 17, Maven 3.8+ and a separate PostgreSQL database. Configure Neon Auth for your development origin. The older MySQL Compose configuration does not support the PostgreSQL photo table.

```bash
git clone --branch production-neon https://github.com/pratik9096/CivicSignal.git
cd CivicSignal
```

Set these variables in your shell or IDE. Keep real credentials out of source control.

| Variable | Value |
| --- | --- |
| `DB_URL` | PostgreSQL JDBC URL, such as `jdbc:postgresql://localhost:5432/civicsignal`. Use TLS with Neon. |
| `DB_USER`, `DB_PASSWORD` | Database credentials with permission to initialize tables |
| `NEON_AUTH_URL` | Branch-specific Neon Auth base URL ending in `/auth` |
| `PUBLIC_URL` | Trusted application origin, e.g. `http://localhost:8080` |
| `CIVIC_OWNER_EMAIL` | Optional administrator email. Configure before registration. |

```bash
mvn spring-boot:run
```

Open [the local app](http://localhost:8080/) or [local Swagger UI](http://localhost:8080/swagger-ui/index.html). Server-side email delivery requires separate SMTP configuration. Leave it disabled when testing.

## Verification checklist

- Check that a signed-out visit to `/api/issues/mine` returns HTTP 401 and that **Report an issue** leads to login.
- On a development database, verify a signup code in the same browser that requested it. Sign in and create a report with a photo.
- Confirm that the report appears on the feed and in the author's profile. Check that a second resident cannot edit it.
- Change the status as an administrator and verify that the update appears in the resident's profile.

## Operating notes

- Images support JPEG, PNG, GIF and WebP. The limits are 5 MB per upload and 25 MB per account. Unattached uploads count toward the quota.
- The live Render build currently pins an earlier commit and applies source overrides. Switch the build to the checked-out branch and remove the pin and overrides before merging into `main`.
