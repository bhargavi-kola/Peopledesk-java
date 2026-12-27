# Study and interview guide

This project is a starter, not evidence by itself that you can work independently in Java. Use this sequence to turn it into real hands-on experience.

## 1. Demonstrate the app
- Run the tests and start the app.
- Create a fictional employee, find it with search, edit its status, then delete it.
- Open browser developer tools and inspect one successful POST and one 400 response.
- Stop and restart the app; verify changes survive in the local H2 file.
- Explain why the demo should not handle real data.

## 2. Trace a request
Follow a POST from `app.js` to `EmployeeController`, `EmployeeRequest`, `EmployeeService`, `EmployeeRepository`, then the database and response. Write a brief explanation of each step in your own words.

## 3. Learn the core concepts

| Interview question | What to understand, not just memorize |
|---|---|
| What does dependency injection mean? | Spring builds/reuses collaborators, and a constructor declares the dependencies. |
| Why separate controller and service? | The controller handles HTTP. The service coordinates transactions and domain rules. This makes changes and tests easier. |
| What is JPA? | A standard for mapping objects to relational tables; Hibernate implements it here and Spring Data creates repositories. |
| Why both validation and a DB unique constraint? | Validation gives early useful errors. The unique constraint covers concurrent duplicate writes too. |
| Why use a DTO? | Avoid binding incoming JSON directly to persistence internals and centralize input constraints. |
| POST versus PUT? | POST creates a new resource. PUT replaces its editable state at a known URL. |
| How does status filtering work? | A JPA specification builds a query with optional predicates; the database performs filtering. |
| What is a transaction? | A group of database operations committed together or rolled back on failure. |
| H2 vs MySQL? | H2 file mode is convenient for local demos/tests; MySQL is a separate server with its own credentials and behavior. |
| Why not put real HR data here? | It lacks access control, audit logs, migrations, retention controls and other production safeguards. |

## 4. Complete personal modifications
Pick two or more small changes and commit them with meaningful messages under your own account.

1. Add an employee-location field using validation, entity mapping, request form and an integration test.
2. Implement pagination using Spring Data `Pageable`, then add Next/Previous controls to the dashboard.
3. Add server-side department filtering and one integration test.
4. Add a test verifying an invalid `joiningDate` produces the expected error.
5. Run the MySQL profile locally and document differences found compared with H2.

For each: describe what you changed, why, how you tested it and what remains limited. Be ready to explain what code came from AI versus what you changed.

## 5. GitHub readiness
Use your own account; create a repository only if authorized. Start with `git init`, add files, review `git diff --cached` and ensure `.env`, passwords, `data/`, build artifacts and real employee information are not included. Keep this AI-assisted attribution intact. Commit your personal modifications separately so the evidence is honest.

