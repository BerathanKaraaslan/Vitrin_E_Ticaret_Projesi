package com.ekip.eticaret.repository;

import com.ekip.eticaret.model.Category;
import com.ekip.eticaret.model.Product;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
public class CatalogRepository {
    private final JdbcTemplate jdbc;
    private static final String SELECT_PRODUCTS = "SELECT p.*, c.name AS category_name, "
        + "EXISTS (SELECT 1 FROM product_images i WHERE i.product_id=p.id) AS has_image "
        + "FROM products p JOIN categories c ON c.id=p.category_id";
    private static final RowMapper<Product> PRODUCT_MAPPER = (rs, row) -> new Product(
        rs.getLong("id"), rs.getLong("category_id"), rs.getString("category_name"),
        rs.getString("name"), rs.getString("description"), rs.getBigDecimal("price"),
        rs.getInt("stock"), rs.getBoolean("active"), rs.getString("icon"), rs.getBoolean("has_image"));
    private static final RowMapper<Category> CATEGORY_MAPPER = (rs, row) -> new Category(
        rs.getLong("id"), rs.getString("name"), rs.getString("description"));

    public CatalogRepository(JdbcTemplate jdbc) { this.jdbc = jdbc; }
    public List<Category> categories() {
        return jdbc.query("SELECT * FROM categories ORDER BY name", CATEGORY_MAPPER);
    }
    /** Mağazada yalnızca en az bir aktif ürünü bulunan kategoriler görünür. */
    public List<Category> storefrontCategories() {
        return jdbc.query("SELECT c.* FROM categories c WHERE EXISTS "
            + "(SELECT 1 FROM products p WHERE p.category_id=c.id AND p.active=TRUE) ORDER BY c.name", CATEGORY_MAPPER);
    }
    public Optional<Category> category(long id) {
        return jdbc.query("SELECT * FROM categories WHERE id=?", CATEGORY_MAPPER, id).stream().findFirst();
    }
    public boolean categoryNameExists(String name, Long exceptId) {
        String sql = "SELECT COUNT(*) FROM categories WHERE LOWER(name)=LOWER(?)";
        Integer count = exceptId == null ? jdbc.queryForObject(sql, Integer.class, name)
            : jdbc.queryForObject(sql + " AND id<>?", Integer.class, name, exceptId);
        return count != null && count > 0;
    }
    public List<Product> products(String query, Long categoryId, BigDecimal min, BigDecimal max, boolean inactive) {
        StringBuilder sql = new StringBuilder(SELECT_PRODUCTS).append(" WHERE 1=1");
        List<Object> arguments = new ArrayList<>();
        if (!inactive) sql.append(" AND p.active=TRUE");
        if (query != null && !query.isBlank()) {
            sql.append(" AND LOWER(p.name) LIKE LOWER(?) ESCAPE '!'");
            arguments.add("%" + query.replace("!", "!!").replace("%", "!%").replace("_", "!_") + "%");
        }
        if (categoryId != null) { sql.append(" AND p.category_id=?"); arguments.add(categoryId); }
        if (min != null) { sql.append(" AND p.price>=?"); arguments.add(min); }
        if (max != null) { sql.append(" AND p.price<=?"); arguments.add(max); }
        sql.append(" ORDER BY p.id ASC");
        return jdbc.query(sql.toString(), PRODUCT_MAPPER, arguments.toArray());
    }
    public Optional<Product> product(long id) {
        return jdbc.query(SELECT_PRODUCTS + " WHERE p.id=?", PRODUCT_MAPPER, id).stream().findFirst();
    }
    public long saveProduct(Long id, String name, String description, long category, BigDecimal price, int stock, boolean active, String icon) {
        if (id == null) {
            return JdbcSupport.insert(jdbc, "INSERT INTO products(name,description,category_id,price,stock,active,icon) VALUES (?,?,?,?,?,?,?)",
                name, description, category, price, stock, active, icon);
        } else {
            jdbc.update("UPDATE products SET name=?,description=?,category_id=?,price=?,stock=?,active=?,icon=? WHERE id=?",
                name, description, category, price, stock, active, icon, id);
            return id;
        }
    }
    public void saveCategory(Long id, String name, String description) {
        if (id == null) jdbc.update("INSERT INTO categories(name,description) VALUES (?,?)", name, description);
        else jdbc.update("UPDATE categories SET name=?,description=? WHERE id=?", name, description, id);
    }
    public boolean categoryHasProducts(long id) {
        return jdbc.queryForObject("SELECT COUNT(*) FROM products WHERE category_id=?", Long.class, id) > 0;
    }
    public boolean productHasOrders(long id) {
        return jdbc.queryForObject("SELECT COUNT(*) FROM order_items WHERE product_id=?", Long.class, id) > 0;
    }
    public void deleteCategory(long id) { jdbc.update("DELETE FROM categories WHERE id=?", id); }
    public void deleteProduct(long id) {
        jdbc.update("DELETE FROM cart_items WHERE product_id=?", id);
        jdbc.update("DELETE FROM products WHERE id=?", id);
    }
    public void lockProduct(long id) {
        jdbc.queryForList("SELECT id FROM products WHERE id=? FOR UPDATE", Long.class, id);
    }
    public void lockCategory(long id) {
        jdbc.queryForList("SELECT id FROM categories WHERE id=? FOR UPDATE", Long.class, id);
    }
    /** Satır sayısı 0 ise stok yetersizdir veya ürün artık satışta değildir. */
    public int decreaseStock(long id, int quantity) {
        return jdbc.update("UPDATE products SET stock=stock-? WHERE id=? AND active=TRUE AND stock>=?", quantity, id, quantity);
    }
    public void restoreStock(long id, int quantity) {
        jdbc.update("UPDATE products SET stock=stock+? WHERE id=?", quantity, id);
    }
}
