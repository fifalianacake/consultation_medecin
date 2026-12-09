# Consultation Médecin

REST backend for patient management, built on the personal framework
(`lib/Framework-1.0-SNAPSHOT-jar-with-dependencies.jar`, sources in `~/Bureau/fifibici/framework`).
It is packaged as a WAR for **Tomcat 9** (the framework uses `javax.servlet`).

## Run

1. Create the PostgreSQL database `consultation_medecin` and the `patients` table.
2. Set `DB_PASSWORD` if the PostgreSQL password is not `postgres` (or edit `db.*` in `application.properties`).
3. `./deploy.sh` (set `TOMCAT_HOME` if Tomcat 9 is somewhere else), then start Tomcat.

## Configuration

- `src/main/resources/config.properties`: packages scanned for `@Controller` (`basePackages`).
- `src/main/resources/application.properties`: framework auth keys, database, QR scheduler settings.
- `src/main/webapp/WEB-INF/web.xml`: framework listener, `FrontController`, QR scheduler listener.

## Patient API

The framework matches exact URLs and only supports GET and POST, so the id is a query parameter.

| Action | Request |
| --- | --- |
| List | `GET /medecin/api/patients` |
| Detail | `GET /medecin/api/patients/detail?id={id}` |
| Create | `POST /medecin/api/patients/create` (JSON body or form fields) |
| Update | `POST /medecin/api/patients/update?id={id}` (JSON body or form fields) |
| Delete | `POST /medecin/api/patients/delete?id={id}` |

Errors are returned as `{"error": "..."}` with status 400 (invalid input) or 404 (unknown patient).

## QR codes

`PatientQrScheduler` (a `ServletContextListener`) calls `app.patient.api-url` every
`app.qr-scheduler.fixed-delay-ms` and writes each JPEG to:

`{app.cdn.patient-root}/{id}/qrcode/{id}-qrcode.jpg`

The `APP_CDN_PATIENT_ROOT` environment variable overrides `app.cdn.patient-root`. A relative root
is resolved from Tomcat's working directory, so prefer an absolute path.
