# CivicSignal | Pune

[Community feed](https://civicsignal-pune.onrender.com/) · [Sign up](https://civicsignal-pune.onrender.com/signup.html) · [Issue map](https://civicsignal-pune.onrender.com/map.html)

Residents can publish a report with a photo and optional coordinates, track their own reports and prepare an email to PMC CARE. CivicSignal is independent of PMC. A published report or an email draft is not a municipal ticket.

## Accounts and roles

Neon Auth checks the signup code. The server binds the verification to the browser session and email for ten minutes. Spring Security handles password login with BCrypt, session cookies and CSRF tokens. The verified address configured in CIVIC_OWNER_EMAIL gets the administrator role at registration. Other accounts are residents. Administrators can edit reports, update statuses and remove reports.

## Running the branch

Use Java 17, Maven and PostgreSQL. Set DB_URL to the PostgreSQL JDBC URL with TLS, DB_USER and DB_PASSWORD to the database credentials, NEON_AUTH_URL to the Neon Auth base URL and PUBLIC_URL to the application origin registered in Neon Auth. Set CIVIC_OWNER_EMAIL before registering the administrator. Run `mvn spring-boot:run`. The original MySQL compose file is for the older version.

Photos are stored in PostgreSQL as bytea in civic_images, capped at 5 MB each and 25 MB per account. Uploads count toward the cap even if a report is abandoned. Profile photos are private. Published issue images and map pins are public. The six previous sample rows remain in the database and are excluded from the feed.

## Release checks

Check that signed-out visitors can browse but cannot submit, upload or open personal reports. Verify a new email in one browser, register, sign in, post a genuine issue and check My reports. Confirm a second account cannot edit it. Review status changes from the owner account. Test drafts without sending a test complaint to PMC.

The existing Render service pins an earlier main commit and applies the changed source files at build time. Before merging into main, replace that build step with a normal Maven build from the checked-out source and retire CIVIC_DEMO_FILES.
