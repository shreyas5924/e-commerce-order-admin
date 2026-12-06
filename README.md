# E-Commerce Product Catalogue and Order Administration System

Staff-only administration web application for managing categories, products, customers, and multi-item sales orders with backend calculation of line totals, tax, grand total, and atomic stock updates.

## Software Versions

| Component | Version |
|---|---|
| Java JDK | 21 LTS (`OpenJDK 21.0.11`) |
| Spring Boot | 4.1.3 (Maven Wrapper) |
| MySQL Community Server | 8.4 LTS (`8.4.13`) |
| Node.js / npm | `v26.10.0` / `11.19.1` |
| Angular | `22.3.x` (CLI `22.3.0`, zoneless, OnPush, standalone) |
| TypeScript / RxJS | `6.0.x` / `7.8.x` |
| Bootstrap (CSS only) | `5.3.9` |

## Project Structure

- `database/` — `schema.sql` (creates `order_admin_db` + 5 InnoDB tables) and `sample-data.sql` (dummy starter data)
- `backend/` — Spring Boot REST API running on `http://localhost:8080`
- `frontend/` — Angular 22 web app running on `http://localhost:4200`
- `postman/` — `order-admin.postman_collection.json` (all endpoints + rejected cases)
- `docs/` — `API_SUMMARY.md`, `ER_DIAGRAM.md`, `TEST_RESULTS.md`, `Project_Report.docx`, `screenshots/`

## Setup and Run Instructions

### 1. Database Setup (MySQL 8.4)
Make sure MySQL is running, then create the database and load starter data from the project root:

```bash
mysql -u root -p < database/schema.sql
mysql -u root -p < database/sample-data.sql
```

### 2. Backend Setup (`http://localhost:8080`)
Set the `DB_PASSWORD` environment variable in your terminal (never hardcode passwords in code or `.properties` files):

```bash
# macOS / Linux
export DB_PASSWORD='your_mysql_password'
cd backend
./mvnw spring-boot:run
```

*(If you created a local `.env` file with `export DB_PASSWORD=...`, run `set -a && source .env && set +a` before starting the backend.)*

### 3. Frontend Setup (`http://localhost:4200`)
In a second terminal:

```bash
cd frontend
npm install
npm start
```

Open `http://localhost:4200` in your browser.

## Testing and Verification

```bash
# Backend build and Spring context verification (MySQL running, DB_PASSWORD set)
cd backend && ./mvnw clean verify

# Frontend production build
cd frontend && npm run build

# Frontend unit tests
cd frontend && npx ng test --watch=false
```

For manual API testing, import `postman/order-admin.postman_collection.json` into Postman. See `docs/API_SUMMARY.md`, `docs/ER_DIAGRAM.md`, and `docs/TEST_RESULTS.md` for full API, schema, and test documentation.
