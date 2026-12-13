-- Sunum için salt okunur SQL örnekleri. Uygulama bunları çalıştırmayı gerektirmez.
-- Tam tablo yapısı: kurulum.sql; uygulamadaki asıl kaynak: src/main/resources/schema.sql

-- Ürünleri kategori ve fotoğraf bilgisiyle göster.
SELECT p.id, p.name, c.name AS category, p.price, p.stock, p.active,
       CASE WHEN i.product_id IS NULL THEN FALSE ELSE TRUE END AS has_photo
FROM products p
JOIN categories c ON c.id = p.category_id
LEFT JOIN product_images i ON i.product_id = p.id
ORDER BY p.id;

-- Her müşterinin sipariş sayısı ve iptal edilmemiş toplam tutarı.
SELECT u.id, u.full_name, COUNT(o.id) AS order_count,
       COALESCE(SUM(CASE WHEN o.status <> 'CANCELLED' THEN o.total ELSE 0 END), 0) AS total_spent
FROM users u
LEFT JOIN orders o ON o.customer_id = u.id
WHERE u.role = 'CUSTOMER'
GROUP BY u.id, u.full_name
ORDER BY u.id;

-- Siparişin ürünleri ve sipariş anındaki birim fiyat.
SELECT o.id AS order_id, u.full_name, oi.product_name, oi.unit_price,
       oi.quantity, oi.unit_price * oi.quantity AS line_total, o.status
FROM orders o
JOIN users u ON u.id = o.customer_id
JOIN order_items oi ON oi.order_id = o.id
ORDER BY o.id DESC, oi.id;

-- Yüklenen fotoğrafların boyutları; BLOB içeriği listelenmez.
SELECT p.name, i.file_name, i.content_type, i.width, i.height,
       OCTET_LENGTH(i.image_data) AS bytes, i.updated_at
FROM product_images i
JOIN products p ON p.id = i.product_id;

-- Süper admin hesap işlemlerinin geçmişi.
SELECT l.id, a.full_name AS actor, t.full_name AS target, l.action, l.details, l.created_at
FROM user_management_log l
JOIN users a ON a.id = l.actor_id
JOIN users t ON t.id = l.target_id
ORDER BY l.id DESC;
