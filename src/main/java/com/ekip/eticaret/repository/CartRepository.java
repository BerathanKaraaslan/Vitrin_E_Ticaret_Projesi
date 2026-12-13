package com.ekip.eticaret.repository;

import com.ekip.eticaret.model.CartItem;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public class CartRepository {
    private final JdbcTemplate jdbc;
    public CartRepository(JdbcTemplate jdbc) { this.jdbc = jdbc; }
    public List<CartItem> items(long userId) {
        return jdbc.query("SELECT p.id,p.name,p.price,c.quantity,p.stock,p.active,p.icon, "
            + "(p.active=TRUE AND EXISTS (SELECT 1 FROM product_images i WHERE i.product_id=p.id)) AS has_image "
            + "FROM cart_items c JOIN products p ON p.id=c.product_id WHERE c.user_id=? ORDER BY p.id",
            (rs, row) -> new CartItem(rs.getLong("id"), rs.getString("name"), rs.getBigDecimal("price"),
                rs.getInt("quantity"), rs.getInt("stock"), rs.getBoolean("active"), rs.getString("icon"),
                rs.getBoolean("has_image")), userId);
    }
    public int quantity(long userId, long productId) {
        List<Integer> quantities = jdbc.query("SELECT quantity FROM cart_items WHERE user_id=? AND product_id=?",
            (rs, row) -> rs.getInt(1), userId, productId);
        return quantities.isEmpty() ? 0 : quantities.get(0);
    }
    public void setQuantity(long userId, long productId, int quantity) {
        if (quantity(userId, productId) == 0) {
            jdbc.update("INSERT INTO cart_items(user_id,product_id,quantity) VALUES (?,?,?)", userId, productId, quantity);
        } else jdbc.update("UPDATE cart_items SET quantity=? WHERE user_id=? AND product_id=?", quantity, userId, productId);
    }
    public void remove(long userId, long productId) {
        jdbc.update("DELETE FROM cart_items WHERE user_id=? AND product_id=?", userId, productId);
    }
    public void clear(long userId) { jdbc.update("DELETE FROM cart_items WHERE user_id=?", userId); }
}
