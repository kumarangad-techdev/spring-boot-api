# ADR 0002: Manage the MySQL schema with Flyway

- **Status:** Accepted
- **Context:** A persistent portfolio deployment should have an understandable, repeatable database history. Hibernate's automatic schema update is convenient for a disposable demo but hides schema changes.
- **Decision:** Use versioned Flyway SQL migrations for MySQL and set Hibernate to validate the mapping at startup. Keep H2 create/drop for the local quick-start profile.
- **Consequences:** Schema edits require a new migration and compatibility review. Local MySQL data survives restarts; the seed profile remains opt-in outside the Compose showcase.
