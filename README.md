# Road Complaint Management System — CMS

The **CMS** (Complaint Management System) is the back office of the Road Complaint Management System.
Citizens submit road complaints in the **CRM** (the citizen portal, a separate application); the CMS
assigns each complaint to the right officer, and officers and admins work on it here. Every status change
made in the CMS is visible to the citizen in the CRM straight away, because both applications use **one
shared MySQL database**.

This repository is the CMS backend (Spring Boot REST API). The CMS frontend is a separate Angular project.

---

## How it works

```
 Citizen ──► CRM (port 9094) ──┐                       ┌── CMS (port 8080) ◄── Admins / Officers
                               ▼                       ▼
                     ┌──────────────────────────────────────┐
                     │   MySQL database: road_complaint_crm  │
                     └──────────────────────────────────────┘
```

1. A citizen submits a complaint in the CRM (status **NEW**, with optional photos).
2. A scheduler in the CMS checks the database every 30 seconds and assigns each new complaint to the
   **Main Officer** of the complaint's district. A district with no Main Officer gets a
   `PENDING_ASSIGNMENT`; those complaints go to the Main Officer as soon as one takes charge of the district.
3. The Main Officer can forward the complaint to the district's **Supporting Officer**, who returns it after
   inspecting.
4. The officer sets the complaint **In Progress**, then **Resolved**, or **Rejected** (with a reason).
   The CMS writes the status straight into the CRM's `complaints` table, so the citizen sees it at once.
5. If the citizen **reopens** a resolved complaint in the CRM, it becomes NEW again and the scheduler assigns
   it to the Main Officer again. The CMS shows the reopen reason.
6. If the citizen deletes a complaint in the CRM, it disappears from the CMS.

Citizen photos are read directly from the CRM's storage folder (`app.crm.storage-location`).

### Complaint status and assignment status

| Complaint status (shared with the CRM) | Meaning |
|---|---|
| `NEW` | Submitted (or reopened) by the citizen |
| `IN_PROGRESS` | An officer is working on it |
| `RESOLVED` | Done; the citizen may reopen it |
| `REJECTED` | Rejected by an officer, with a reason |

| Assignment status (CMS only) | Meaning |
|---|---|
| `PENDING_ASSIGNMENT` | The district has no Main Officer yet |
| `ASSIGNED` | With the Main Officer |
| `FORWARDED` | Sent to the Supporting Officer |
| `RETURNED` | Back with the Main Officer from the Supporting Officer |
| `COMPLETED` | Resolved or rejected |

---

## Users and roles

CMS users live in the CRM's `users` table with `is_system_user = 1`; citizens have `is_system_user = 0`.
The two never mix: a citizen cannot log in to the CMS and an officer cannot log in to the CRM.

| Role | What they can do |
|---|---|
| **Super Admin** | Everything an Admin can, plus invite new Admins by email (invitation link valid for 24 hours) |
| **Admin** | See and search all complaints and the dashboard; manage officers (activate / deactivate); view system roles |
| **Main Officer** | One per district. Receives the district's complaints, changes their status, forwards them to the Supporting Officer |
| **Supporting Officer** | One per district. Works on complaints forwarded by the Main Officer and returns them |

- **Officers register themselves** (`/api/officers/register`) for a district and officer type, then verify
  their email with a one-time code. A district can have at most one Main and one Supporting Officer at a time.
- **Deactivating an officer** frees their district; complaints they held are handed over when another
  officer takes charge of the district.
- **Forgot password**, profile update, password change and email change (with a code) are available to all
  CMS users.
- The first Super Admin is created at the first start from `admin.initial.*` in the configuration.

---

## Tech stack

- Java 21, Spring Boot 4.1.2
- Spring Security with JWT (stateless)
- Spring Data JPA / Hibernate, MySQL 8
- Spring Mail (Gmail SMTP) for one-time codes and invitations
- springdoc-openapi (Swagger UI)
- Lombok
- Tests: JUnit, Spring Boot Test, H2 in-memory database

---

## Project structure

```
src/main/java/com/example/road_complaint_cms/
├── config/          Security, CORS, JSON time zone, schema filter, start-up data (roles, first admin)
├── constants/       Status codes, role names, error messages
├── controller/      REST endpoints
├── dto/             Request and response objects
├── entity/          JPA entities (User, Role, Complaint, ComplaintAssignment, ...)
├── enums/           AssignmentStatus, OfficerType, ...
├── exception/       Error responses and global exception handler
├── iservice/        Service interfaces
├── repository/      Spring Data repositories
├── scheduler/       ComplaintAssignmentScheduler (auto-assignment every 30 s)
├── security/        JWT filter and authentication
├── service/         Business logic
├── specification/   Search filters
├── util/            AppClock (UTC time)
└── validation/      Custom validators
src/main/resources/
├── application.yml          Common settings, active profile, secrets.yml import
├── application-local.yml    Settings per profile (local, dev, stage, prod), without passwords
├── application-*.yml
└── secrets.yml              Passwords and keys — NOT in git (see Configuration)
secrets.example.yml          Template for secrets.yml
```

---

## Database

The CMS uses the CRM's database (`road_complaint_crm`) and touches only these tables:

| Tables | Owner | What the CMS does |
|---|---|---|
| `admin_invitations`, `complaint_assignments`, `complaint_assignment_history`, `complaint_status_histories` | CMS | Creates them and updates their columns |
| `users`, `roles`, `email_verification_otps`, `password_reset_otps` | CRM (shared) | Adds only its own columns (nullable or with defaults); never drops or empties anything |
| `complaints`, `complaint_statuses`, `division`, `district`, `upazila`, `complaint_attachments`, `complaint_reopen_histories`, `problem_types` | CRM | Reads them; writes only a complaint's status, `resolved_at` and `updated_at` |

`ddl-auto: update` is limited to the 8 CMS / shared tables by `CmsSchemaFilterProvider`, so the CMS never
changes the CRM's own tables.

All times are stored in **UTC** (like the CRM). The API returns local time: the JVM's time zone, or
`app.api.time-zone` (`Asia/Dhaka` in the `stage` and `prod` profiles).

---

## Configuration

Settings are split in two, and **no environment variables are needed**:

1. **`application-<profile>.yml`** (in git): database URL and username, mail server, frontend address,
   CRM storage folder, and so on.
2. **`secrets.yml`** (not in git): database password, mail username / app password, JWT secret and the first
   admin's email / phone / password, one section per profile. Copy `secrets.example.yml` to
   `src/main/resources/secrets.yml` and fill it in. On a server, a `secrets.yml` next to the jar overrides
   the one inside it.

Without `secrets.yml` the application does not start.

| Property | Meaning |
|---|---|
| `spring.profiles.active` | `local` by default; use `prod` on the server |
| `spring.datasource.url` | The shared CRM database |
| `app.frontend.base-url` | The CMS frontend's address (the only origin CORS allows; used in email links) |
| `app.crm.storage-location` | Absolute path of the CRM's storage folder with the citizens' photos |
| `app.api.time-zone` | Time zone for times in the API (empty = the server's) |
| `app.assignment.scan-interval-ms` | How often the scheduler assigns new complaints (default 30000) |
| `app.data-initializer.enabled` | Create the CMS roles and the first admin at start-up (default true) |
| `jwt.secret` | Base64 key for signing tokens; generate one with `JwtSecretGenerator` |

---

## Running locally

Requirements: JDK 21 or newer, MySQL 8 with the CRM's database (`road_complaint_crm`), and the CRM if you want
to submit complaints as a citizen.

```bash
# 1. Create src/main/resources/secrets.yml from secrets.example.yml and fill in the local section
# 2. Start the application (profile "local")
./mvnw spring-boot:run          # Windows: mvnw.cmd spring-boot:run
```

- API: <http://localhost:8080>
- Swagger UI: <http://localhost:8080/swagger-ui.html>
- The frontend expects the API at `http://localhost:8080` and runs at `http://localhost:4200`.

Run the tests (they use an in-memory H2 database, so they never touch MySQL):

```bash
./mvnw test
```

Build the jar:

```bash
./mvnw package -DskipTests      # target/road_complaint_cms-0.0.1-SNAPSHOT.jar
```

---

## API overview

All endpoints except those marked *public* need `Authorization: Bearer <token>` from `/api/auth/login`.
Full details in Swagger UI.

| Area | Endpoints |
|---|---|
| Authentication | `POST /api/auth/login` *(public)*, `POST /api/auth/forgot-password` *(public)*, `POST /api/auth/reset-password` *(public)* |
| Officer registration | `POST /api/officers/register`, `/verify-email`, `/resend-otp` *(public)* |
| Admin invitations | `POST /api/v1/admin-invitations` (Super Admin), `POST /api/v1/admin-invitations/accept` *(public)* |
| Complaints | `GET /api/v1/complaints`, `GET /api/v1/complaints/{id}`, `GET /api/v1/complaints/tracking/{trackingNumber}`, `POST /api/v1/complaints/search`, `GET /api/v1/complaints/summary` |
| Photos and reopen history | `GET /api/v1/complaints/{id}/attachments`, `.../attachments/{attachmentId}/file`, `.../reopen-history` |
| Status | `GET /api/complaints/statuses`, `POST /api/complaints/{id}/in-progress`, `/resolve`, `/reject`, `GET /api/complaints/{id}/status-history` |
| Assignments | `GET /api/complaint-assignments/my-complaints`, `/my-returned-complaints`, `/{id}`, `/{id}/history`, `POST /api/complaint-assignments/{id}/forward`, `/{id}/return` |
| Dashboard | `GET /api/v1/dashboard/summary` |
| Users | `GET /api/v1/system-users/officers`, `/officers/{id}`, `PATCH /officers/{id}/status` (Admin), `GET /me`, `PATCH /me/profile`, `/me/change-password`, `POST /me/email-change/request`, `/me/email-change/verify` |
| Roles | `GET /api/v1/system-roles`, `/{id}`, `/name/{roleName}` (Admin) |
| Locations | `GET /api/v1/divisions`, `GET /api/v1/districts` *(public)* |

---

## Deploying to a server

Short version (the full guide with SQL scripts is kept outside this repository, in the project's
`db_backups/DEPLOYMENT_GUIDE.md`):

1. **Configure:** in `application-prod.yml` set the server's database URL, `app.frontend.base-url` and
   `app.crm.storage-location` (the same folder the CRM stores photos in). Put a `secrets.yml` with the real
   `prod` values (new JWT secret, strong passwords, the office mail account) next to the jar.
2. **Back up the database.**
3. **Order of first start** — the CRM's `prod` profile uses `ddl-auto: validate`, so all tables must exist
   before the CRM starts:
   1. Create the CRM's tables (CRM team's script, or start the CRM once with
      `--spring.jpa.hibernate.ddl-auto=update`).
   2. Start the CMS once to create its tables:
      `java -jar road_complaint_cms-0.0.1-SNAPSHOT.jar --spring.profiles.active=prod --app.data-initializer.enabled=false`
   3. Start the CRM normally.
   4. Start the CMS normally: `java -jar road_complaint_cms-0.0.1-SNAPSHOT.jar --spring.profiles.active=prod`
4. **Check:** a complaint submitted in the CRM appears in the CMS within 30 seconds, assigned to the district's
   Main Officer; status changes in the CMS show in the CRM; times on the CMS screens are Bangladesh time.

Recommended in production: serve the API over HTTPS (for example behind Nginx) and turn off Swagger
(`springdoc.api-docs.enabled=false`, `springdoc.swagger-ui.enabled=false`).
