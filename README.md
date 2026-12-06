# CivicSignal

A full-stack community issue reporting app built with Java 17, Spring Boot, Spring Security, Spring Data JPA, MySQL, HTML, Tailwind CSS, and JavaScript.

## Screens
- Public issue feed and report form: `/`
- Sign up: `/signup.html`
- Login: `/login.html`
- User profile and own reports: `/profile.html`
- Issue details: `/issue.html?id=1`
- Admin dashboard: `/admin.html`

## Run
Requirements: Java 17+, Maven 3.8+, and Docker Desktop.

1. In the project directory, start MySQL: `docker compose up -d` (the container uses host port 3307 to avoid conflicts with a local MySQL Server)
2. Start Spring Boot: `mvn spring-boot:run`
3. Open http://localhost:8080

Set `ADMIN_USERNAME` and `ADMIN_PASSWORD` in your environment to seed an administrator account. No administrator is created when these variables are blank. Database settings use `DB_URL`, `DB_USER`, and `DB_PASSWORD` environment variables.

User accounts persist in MySQL and passwords use BCrypt. Admin-only edit/delete is enforced by Spring Security. The public feed and issue submission remain available to everyone. Logged-in reports are connected to the submitter's profile. Tailwind CSS loads from its CDN.

Photo upload accepts JPG, PNG, WEBP, and GIF images up to 5 MB. Uploaded images are stored in the local `uploads/` folder. The six seeded Pune issues use illustrative Unsplash stock images; they are sample records, not verified live complaints.

Users can add a profile photo from the profile page. It is displayed as an account avatar and is not an official identity document or verification badge.
## Email verification with Brevo
- Sign-up asks for a mobile number as contact information and verifies the email address with a six-digit OTP. Phone/SMS OTP is not enabled.
- After a signed-in, email-verified user submits an issue, CivicSignal emails a submission confirmation to the verified account address. Guest reports do not have an account email to notify.
- In Brevo, verify an email sender you control, then create an SMTP key. The SMTP login is shown in Brevo SMTP settings; the SMTP key is only revealed when generated.
- In Eclipse: right-click the CivicSignal project → **Run As → Run Configurations…** → select the Spring Boot launch → **Environment** → add these variables, then Apply and Run:
  - `BREVO_SMTP_LOGIN` = your Brevo SMTP login
  - `BREVO_SMTP_KEY` = your generated SMTP key
  - `BREVO_FROM_EMAIL` = the exact verified sender email address
  - Optional: `BREVO_SMTP_HOST` = `smtp-relay.brevo.com`; `BREVO_SMTP_PORT` = `587`
- Never paste the SMTP key into Java, `application.properties`, README, or source control. If the key was accidentally exposed, revoke it in Brevo and generate another.
- If these variables are missing, the app runs, but signup email sending reports that the SMTP sender is not configured.

## Live location map
- `/map.html` plots reports that have latitude/longitude coordinates on an OpenStreetMap-backed Leaflet map.
- Reporters can attach their current device location to a post after allowing browser location access. The location is shared with that public report; using the map’s “Use my location” button only centers the browser map and does not save it.
- The report form includes a mini map: click anywhere to place or move a pin, or use GPS to center and pin your current position. Coordinates save with the report.
- Existing demo posts receive approximate Pune coordinates for demonstration. New posts without GPS coordinates do not get guessed locations.
- The map uses OpenStreetMap tiles with attribution. Its community tile service is best-effort and subject to the [tile usage policy](https://operations.osmfoundation.org/policies/tiles/); use a hosted tile provider for production scale.

## API
- `POST /api/auth/register`, `POST /api/auth/login`, `POST /api/auth/logout`
- `GET /api/auth/me`, `PUT /api/users/me`
- `GET /api/issues`, `GET /api/issues/{id}`, `GET /api/issues/mine`
- `POST /api/issues` (public)
- `PUT /api/issues/{id}`, `DELETE /api/issues/{id}` (admin only)

## Sending a report to PMC CARE
- Users can choose **Post to CivicSignal** to keep a report on CivicSignal, or **Post & email PMC CARE** to send the report directly to `feedback@punecorporation.org` using the configured Brevo sender. This address is listed in PMC CARE's published grievance information.
- A signed-in reporter can also email their existing CivicSignal report to PMC CARE from its issue details page. Sending is recorded as `pmcSubmittedAt` only after the email succeeds; this is an email delivery timestamp, not a PMC complaint ticket or acknowledgment.
- `PMC_REPORTS_EMAIL` can override the default PMC recipient. The report details, reporter name, signed-in account email (if any), location, coordinates, and photo URL may be included in the email.
