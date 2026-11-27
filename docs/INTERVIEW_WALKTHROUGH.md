# Technical interview walkthrough

## 5-minute product demo

1. Sign in as Alex (`alex@tripledger.io`) and open the approval inbox.
2. Approve a pending trip and explain the allowed state transition and audit write.
3. Sign in as Aarav (`aarav@tripledger.io`) and submit an expense above the Meals limit.
4. Return to Alex and show that a flagged claim requires a manager override note before approval.
5. Mark the approved expense reimbursed, then inspect the dashboard activity and reports.
6. Sign in as an employee and show role-scoped trip/expense visibility.

All demo users use password `Travel@123`.

## Architecture points to explain

- **Why modular monolith:** one deployable service is easy to run, while identity, travel, expenses, approvals, reporting, and audit have explicit code ownership. Modules can be extracted later if real scale or team boundaries justify it.
- **Where rules live:** controllers are thin; `TravelService` and `ExpenseService` own use cases and valid transitions; `AccessPolicy` owns authorization checks; `ExpensePolicyService` owns category caps.
- **Why audit is transactional:** the state change and audit event are part of the same database transaction, so a decision cannot succeed without its record.
- **Why DTOs:** API records keep persistence entities and lazy relations out of the response contract.
- **Why Flyway:** database changes are reviewed, repeatable migrations, and MySQL startup validates the mapped schema rather than modifying it silently.
- **How local demo differs:** H2 plus seed data provides a no-setup walkthrough; Compose uses MySQL, Flyway and an explicit seed profile.

## Trade-offs and next iterations

The current workspace uses session authentication, INR-only amounts, receipt URLs and in-memory aggregation for showcase-sized data. Discuss CSRF support, object storage for receipts, exchange-rate snapshots, queue pagination, optimistic locking, and an external payment provider as focused next steps rather than claiming those integrations already exist.
