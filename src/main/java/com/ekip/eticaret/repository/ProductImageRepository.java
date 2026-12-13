package com.ekip.eticaret.repository;

import com.ekip.eticaret.model.ProductImage;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public class ProductImageRepository {
    private final JdbcTemplate jdbc;
    public ProductImageRepository(JdbcTemplate jdbc) { this.jdbc = jdbc; }

    public Optional<ProductImage> find(long productId) {
        return jdbc.query("SELECT content_type,file_name,image_data,width,height FROM product_images WHERE product_id=?",
            (rs, row) -> new ProductImage(rs.getString("content_type"), rs.getString("file_name"),
                rs.getBytes("image_data"), rs.getInt("width"), rs.getInt("height")), productId)
            .stream().findFirst();
    }

    /** Çağıran servis ürün satırını kilitler; ürün ve fotoğraf aynı transaction içindedir. */
    public void save(long productId, ProductImage image) {
        int changed = jdbc.update("UPDATE product_images SET content_type=?,file_name=?,image_data=?,width=?,height=?,updated_at=CURRENT_TIMESTAMP WHERE product_id=?",
            image.contentType(), image.fileName(), image.data(), image.width(), image.height(), productId);
        if (changed == 0) jdbc.update("INSERT INTO product_images(product_id,content_type,file_name,image_data,width,height) VALUES(?,?,?,?,?,?)",
            productId, image.contentType(), image.fileName(), image.data(), image.width(), image.height());
    }

    public void delete(long productId) { jdbc.update("DELETE FROM product_images WHERE product_id=?", productId); }
}
