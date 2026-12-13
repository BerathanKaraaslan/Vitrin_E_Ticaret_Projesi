package com.ekip.eticaret.repository;

import com.ekip.eticaret.model.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
public class OrderRepository {
    private final JdbcTemplate jdbc;
    private static final String SELECT = "SELECT o.*,u.full_name AS customer_name,u.email AS customer_email FROM orders o JOIN users u ON u.id=o.customer_id";
    private static final RowMapper<OrderRecord> MAPPER = (rs, row) -> new OrderRecord(
        rs.getLong("id"), rs.getLong("customer_id"), rs.getString("customer_name"), rs.getString("customer_email"),
        OrderStatus.valueOf(rs.getString("status")), rs.getObject("created_at",LocalDateTime.class), rs.getString("delivery_address"),
        rs.getBigDecimal("subtotal"), rs.getBigDecimal("shipping_fee"), rs.getBigDecimal("total"),
        PaymentMethod.valueOf(rs.getString("payment_method")),rs.getString("payment_status"),rs.getString("payment_reference"),
        ShippingMethod.valueOf(rs.getString("shipping_method")));

    public OrderRepository(JdbcTemplate jdbc) { this.jdbc = jdbc; }
    public Optional<OrderRecord> find(long id) {
        return jdbc.query(SELECT+" WHERE o.id=?", MAPPER,id).stream().findFirst();
    }
    public Optional<Long> findByCheckoutToken(long customerId, String token) {
        return jdbc.query("SELECT id FROM orders WHERE customer_id=? AND checkout_token=?",(rs,row)->rs.getLong(1),customerId,token).stream().findFirst();
    }
    public void lock(long id) {
        jdbc.queryForList("SELECT id FROM orders WHERE id=? FOR UPDATE",Long.class,id);
    }
    public List<OrderRecord> myOrders(long customerId) {
        return jdbc.query(SELECT+" WHERE o.customer_id=? ORDER BY o.created_at DESC,o.id DESC",MAPPER,customerId);
    }
    public List<OrderRecord> adminOrders(String customer, LocalDate from, LocalDate to, OrderStatus status) {
        StringBuilder sql=new StringBuilder(SELECT).append(" WHERE 1=1");
        List<Object> arguments=new ArrayList<>();
        if(customer!=null&&!customer.isBlank()) {
            sql.append(" AND (LOWER(u.full_name) LIKE LOWER(?) ESCAPE '!' OR LOWER(u.email) LIKE LOWER(?) ESCAPE '!')");
            String search="%"+customer.replace("!","!!").replace("%","!%").replace("_","!_")+"%";
            arguments.add(search); arguments.add(search);
        }
        if(from!=null) { sql.append(" AND o.created_at>=?"); arguments.add(from.atStartOfDay()); }
        if(to!=null) { sql.append(" AND o.created_at<?"); arguments.add(to.plusDays(1).atStartOfDay()); }
        if(status!=null) { sql.append(" AND o.status=?"); arguments.add(status.name()); }
        sql.append(" ORDER BY o.created_at DESC,o.id DESC");
        return jdbc.query(sql.toString(),MAPPER,arguments.toArray());
    }
    public long create(long customerId,String address,BigDecimal subtotal,BigDecimal shippingFee,PaymentMethod payment,
                       String paymentStatus,String paymentReference,ShippingMethod shipping,String token) {
        return JdbcSupport.insert(jdbc,"INSERT INTO orders(customer_id,status,delivery_address,subtotal,shipping_fee,total,payment_method,payment_status,payment_reference,shipping_method,checkout_token) VALUES (?,'CREATED',?,?,?,?,?,?,?,?,?)",
            customerId,address,subtotal,shippingFee,subtotal.add(shippingFee),payment.name(),paymentStatus,paymentReference,shipping.name(),token);
    }
    public void addItem(long orderId,CartItem item) {
        jdbc.update("INSERT INTO order_items(order_id,product_id,product_name,unit_price,quantity) VALUES (?,?,?,?,?)",
            orderId,item.productId(),item.productName(),item.unitPrice(),item.quantity());
    }
    public List<OrderItem> items(long orderId) {
        return jdbc.query("SELECT * FROM order_items WHERE order_id=? ORDER BY product_id",(rs,row)->new OrderItem(
            rs.getLong("id"),rs.getLong("order_id"),rs.getLong("product_id"),rs.getString("product_name"),rs.getBigDecimal("unit_price"),rs.getInt("quantity")),orderId);
    }
    public int changeStatus(long id,OrderStatus previous,OrderStatus next,String paymentStatus) {
        return jdbc.update("UPDATE orders SET status=?,payment_status=? WHERE id=? AND status=?",next.name(),paymentStatus,id,previous.name());
    }
    public void addHistory(long orderId,OrderStatus previous,OrderStatus next,long actorId) {
        jdbc.update("INSERT INTO order_history(order_id,previous_status,new_status,actor_id) VALUES (?,?,?,?)",
            orderId,previous==null?null:previous.name(),next.name(),actorId);
    }
    public List<OrderHistory> history(long orderId) {
        return jdbc.query("SELECT h.*,u.full_name AS actor_name FROM order_history h JOIN users u ON u.id=h.actor_id WHERE h.order_id=? ORDER BY h.created_at,h.id",
            (rs,row)->new OrderHistory(rs.getLong("id"),rs.getLong("order_id"),rs.getString("previous_status"),rs.getString("new_status"),
                rs.getString("actor_name"),rs.getObject("created_at",LocalDateTime.class)),orderId);
    }
}
