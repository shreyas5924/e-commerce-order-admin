# REST API Summary

Base URL: `http://localhost:8080`

All endpoints accept and return JSON (`Content-Type: application/json`), except `DELETE` responses (`204 No Content`). Errors return a standard `ApiError` JSON body (`timestamp`, `status`, `error`, `message`, `fieldErrors`).

## Categories (`/api/categories`)

| Method | Path | Purpose | Success | Common Rejections |
|---|---|---|---|---|
| `GET` | `/api/categories?search=` | List or search categories by name | `200 OK` | `500` |
| `GET` | `/api/categories/{id}` | Get one category by ID | `200 OK` | `400`, `404` |
| `POST` | `/api/categories` | Create a category (`active` defaults to `true`) | `201 Created` | `400`, `409` (duplicate name) |
| `PUT` | `/api/categories/{id}` | Update or deactivate a category (`active` keeps old value if omitted) | `200 OK` | `400`, `404`, `409` (duplicate name) |
| `DELETE` | `/api/categories/{id}` | Delete an empty category | `204 No Content` | `404`, `409` (has products) |

## Products (`/api/products`)

| Method | Path | Purpose | Success | Common Rejections |
|---|---|---|---|---|
| `GET` | `/api/products?search=&categoryId=` | List, search by name/SKU, and filter by category | `200 OK` | `400` |
| `GET` | `/api/products/{id}` | Get one product by ID | `200 OK` | `400`, `404` |
| `POST` | `/api/products` | Create a product inside an active category | `201 Created` | `400`, `404` (category), `409` (duplicate SKU or inactive category) |
| `PUT` | `/api/products/{id}` | Update or deactivate a product | `200 OK` | `400`, `404`, `409` (duplicate SKU or moving to inactive category) |
| `DELETE` | `/api/products/{id}` | Delete an unused product | `204 No Content` | `404`, `409` (used in an order) |

## Customers (`/api/customers`)

| Method | Path | Purpose | Success | Common Rejections |
|---|---|---|---|---|
| `GET` | `/api/customers?search=` | List or search customers by name, code, email, or phone | `200 OK` | `500` |
| `GET` | `/api/customers/{id}` | Get one customer by ID | `200 OK` | `400`, `404` |
| `POST` | `/api/customers` | Create a customer | `201 Created` | `400`, `409` (duplicate code or email) |
| `PUT` | `/api/customers/{id}` | Update customer details | `200 OK` | `400`, `404`, `409` (duplicate code or email) |
| `DELETE` | `/api/customers/{id}` | Delete a customer with no orders | `204 No Content` | `404`, `409` (has orders) |

## Sales Orders (`/api/orders`)

| Method | Path | Purpose | Success | Common Rejections |
|---|---|---|---|---|
| `GET` | `/api/orders?search=&status=&fromDate=&toDate=` | List, search, filter by status and `yyyy-MM-dd` date range | `200 OK` | `400` (invalid/future date or `fromDate > toDate`) |
| `GET` | `/api/orders/{id}` | Get one order with items, totals, and status timestamps | `200 OK` | `400`, `404` |
| `POST` | `/api/orders` | Create a `DRAFT` order with 1+ items; backend calculates totals | `201 Created` | `400` (empty items / bad qty), `404`, `409` (repeated/inactive product) |
| `PUT` | `/api/orders/{id}` | Change customer of a `DRAFT` order | `200 OK` | `400`, `404`, `409` (order not `DRAFT`) |
| `PUT` | `/api/orders/{id}/status` | Move status (`DRAFT→CONFIRMED/CANCELLED`, `CONFIRMED→FULFILLED/CANCELLED`) and update stock | `200 OK` | `400`, `404`, `409` (illegal transition, empty order, or insufficient stock) |
| `DELETE` | `/api/orders/{id}` | Delete a `DRAFT` order and cascade-delete its items | `204 No Content` | `404`, `409` (order not `DRAFT`) |

## Order Items (`/api/order-items`)

| Method | Path | Purpose | Success | Common Rejections |
|---|---|---|---|---|
| `GET` | `/api/order-items?orderId=` | List order items (for one order or all if `orderId` is omitted) | `200 OK` | `400` |
| `GET` | `/api/order-items/{id}` | Get one order item by ID | `200 OK` | `400`, `404` |
| `POST` | `/api/order-items` | Add item to a `DRAFT` order and recalculate totals | `201 Created` | `400`, `404`, `409` (not `DRAFT`, duplicate/inactive product) |
| `PUT` | `/api/order-items/{id}` | Change item quantity in a `DRAFT` order and recalculate totals | `200 OK` | `400`, `404`, `409` (not `DRAFT`) |
| `DELETE` | `/api/order-items/{id}` | Remove item from a `DRAFT` order and recalculate totals | `204 No Content` | `404`, `409` (not `DRAFT`) |

## Dashboard (`/api/dashboard`)

| Method | Path | Purpose | Success | Common Rejections |
|---|---|---|---|---|
| `GET` | `/api/dashboard/summary` | Return catalogue counts, per-status order counts, `totalSales`, `delayedOrders`, and 5 recent orders | `200 OK` | `500` |
