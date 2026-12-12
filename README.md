# Credit Card in a Banking System

ICT Creative Exam — Permin Konstantin Alekseevich.

Educational CRUD registry for fictional credit cards. It never stores full card numbers, CVV or PIN. Java uses the Repository Pattern with PostgreSQL and MongoDB implementations. Node.js / Express serves a browser CRUD interface using PostgreSQL only.

## Requirements

- Java 17+ and IntelliJ IDEA (Maven dependencies in `java/pom.xml`).
- PostgreSQL and pgAdmin 4 on the local computer.
- MongoDB Atlas account and a cluster with a database user and your IP in its access list.
- Node.js 22+ and npm.

## Database setup

1. In pgAdmin create `bankdb` (owner: your existing local PostgreSQL user).
2. With Java and the web server stopped, open Query Tool for `bankdb` and execute `database/postgres.sql`. It creates the table and demo rows, or upgrades an existing table to automatic integer IDs without deleting rows. The sequence is advanced above existing IDs. Do not run the setup while creating cards.
3. In Atlas, connect via Drivers → Java. Grant a database user read/write access to `bankdb`. Copy the URI, substitute the database user password, and allow your current IP. Java creates `credit_cards`, its unique `id` index, and `counters` automatically. No MongoDB shell required. Optional `database/mongo.js` is an initialization example for mongosh; it also adds schema validation when creating a new collection. The application validates input regardless.

## Java application

Open `java/pom.xml` in IntelliJ. Run the `ku.ict.cards.Main` class with these environment variables (Run → Edit Configurations; do not store credentials in a shared project file):

| Variable | Value |
| --- | --- |
| PG_URL | jdbc:postgresql://127.0.0.1:5432/bankdb |
| PG_USER | postgres (or your local database user) |
| PG_PASSWORD | Your PostgreSQL password |
| MONGO_URI | Atlas-provided connection string with your database password |

Choose 1 for PostgreSQL or 2 for MongoDB. Both use the same CRUD menu and interface. Creating a card requires holder name, last four digits, credit limit in whole KZT, and status (ACTIVE or BLOCKED); an ID is returned automatically. PostgreSQL uses an identity sequence and MongoDB an atomic integer counter. Each database has independent records and IDs; gaps are normal.

## Web application

From `web/`, run `npm install`. Create an untracked `.env` file containing `DATABASE_URL=postgresql://postgres:YOUR_URL_ENCODED_PASSWORD@127.0.0.1:5432/bankdb` (replace username/password if necessary). Then run `npm start` and open http://127.0.0.1:13080. Never commit `.env` or credentials. The UI displays the generated ID in the table; updates and deletes use the existing ID.

| Method | Route | Success |
| --- | --- | --- |
| GET | /items | 200 |
| GET | /items/:id | 200 |
| POST | /items | 201, generated ID |
| PUT | /items/:id | 200 |
| DELETE | /items/:id | 204 |

POST accepts the four attributes only. Invalid data or a supplied ID returns 400; a missing record returns 404. Use `web/requests.http` in IntelliJ's HTTP Client, starting with the create request before requests using its returned ID.

## Testing

- Run `ModelTest` (standalone model checks).
- Run `RepositoryCheck` using the same four environment variables as `Main`; it tests CRUD and automatic IDs on both databases.
- In `web/`, run `npm test`. With the server running, run `npm run test:api`.

## UML

- [Class diagram](docs/class.png)
- [Deployment diagram](docs/deployment.png)

Course material: https://github.com/cllckn/information-and-communication-technologies (Modules 2–6).
