# ADR 0001: Start with a modular monolith

- **Status:** Accepted
- **Context:** The portfolio needs clear ownership of travel, expense, identity, approval and reporting behavior while staying easy to run locally and demonstrate from one repository.
- **Decision:** Keep one Spring Boot deployment, but organize code by business capability with API, application, domain and infrastructure packages. Keep React page modules grouped by the same capabilities.
- **Consequences:** Local setup and transactions stay straightforward; dependencies between capabilities remain visible. A future service split can follow real scaling or team boundaries, but requires deliberate event, data ownership and consistency design.
