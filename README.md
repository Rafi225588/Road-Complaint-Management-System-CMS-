# Road Complaint Management System — CMS

The CMS is the back office of the Road Complaint Management System. Citizens submit road complaints in the
**CRM** (the citizen portal, a separate application). Officers and admins handle those complaints in the CMS.
Both applications use **one shared MySQL database**, so a status change made in the CMS reaches the citizen
straight away.

This repository is the CMS backend (Spring Boot REST API). The CMS frontend is a separate Angular project.

```
 Citizen ──► CRM (port 9094) ──┐               ┌── CMS (port 8080) ◄── Admins / Officers
                               ▼               ▼
                     MySQL database: road_complaint_crm
```

---

## How a complaint flows

1. A citizen submits a complaint in the CRM. Its status is **NEW**.
2. Every 30 seconds the CMS assigns new complaints to the **Main Officer** of the complaint's district.
   If the district has no Main Officer yet, the complaint waits (`PENDING_ASSIGNMENT`). It is assigned as soon
   as an officer takes the district.
3. The Main Officer can forward the complaint to the district's **Supporting Officer**, who returns it
   after inspecting.
4. The officer marks the complaint **In Progress**, then **Resolved**, or **Rejected** with a reason.
5. If the citizen **reopens** a resolved complaint, it becomes NEW again and is assigned again.

Citizen photos are read from the folder where the CRM stores them (`app.crm.storage-location`).

---

## Users and roles

| Role | What they can do |
|---|---|
| **Super Admin** | Everything an Admin can, plus invite new Admins by email |
| **Admin** | See all complaints and the dashboard, manage officers and roles |
| **Main Officer** | One per district. Receives the district's complaints and changes their status |
| **Supporting Officer** | One per district. Works on complaints forwarded by the Main Officer |

- Officers register themselves and verify their email with a one-time code.
- The first Super Admin is created at the first start from `admin.initial.*` in `secrets.yml`.
- The built-in roles `ADMIN` and `OFFICER` cannot be renamed, edited or deactivated.
- CMS users and citizens share the `users` table but never mix: a citizen cannot log in to the CMS,
  and an officer cannot log in to the CRM.

---

## Tech stack

Java 21, Spring Boot 4.1.2, Spring Security with JWT, Spring Data JPA, MySQL 8, Spring Mail, Swagger UI, Lombok.

---

## Database

- The CMS never creates or changes tables (`ddl-auto: none`). The CRM creates every table, including the
  CMS tables.
- CMS tables: `admin_invitations`, `complaint_assignments`, `complaint_assignment_history`,
  `complaint_status_histories`.
- From the CRM's tables the CMS only updates a complaint's status. Everything else it only reads.
- Times are stored in UTC.

---

## Configuration

No environment variables are needed. Settings live in two places:

1. **`application-<profile>.yml`**: database URL, mail server, frontend address, photo folder.
2. **`secrets.yml`** (not in git): passwords, JWT secret and the first admin's details.
   Copy `secrets.example.yml` to `src/main/resources/secrets.yml` and fill it in.

| Property | Meaning |
|---|---|
| `spring.datasource.url` | The shared CRM database |
| `app.frontend.base-url` | The CMS frontend's address |
| `app.crm.storage-location` | The CRM's photo folder (locally `C:/RCMS-Storage`) |
| `app.assignment.scan-interval-ms` | How often new complaints are assigned (default 30000) |

---

## Running locally

Requirements: JDK 21, MySQL 8 with the `road_complaint_crm` database, and the CRM if you want to submit
complaints as a citizen.

```bash
./mvnw spring-boot:run          # Windows: mvnw.cmd spring-boot:run
```

| What | Address |
|---|---|
| CMS API | <http://localhost:8080> |
| Swagger UI | <http://localhost:8080/swagger-ui.html> |
| CMS frontend | <http://localhost:4300> |
| CRM API / CRM frontend | <http://localhost:9094> / <http://localhost:4200> |

Start the CRM with the same photo folder: `--app.storage.location=C:/RCMS-Storage`.

Run the tests (in-memory database, MySQL is not touched):

```bash
./mvnw test
```

---

## API overview

All endpoints except the *public* ones need `Authorization: Bearer <token>` from `/api/auth/login`.
Full details are in Swagger UI.

| Area | Base path |
|---|---|
| Login, forgot / reset password *(public)* | `/api/auth` |
| Officer registration *(public)* | `/api/officers` |
| Admin invitations | `/api/v1/admin-invitations` |
| Complaints, photos, reopen history | `/api/v1/complaints` |
| Complaint status and status history | `/api/complaints` |
| Assignments (forward / return) | `/api/complaint-assignments` |
| Dashboard | `/api/v1/dashboard` |
| Officers and own profile | `/api/v1/system-users` |
| Roles | `/api/v1/system-roles` |
| Divisions and districts *(public)* | `/api/v1/divisions`, `/api/v1/districts` |
