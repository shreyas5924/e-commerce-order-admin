# Test Results

Recorded on **2026-12-06** against the running Spring Boot backend (`http://localhost:8080`), MySQL `8.4.13` (`order_admin_db`), and Angular 22 UI (`http://localhost:4200`).

## Build & Automated Test Summary

| Check | Command | Result |
|---|---|---|
| Backend Maven build & context test | `./mvnw clean verify -o` | **PASS** (`Tests run: 1, Failures: 0, Errors: 0`, `OrderAdminApplicationTests.contextLoads`) |
| Frontend production build | `cd frontend && npm run build` | **PASS** (exit code `0`; Bootstrap CSS triggers expected 500 kB initial bundle budget warning) |
| Postman collection JSON validation | `python3 -m json.tool postman/order-admin.postman_collection.json` | **PASS** (valid JSON) |

## Acceptance Test Scenarios (TS-1 to TS-12)

| ID | Scenario | Expected Result | Actual Result | Status |
|---|---|---|---|---|
| TS-1 | Create category (`TS1-Cat`), product (`TS1-PRD`), customer (`TS1-CUST`) | `201 Created`, rows visible in MySQL | API returned `201`, `201`, `201`; `SELECT` in `order_admin_db` confirmed `category_id=9`, `product_id=9`, `customer_id=6` (and UI create flows also verified in Tasks 11–13) | **PASS** |
| TS-2 | Create order with `ELEC-001` (500.00 × 2) and `ELEC-002` (250.00 × 1) | `201`, `subtotal=1250.00`, `taxAmount=225.00`, `grandTotal=1475.00` | API returned `201` with `1250.0 / 225.0 / 1475.0`; UI `/orders/new` → `/orders/{id}` displayed `1,250.00 / 225.00 / 1,475.00` | **PASS** |
| TS-3 | Change first item quantity from `2` to `3` | `200`, totals recalculate to `1750.00 / 315.00 / 2065.00` | `PUT /api/order-items/{id}` returned `200`; order totals recalculated to `1750.0 / 315.0 / 2065.0` (verified via API and `/orders/{id}` UI) | **PASS** |
| TS-4 | Confirm the order | `200`, `CONFIRMED`, stock reduces | `PUT /api/orders/{id}/status` returned `200`; `ELEC-001` stock dropped `50 → 47` (verified via API and `/products` UI) | **PASS** |
| TS-5 | Cancel that confirmed order | `200`, `CANCELLED`, stock restores | `PUT /api/orders/{id}/status` returned `200`; `ELEC-001` stock restored `47 → 50` (verified via API and `/products` UI) | **PASS** |
| TS-6 | Order or item with quantity `0` or `-1` | `400 Bad Request` with `fieldErrors` | `POST /api/orders` with `0` and `-1` both returned `400` with `fieldErrors["items[0].quantity"] = "Quantity must be at least 1"`; UI showed `"Quantity must be a whole number of at least 1."` | **PASS** |
| TS-7 | Confirm an order needing quantity `100000` (> stock) | `409 Conflict`, stock and status unchanged | `PUT /api/orders/{id}/status` returned `409`; status stayed `DRAFT`, stock stayed `50` (verified via API and `/orders/{id}` UI) | **PASS** |
| TS-8 | Create a duplicate SKU (`ELEC-001`) | `409 Conflict` | `POST /api/products` returned `409`; `/products/new` UI showed `"Product SKU 'ELEC-001' already exists"` | **PASS** |
| TS-9 | Delete a product used in an order (`productId=3`) | `409 Conflict` | `DELETE /api/products/3` returned `409`; `/products` UI showed `"Product cannot be deleted because it is used in an order. Deactivate it instead"` | **PASS** |
| TS-10 | Edit items of a `CONFIRMED` order | `409 Conflict` | `PUT /api/order-items/{id}` on confirmed order returned `409`; `/orders/{id}` UI hid edit/remove/add controls once `CONFIRMED` | **PASS** |
| TS-11 | Restart backend and reload UI | Data persists in MySQL across backend restart | Stopped Spring Boot (`Ctrl + C`), restarted it, and reloaded `http://localhost:4200`; all saved categories, products, customers, and orders remained intact | **PASS** |
| TS-12 | Filter orders with `fromDate` (`2026-12-05`) after `toDate` (`2026-12-01`) | UI message + API `400 Bad Request` | `GET /api/orders?fromDate=2026-12-05&toDate=2026-12-01` returned `400`; `/orders` UI showed `"From date cannot be after To date."` | **PASS** |
