-- Sample orders and order items

-- Sample orders
INSERT INTO Order_Header (order_date, customer_id, shipping_contact_mech_id, billing_contact_mech_id)
VALUES ('2024-01-15', 101, 201, 201);

INSERT INTO Order_Header (order_date, customer_id, shipping_contact_mech_id, billing_contact_mech_id)
VALUES ('2024-01-16', 102, 202, 203);

-- Sample order items
INSERT INTO Order_Item (order_id, product_id, quantity, status)
VALUES (1, 301, 2, 'Ordered');

INSERT INTO Order_Item (order_id, product_id, quantity, status)
VALUES (1, 302, 1, 'Ordered');

INSERT INTO Order_Item (order_id, product_id, quantity, status)
VALUES (2, 303, 3, 'Shipped');