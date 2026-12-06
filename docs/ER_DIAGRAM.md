# Entity-Relationship Diagram (`order_admin_db`)

The system uses **five InnoDB tables** in MySQL `8.4`: `category`, `product`, `customer`, `sales_order`, and `order_item`.

```mermaid
erDiagram
    CATEGORY ||--o{ PRODUCT : "contains (0 or more)"
    CUSTOMER ||--o{ SALES_ORDER : "places (0 or more)"
    SALES_ORDER ||--o{ ORDER_ITEM : "has (0 or more)"
    PRODUCT ||--o{ ORDER_ITEM : "appears in (0 or more)"

    CATEGORY {
        BIGINT category_id PK
        VARCHAR category_name UK
        VARCHAR description
        BOOLEAN active
    }

    PRODUCT {
        BIGINT product_id PK
        VARCHAR sku UK
        VARCHAR product_name
        BIGINT category_id FK
        DECIMAL unit_price
        INT stock_quantity
        VARCHAR description
        BOOLEAN active
    }

    CUSTOMER {
        BIGINT customer_id PK
        VARCHAR customer_code UK
        VARCHAR full_name
        VARCHAR email UK
        VARCHAR phone
        VARCHAR billing_address
        VARCHAR shipping_address
    }

    SALES_ORDER {
        BIGINT order_id PK
        VARCHAR order_number UK
        BIGINT customer_id FK
        DATETIME order_date
        VARCHAR order_status
        DECIMAL subtotal
        DECIMAL tax_amount
        DECIMAL grand_total
        DATETIME confirmed_at
        DATETIME fulfilled_at
        DATETIME cancelled_at
    }

    ORDER_ITEM {
        BIGINT order_item_id PK
        BIGINT order_id FK
        BIGINT product_id FK
        INT quantity
        DECIMAL unit_price
        DECIMAL line_total
    }
```

## Relationships and Constraints

- **Cardinality notation:** `||` = mandatory "one" side, `o{` = optional "zero or many" side. A new order requires at least one item when created, while an existing `DRAFT` order may temporarily become empty if its items are deleted (it cannot be confirmed while empty).
- **Foreign keys:**
  - `product.category_id → category.category_id` (`ON DELETE RESTRICT`)
  - `sales_order.customer_id → customer.customer_id` (`ON DELETE RESTRICT`)
  - `order_item.order_id → sales_order.order_id` (`ON DELETE CASCADE` so deleting a `DRAFT` order removes its items)
  - `order_item.product_id → product.product_id` (`ON DELETE RESTRICT`)
- **Unique constraints:** `category_name`, `sku`, `customer_code`, `email`, `order_number`, and composite `UNIQUE(order_id, product_id)` on `order_item`.
- **Status history:** `order_date`, `confirmed_at`, `fulfilled_at`, and `cancelled_at` live on `sales_order` so status history is preserved without adding a sixth table.
