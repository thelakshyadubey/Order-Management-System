package com.orderapi;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/orders")
public class OrderController {
    
    // Create order
    @PostMapping
    public ResponseEntity<String> createOrder(@RequestBody OrderHeader order) {
        try {
            Connection conn = DatabaseConnection.getConnection();
            String sql = "INSERT INTO Order_Header (order_date, customer_id, shipping_contact_mech_id, billing_contact_mech_id) VALUES (?, ?, ?, ?)";
            PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            
            stmt.setDate(1, new java.sql.Date(System.currentTimeMillis()));
            stmt.setInt(2, order.getCustomerId());
            stmt.setInt(3, order.getShippingContactMechId());
            stmt.setInt(4, order.getBillingContactMechId());
            
            stmt.executeUpdate();
            ResultSet rs = stmt.getGeneratedKeys();
            int orderId = 0;
            if (rs.next()) orderId = rs.getInt(1);
            
            // Add items if any
            if (order.getOrderItems() != null) {
                for (OrderItem item : order.getOrderItems()) {
                    String itemSql = "INSERT INTO Order_Item (order_id, product_id, quantity, status) VALUES (?, ?, ?, ?)";
                    PreparedStatement itemStmt = conn.prepareStatement(itemSql);
                    itemStmt.setInt(1, orderId);
                    itemStmt.setInt(2, item.getProductId());
                    itemStmt.setInt(3, item.getQuantity());
                    itemStmt.setString(4, item.getStatus());
                    itemStmt.executeUpdate();
                }
            }
            
            return ResponseEntity.ok("Order created with ID: " + orderId);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error: " + e.getMessage());
        }
    }
    
    // Get order
    @GetMapping("/{id}")
    public ResponseEntity<OrderHeader> getOrder(@PathVariable int id) {
        try {
            Connection conn = DatabaseConnection.getConnection();
            String sql = "SELECT * FROM Order_Header WHERE order_id = ?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                OrderHeader order = new OrderHeader();
                order.setOrderId(rs.getInt("order_id"));
                order.setOrderDate(rs.getDate("order_date"));
                order.setCustomerId(rs.getInt("customer_id"));
                order.setShippingContactMechId(rs.getInt("shipping_contact_mech_id"));
                order.setBillingContactMechId(rs.getInt("billing_contact_mech_id"));
                
                // Get order items
                List<OrderItem> items = new ArrayList<>();
                String itemSql = "SELECT * FROM Order_Item WHERE order_id = ?";
                PreparedStatement itemStmt = conn.prepareStatement(itemSql);
                itemStmt.setInt(1, id);
                ResultSet itemRs = itemStmt.executeQuery();
                
                while (itemRs.next()) {
                    OrderItem item = new OrderItem();
                    item.setOrderItemSeqId(itemRs.getInt("order_item_seq_id"));
                    item.setOrderId(itemRs.getInt("order_id"));
                    item.setProductId(itemRs.getInt("product_id"));
                    item.setQuantity(itemRs.getInt("quantity"));
                    item.setStatus(itemRs.getString("status"));
                    items.add(item);
                }
                order.setOrderItems(items);
                
                return ResponseEntity.ok(order);
            } else {
                return ResponseEntity.notFound().build();
            }
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    // Update order
    @PutMapping("/{id}")
    public ResponseEntity<String> updateOrder(@PathVariable int id, @RequestBody OrderHeader order) {
        try {
            Connection conn = DatabaseConnection.getConnection();
            String sql = "UPDATE Order_Header SET shipping_contact_mech_id = ?, billing_contact_mech_id = ? WHERE order_id = ?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, order.getShippingContactMechId());
            stmt.setInt(2, order.getBillingContactMechId());
            stmt.setInt(3, id);
            
            int updated = stmt.executeUpdate();
            if (updated > 0) {
                return ResponseEntity.ok("Order updated");
            } else {
                return ResponseEntity.notFound().build();
            }
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error: " + e.getMessage());
        }
    }
    
    // Delete order
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteOrder(@PathVariable int id) {
        try {
            Connection conn = DatabaseConnection.getConnection();
            
            // Delete items first
            String deleteItems = "DELETE FROM Order_Item WHERE order_id = ?";
            PreparedStatement itemStmt = conn.prepareStatement(deleteItems);
            itemStmt.setInt(1, id);
            itemStmt.executeUpdate();
            
            // Delete order
            String deleteOrder = "DELETE FROM Order_Header WHERE order_id = ?";
            PreparedStatement orderStmt = conn.prepareStatement(deleteOrder);
            orderStmt.setInt(1, id);
            
            int deleted = orderStmt.executeUpdate();
            if (deleted > 0) {
                return ResponseEntity.ok("Order deleted");
            } else {
                return ResponseEntity.notFound().build();
            }
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error: " + e.getMessage());
        }
    }
    
    // Add item to order
    @PostMapping("/{id}/items")
    public ResponseEntity<String> addOrderItem(@PathVariable int id, @RequestBody OrderItem item) {
        try {
            Connection conn = DatabaseConnection.getConnection();
            String sql = "INSERT INTO Order_Item (order_id, product_id, quantity, status) VALUES (?, ?, ?, ?)";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, id);
            stmt.setInt(2, item.getProductId());
            stmt.setInt(3, item.getQuantity());
            stmt.setString(4, item.getStatus());
            
            stmt.executeUpdate();
            return ResponseEntity.ok("Item added to order");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error: " + e.getMessage());
        }
    }
    
    // Update order item
    @PutMapping("/{orderId}/items/{itemId}")
    public ResponseEntity<String> updateOrderItem(@PathVariable int orderId, @PathVariable int itemId, @RequestBody OrderItem item) {
        try {
            Connection conn = DatabaseConnection.getConnection();
            String sql = "UPDATE Order_Item SET quantity = ?, status = ? WHERE order_item_seq_id = ? AND order_id = ?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, item.getQuantity());
            stmt.setString(2, item.getStatus());
            stmt.setInt(3, itemId);
            stmt.setInt(4, orderId);
            
            int updated = stmt.executeUpdate();
            if (updated > 0) {
                return ResponseEntity.ok("Item updated");
            } else {
                return ResponseEntity.notFound().build();
            }
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error: " + e.getMessage());
        }
    }
    
    // Delete order item
    @DeleteMapping("/{orderId}/items/{itemId}")
    public ResponseEntity<String> deleteOrderItem(@PathVariable int orderId, @PathVariable int itemId) {
        try {
            Connection conn = DatabaseConnection.getConnection();
            String sql = "DELETE FROM Order_Item WHERE order_item_seq_id = ? AND order_id = ?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, itemId);
            stmt.setInt(2, orderId);
            
            int deleted = stmt.executeUpdate();
            if (deleted > 0) {
                return ResponseEntity.ok("Item deleted");
            } else {
                return ResponseEntity.notFound().build();
            }
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error: " + e.getMessage());
        }
    }
}