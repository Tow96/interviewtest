# Order API interview exercise

A simple Spring MVC REST API with constructor-based dependency injection:
controller -> service -> repository (in-memory array).
The repository starts with five sample orders (IDs 1-5). Changes are lost when
the application stops.

Requires Java 17 or later. On Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

Endpoints:

- `POST /orders` accepts `{"product":"Keyboard","quantity":1}` and returns HTTP 201.
- `GET /orders` lists orders.
- `GET /orders/{id}` returns an order, or HTTP 404 if it does not exist.
- `OrderService` validates input: product is required (trimmed, max 255 chars),
  quantity must be 1-1000, and order IDs must be positive. Invalid input returns HTTP 400.
- New orders start at ID 6; the array can grow to 100 slots.

## Interview scenario

This exercise intentionally contains a repository bug. Creating another order
overwrites the previous order. It is not suitable for production.

```powershell
Invoke-RestMethod http://localhost:8080/orders
Invoke-RestMethod http://localhost:8080/orders -Method Post -ContentType 'application/json' -Body '{"product":"Desk Lamp","quantity":1}'
Invoke-RestMethod http://localhost:8080/orders -Method Post -ContentType 'application/json' -Body '{"product":"Notebook","quantity":2}'
Invoke-RestMethod http://localhost:8080/orders
```

Expected correct behavior: seven separate orders. Actual exercise behavior:
five remain (IDs 2-5 and 7), and `/orders/1` and `/orders/6` return 404.

Interviewer note: Ask the candidate to trace how order IDs map to array positions
and why earlier orders disappear.

Run tests with `.\mvnw.cmd test`. The API test characterizes the intentional bug;
the candidate should update that assertion when fixing it.
