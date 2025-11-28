# Order Management API

Simple REST API for managing customer orders using Java and MySQL.

## Prerequisites

- Java 11 or higher
- MySQL Server
- Maven (download from https://maven.apache.org/download.cgi)

## Setup

1. **Install Maven** (if not already installed):

   ```bash
   # Windows with Chocolatey: choco install maven
   # Or download from https://maven.apache.org/download.cgi
   ```

2. **Create MySQL database:**

   ```sql
   CREATE DATABASE order_management;
   USE order_management;
   SOURCE C:/Users/Lakshya Dubey/OneDrive/Desktop/Hotwax/order-management-api/sql/create_tables.sql;
   SOURCE C:/Users/Lakshya Dubey/OneDrive/Desktop/Hotwax/order-management-api/sql/insert_sample_data.sql;
   ```

3. **Update database credentials** in `src/main/java/com/orderapi/DatabaseConnection.java`

4. **Run the application:**
   ```bash
   mvn spring-boot:run
   ```

## API Endpoints

- POST /orders - Create order
- GET /orders/{id} - Get order details
- PUT /orders/{id} - Update order
- DELETE /orders/{id} - Delete order
- POST /orders/{id}/items - Add item to order
- PUT /orders/{id}/items/{itemId} - Update order item
- DELETE /orders/{id}/items/{itemId} - Delete order item

## Test with Postman

Server runs at: http://localhost:8080

## Sample Request

POST /orders

```json
{
  "customerId": 101,
  "shippingContactMechId": 201,
  "billingContactMechId": 201,
  "orderItems": [
    {
      "productId": 301,
      "quantity": 2,
      "status": "Ordered"
    }
  ]
}
```
