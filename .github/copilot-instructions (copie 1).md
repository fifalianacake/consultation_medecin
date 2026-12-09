# Project instructions

- Java 21, Maven, WAR deployed on Tomcat 9 (`javax.servlet`).
- Web layer uses the personal framework in `lib/` (`@Controller`, `@Url`, `@WebAPI`), not Spring Boot.
- Routes are exact URLs with GET/POST only; ids are passed as the `id` parameter.
- Compile with `-parameters` (set in pom.xml): the framework binds arguments by parameter name.
- PostgreSQL table: `patients`, accessed with plain JDBC (`PatientRepository`).
- QR generation (`generate-qr.sh`, `PatientQrGenerator`) is a separate program; it uses dynamic configuration and never hardcodes patient data.
- Compile with `mvn clean package` before committing.
