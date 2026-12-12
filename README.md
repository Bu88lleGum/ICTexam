# Credit Card in a Banking System — ICT creative exam

Educational prototype for Permin Konstantin Alekseevich, topic 24. Only fictional names and four-digit suffixes; no actual payment processing, authentication, full PAN, PIN or CVV. Do not expose this demo to the internet.

## 1. Start on Windows (PowerShell)

Requirements: Docker Desktop running with Linux containers, IntelliJ IDEA, JDK 17 or 21. First build requires internet to fetch Docker images, npm packages and Maven dependencies. Extract the ZIP, open PowerShell inside `ICT_CreditCard` and run:

```powershell
docker compose up -d --build
docker compose ps
```

Wait until PostgreSQL and MongoDB report healthy in `docker compose ps` and the web service is running, then open http://localhost:13080 in a browser. If the initial build fails, inspect `docker compose logs postgres mongo web`. Do not delete volumes to troubleshoot unless you intend to lose demo data.

## 2. Java (IntelliJ IDEA)

Open `java/pom.xml` as a Maven project; trust the project, select JDK 17/21, let Maven import dependencies. Open `src/main/java/ku/ict/cards/Main.java`, click the green Run icon. Enter `1` for PostgreSQL or `2` for MongoDB. Use the same menu for both. Enter `0` to exit; run again to switch databases. The selection changes the repository instance, never ClientService. The two databases are independent; PostgreSQL is shared by Java and web. Example: create ID 101, Demo Alex, 0042, 120000, ACTIVE in Java PostgreSQL; refresh the web page to see it. Update status to BLOCKED, then delete. Repeat with MongoDB; the web page does not show MongoDB records.

If Maven CLI is installed, from `java` you can also run `mvn compile exec:java -Dexec.mainClass=ku.ict.cards.Main` (quote the `-D...` argument in PowerShell if needed).

## 3. Test

- Open `web/requests.http` in IntelliJ Ultimate and execute each request from top to bottom. Change 9001 if occupied. Expected codes are documented.
- In IntelliJ, run `ModelTest.main` and `RepositoryCheck.main` in `java/src/test/java`. The latter performs a real CRUD cycle against both databases and removes its own test records. Both DB services must be running.
- Automated Node tests (Node 22 on host): `cd web`, `npm test`, `npm run test:api` (server running).
- Without Node installed on host: `docker compose exec web npm test` and `docker compose exec -e BASE_URL=http://localhost:3000 web npm run test:api`.
- Real DB inspection: `docker compose exec postgres psql -U lectureuser -d bankdb -c "SELECT * FROM credit_cards;"`; `docker compose exec mongo mongosh bankdb --eval 'db.credit_cards.find().toArray()'`.
- Persistence: create a demo record, `docker compose restart postgres`, wait until ready, then refresh browser. Record should remain. `docker compose down` keeps named volumes. `docker compose down -v` **deletes this project's demo data**.

## 4. Configuration / alternative native setup

Docker maps host ports 15432 (PostgreSQL), 27018 (MongoDB), 13080 (web). Defaults use course exercise credentials `lectureuser`/`lecturepassword` locally. MongoDB is unauthenticated and loopback-bound for local learning only. No production data. Java reads PG_URL, PG_USER, PG_PASSWORD and MONGO_URI from environment; web reads DATABASE_URL, HOST and PORT. If using native PostgreSQL/MongoDB instead, create bankdb and the role, run `database/postgres.sql` and `database/mongo.js` in the corresponding DB clients, adjust variables/ports, then `cd web; npm install; npm start`. No Docker is required for native setup.

## 5. Project files

- `java/`: Maven Java 17 project, entity, interface, two real DB adapters, console client, tests.
- `database/`: SQL table, MongoDB collection validator, unique index, fictional seed data.
- `web/`: Express REST API, pg database pool, HTML/CSS/JS, HTTP requests, tests.
- `docs/`: editable Graphviz diagram sources and exported PNGs, report, slides, defense guide.

Course basis: https://github.com/cllckn/information-and-communication-technologies (modules 2–7, especially module5/repository, module5/exercises and module6/exercises). Exam protocol dated 01.12.2026. Review and personalize all materials, complete the student ID, run the integration tests, and follow the instructor's academic integrity rules, including disclosing AI assistance as required.

## Verification status

Executed during preparation: Java model 11 checks passed; compiled entity, interface, PostgreSQL adapter and console service with javac --release 17. Node validation 12 tests passed; JavaScript syntax checks passed. Full Maven dependency build, MongoDB driver compilation, Express/DB integration and browser demo have NOT been executed here (no Maven/Docker/dependency network). Run the local checks above before the exam; do not claim they passed until verified.
