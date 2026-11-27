# API reference

Base path: `/api`. Login and registration create/use a server-side session cookie. Other API routes require authentication. JSON validation errors and workflow errors share an object with `timestamp`, `status`, `error`, and `message` fields.

## Identity

| Method | Path | Access | Behavior |
| --- | --- | --- | --- |
| POST | `/auth/register` | Public | Create an employee account |
| POST | `/auth/login` | Public | Authenticate and establish a session |
| GET | `/auth/me` | Signed in | Return current user and role |
| POST | `/auth/logout` | Signed in | Clear the authenticated session |

## Travel

| Method | Path | Access | Behavior |
| --- | --- | --- | --- |
| GET | `/trips` | Signed in | Employees see their trips; managers see workspace trips |
| POST | `/trips` | Signed in | Submit a route, purpose, date range and budget |
| POST | `/trips/{id}/approve` | Manager | Approve a pending request |
| POST | `/trips/{id}/reject` | Manager | Reject with a required note |
| POST | `/trips/{id}/cancel` | Owner or manager | Cancel pending or approved travel |
| POST | `/trips/{id}/complete` | Owner or manager | Complete approved travel |

## Expenses

| Method | Path | Access | Behavior |
| --- | --- | --- | --- |
| GET | `/expenses` | Signed in | Employees see their claims; managers see workspace claims |
| POST | `/expenses` | Signed in | Submit a claim; optional trip must be owned/visible and approved |
| POST | `/expenses/{id}/approve` | Manager | Approve; flagged claims require an override note |
| POST | `/expenses/{id}/reject` | Manager | Reject with a required note |
| POST | `/expenses/{id}/reimburse` | Manager | Mark an approved claim as reimbursed |

## Workspace and operations

| Method | Path | Access | Behavior |
| --- | --- | --- | --- |
| GET | `/approvals` | Manager | Return pending trip and expense decisions |
| GET | `/dashboard` | Signed in | Return role-scoped metrics, trends, activity and upcoming travel |
| GET | `/reports` | Signed in | Return spend summaries by month, category, department and status |
| GET | `/policies` | Signed in | Return per-category claim limits |
| GET | `/activity` | Signed in | Return recent role-scoped audit events |
| GET | `/actuator/health` | Public health probe | Return API health |

## Decision request body

Approval override and rejection routes accept a JSON body such as:

```json
{"note":"Client event required a higher hotel rate; manager reviewed the receipt."}
```

Trip and expense request records are defined in `travel/api` and `expense/api`. Amounts are `BigDecimal` values and the demo policy currently accepts INR only.
