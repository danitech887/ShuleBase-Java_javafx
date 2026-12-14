# ShuleBase JavaFX

The JavaFX client is the school-administration portal for ShuleBase. Sign-in is restricted to non-superuser school administrator accounts assigned to a school; the active school context is used by school-scoped data access.

The interface exposes tabbed student, teacher, timetable, and school-settings views. Student and teacher directory operations use school-scoped DAOs. Transport is not yet available as a functional view. The client does not expose a system-owner table browser or AI-assistant features.

## Run

Requirements: JDK 25 and Maven.

```powershell
mvn javafx:run
```

Configure PostgreSQL in `config/db.properties` or provide `DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USER`, and `DB_PASSWORD`. Apply the Django migrations before signing in.
