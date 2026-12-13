package com.ekip.eticaret;

import com.ekip.eticaret.config.ShopSettings;
import com.ekip.eticaret.exception.BusinessException;
import com.ekip.eticaret.model.*;
import com.ekip.eticaret.service.*;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.*;

import static org.junit.jupiter.api.Assertions.*;

/** Gerçek JDBC + H2 ile kritik iş kuralları; testler demo/veri dosyasını değiştirmez. */
@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:business_test;DB_CLOSE_DELAY=-1;LOCK_TIMEOUT=10000",
        "app.seed-demo=false"
})
class BusinessFlowTest {
    @Autowired JdbcTemplate jdbc;
    @Autowired PasswordEncoder encoder;
    @Autowired UserService users;
    @Autowired CatalogService catalog;
    @Autowired CartService cart;
    @Autowired OrderService orders;
    @Autowired NotificationService notifications;
    @Autowired com.ekip.eticaret.pattern.observer.OrderEventPublisher publisher;
    long customerId, secondId, adminId, categoryId, productId, secondProductId;

    @BeforeEach
    void setup() {
        for (String table : List.of("notifications", "order_history", "order_items", "orders", "cart_items", "products", "categories", "users"))
            jdbc.update("DELETE FROM " + table);
        String hash = encoder.encode("Test12345!");
        adminId = user("Yönetici", "admin@test.com", "ADMIN", hash);
        customerId = user("Birinci Müşteri", "musteri@test.com", "CUSTOMER", hash);
        secondId = user("İkinci Müşteri", "ikinci@test.com", "CUSTOMER", hash);
        jdbc.update("INSERT INTO categories(name,description) VALUES('Teknoloji','Örnek kategori')");
        categoryId = jdbc.queryForObject("SELECT id FROM categories WHERE name='Teknoloji'", Long.class);
        productId = product("Kulaklık", "100.00", 10, true);
        secondProductId = product("Klavye", "200.00", 5, true);
        customer();
    }

    @AfterEach void clearAuthentication() { SecurityContextHolder.clearContext(); }

    private long user(String name, String email, String role, String hash) {
        jdbc.update("INSERT INTO users(full_name,email,password_hash,role,address) VALUES(?,?,?,?,?)",
                name, email, hash, role, "Kırklareli Merkez, Test Mahallesi No: 1");
        return jdbc.queryForObject("SELECT id FROM users WHERE email=?", Long.class, email);
    }

    private long product(String name, String price, int stock, boolean active) {
        jdbc.update("INSERT INTO products(category_id,name,description,price,stock,active,icon) VALUES(?,?,?,?,?,?,?)",
                categoryId, name, "Test açıklaması", new BigDecimal(price), stock, active, "📦");
        return jdbc.queryForObject("SELECT MAX(id) FROM products", Long.class);
    }

    private void as(String email, String role) {
        SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(
                email, "", AuthorityUtils.createAuthorityList("ROLE_" + role)));
    }

    private void customer() { as("musteri@test.com", "CUSTOMER"); }
    private void admin() { as("admin@test.com", "ADMIN"); }
    private int stock(long id) { return jdbc.queryForObject("SELECT stock FROM products WHERE id=?", Integer.class, id); }
    private int count(String table) { return jdbc.queryForObject("SELECT COUNT(*) FROM " + table, Integer.class); }
    private long checkout() { return orders.checkout("Test Mahallesi, No: 3, Kırklareli", PaymentMethod.CARD, ShippingMethod.STANDARD, false, UUID.randomUUID().toString()); }

    @Test void registrationHashesPasswordAndPreventsDuplicateEmail() {
        users.register("Yeni Müşteri", "  YENI@test.com ", "05551234567", "Kırklareli Merkez", "Guclu123!");
        var created = users.findByEmail("yeni@test.com").orElseThrow();
        assertEquals(Role.CUSTOMER, created.role());
        assertNotEquals("Guclu123!", created.passwordHash());
        assertTrue(encoder.matches("Guclu123!", created.passwordHash()));
        assertThrows(BusinessException.class, () -> users.register("Başka Kişi", "yeni@test.com", "", "", "Guclu123!"));
    }

    @Test void profileChangesOnlyAuthenticatedCustomer() {
        users.updateProfile("Güncel İsim", "05551234567", "Yeni adres, Kırklareli");
        assertEquals("Güncel İsim", users.current().fullName());
        assertEquals("İkinci Müşteri", jdbc.queryForObject("SELECT full_name FROM users WHERE id=?", String.class, secondId));
    }

    @Test void catalogueFiltersAllThreeCriteriaAndProtectsInactiveProducts() {
        product("Gizli Ürün", "120.00", 4, false);
        var list = catalog.products("Kulak", categoryId, new BigDecimal("80"), new BigDecimal("150"), false);
        assertEquals(1, list.size());
        assertEquals(productId, list.get(0).id());
        assertEquals(2, catalog.products("", null, null, null, false).size());
        assertThrows(AccessDeniedException.class, () -> catalog.products("", null, null, null, true));
        assertThrows(BusinessException.class, () -> catalog.products("", null, new BigDecimal("500"), new BigDecimal("100"), false));
    }

    @Test void cartAddsUpdatesRemovesAndCalculatesOnServer() {
        cart.add(productId, 2);
        cart.add(productId, 1);
        assertEquals(3, cart.items().get(0).quantity());
        assertEquals(0, new BigDecimal("300").compareTo(cart.subtotal()));
        cart.update(productId, 4);
        assertEquals(4, cart.items().get(0).quantity());
        assertThrows(BusinessException.class, () -> cart.update(productId, 0));
        assertThrows(BusinessException.class, () -> cart.add(secondProductId, 100));
        cart.remove(productId);
        assertTrue(cart.items().isEmpty());
    }

    @Test void checkoutAtomicallyCreatesOrderHistoryNotificationAndDecreasesStock() {
        cart.add(productId, 2);
        long id = checkout();
        var order = orders.get(id);
        assertEquals(OrderStatus.CREATED, order.status());
        assertEquals(8, stock(productId));
        assertEquals(0, new BigDecimal("249.90").compareTo(order.total()));
        assertEquals(1, orders.items(id).size());
        assertEquals(1, orders.history(id).size());
        assertEquals(1, notifications.mine().size());
        assertTrue(cart.items().isEmpty());
        assertTrue(order.paymentStatus().contains("simülasyon"));
    }

    @Test void insufficientStockRollsBackTheWholeMultiProductOrder() {
        cart.add(productId, 2);
        cart.add(secondProductId, 1);
        jdbc.update("UPDATE products SET stock=0 WHERE id=?", secondProductId);
        assertThrows(BusinessException.class, this::checkout);
        assertEquals(10, stock(productId));
        assertEquals(0, count("orders"));
        assertEquals(0, count("notifications"));
        assertEquals(2, cart.items().size());
    }

    @Test void failedPaymentRollsBackOrderStockAndObservers() {
        cart.add(productId, 2);
        assertThrows(BusinessException.class, () -> orders.checkout("Kırklareli Merkez, Sokak 1", PaymentMethod.CARD,
                ShippingMethod.STANDARD, true, UUID.randomUUID().toString()));
        assertEquals(10, stock(productId));
        assertEquals(0, count("orders"));
        assertEquals(0, count("order_history"));
        assertEquals(0, count("notifications"));
        assertEquals(1, cart.items().size());
    }

    @Test void cancellationRestoresStockExactlyOnce() {
        cart.add(productId, 3);
        long id = checkout();
        orders.cancel(id);
        assertEquals(OrderStatus.CANCELLED, orders.get(id).status());
        assertEquals(10, stock(productId));
        assertEquals(2, orders.history(id).size());
        assertThrows(BusinessException.class, () -> orders.cancel(id));
        assertEquals(10, stock(productId));
    }

    @Test void observerFailureRollsBackOrderHistoryStockAndCartTogether() {
        cart.add(productId, 2);
        com.ekip.eticaret.pattern.observer.OrderObserver failing = event -> {
            throw new IllegalStateException("Test: bildirim yazımı başarısız");
        };
        publisher.subscribe(failing);
        try {
            assertThrows(IllegalStateException.class, this::checkout);
            assertEquals(10, stock(productId));
            assertEquals(0, count("orders"));
            assertEquals(0, count("order_history"));
            assertEquals(0, count("notifications"));
            assertEquals(1, cart.items().size());
        } finally { publisher.unsubscribe(failing); }
    }

    @Test void stateObjectsEnforceSequenceAndTerminalStates() {
        cart.add(productId, 1);
        long id = checkout();
        admin();
        assertThrows(BusinessException.class, () -> orders.changeStatus(id, OrderStatus.SHIPPED));
        for (OrderStatus status : List.of(OrderStatus.APPROVED, OrderStatus.PREPARING, OrderStatus.SHIPPED, OrderStatus.DELIVERED))
            orders.changeStatus(id, status);
        assertEquals(OrderStatus.DELIVERED, orders.get(id).status());
        assertThrows(BusinessException.class, () -> orders.changeStatus(id, OrderStatus.CREATED));
        assertThrows(BusinessException.class, () -> orders.cancel(id));
        assertEquals(9, stock(productId));
    }

    @Test void customerCannotReadCancelOrInspectAnotherCustomersOrder() {
        cart.add(productId, 1);
        long id = checkout();
        long notificationId = notifications.mine().get(0).id();
        as("ikinci@test.com", "CUSTOMER");
        assertTrue(orders.myOrders().isEmpty());
        assertThrows(AccessDeniedException.class, () -> orders.get(id));
        assertThrows(AccessDeniedException.class, () -> orders.items(id));
        assertThrows(AccessDeniedException.class, () -> orders.history(id));
        assertThrows(AccessDeniedException.class, () -> orders.cancel(id));
        assertThrows(AccessDeniedException.class, () -> notifications.markRead(notificationId));
    }

    @Test void customerCannotCallAdminMutationsDirectly() {
        assertThrows(AccessDeniedException.class, () -> catalog.saveCategory(null, "İzinsiz", ""));
        assertThrows(AccessDeniedException.class, () -> catalog.deleteProduct(productId));
        assertThrows(AccessDeniedException.class, () -> orders.adminOrders("", null, null, null));
    }

    @Test void oldOrderKeepsProductPriceNameAndDeliveryAddressSnapshots() {
        cart.add(productId, 2);
        long id = checkout();
        jdbc.update("UPDATE products SET name='Yeni ad', price=999.00 WHERE id=?", productId);
        users.updateProfile("Yeni Müşteri Adı", "", "Yeni profil adresi");
        var item = orders.items(id).get(0);
        assertEquals("Kulaklık", item.productName());
        assertEquals(0, new BigDecimal("100.00").compareTo(item.unitPrice()));
        assertEquals("Test Mahallesi, No: 3, Kırklareli", orders.get(id).deliveryAddress());
        assertEquals(0, new BigDecimal("249.90").compareTo(orders.get(id).total()));
    }

    @Test void productDeactivatedAfterAddingToCartCannotBePurchased() {
        cart.add(productId, 1);
        jdbc.update("UPDATE products SET active=FALSE WHERE id=?", productId);
        assertThrows(BusinessException.class, this::checkout);
        assertEquals(10, stock(productId));
        assertEquals(0, count("orders"));
    }

    @Test void realProductAndCategoryCrudProtectsHistoricalReferences() {
        cart.add(productId, 1);
        long orderId = checkout();
        admin();
        assertThrows(BusinessException.class, () -> catalog.deleteProduct(productId));
        assertThrows(BusinessException.class, () -> catalog.deleteCategory(categoryId));
        catalog.saveProduct(secondProductId, "Düzenlenen Klavye", "Açıklama", categoryId, new BigDecimal("250.00"), 8, false, "⌨️");
        assertEquals("Düzenlenen Klavye", catalog.product(secondProductId).name());
        catalog.deleteProduct(secondProductId);
        assertEquals(0, jdbc.queryForObject("SELECT COUNT(*) FROM products WHERE id=?", Integer.class, secondProductId));
        catalog.saveCategory(null, "Boş Kategori", "Silme denemesi");
        long newCategory = catalog.categories().stream().filter(c -> c.name().equals("Boş Kategori")).findFirst().orElseThrow().id();
        catalog.saveCategory(newCategory, "Düzenlenen Kategori", "Yeni açıklama");
        catalog.deleteCategory(newCategory);
        assertEquals(1, catalog.categories().size());
        assertEquals(1, orders.items(orderId).size());
    }

    @Test void singletonAndShippingStrategiesApplyConfiguredFees() {
        assertSame(ShopSettings.getInstance(), ShopSettings.getInstance());
        assertEquals(0, new BigDecimal("49.90").compareTo(orders.shippingCost(new BigDecimal("49999.99"), ShippingMethod.STANDARD)));
        assertEquals(0, BigDecimal.ZERO.compareTo(orders.shippingCost(new BigDecimal("50000.00"), ShippingMethod.STANDARD)));
        assertEquals(0, new BigDecimal("99.90").compareTo(orders.shippingCost(new BigDecimal("2000.00"), ShippingMethod.EXPRESS)));
    }

    @Test void emptyCartAndMissingAddressDoNotCreateOrders() {
        assertThrows(BusinessException.class, this::checkout);
        cart.add(productId, 1);
        assertThrows(BusinessException.class, () -> orders.checkout(" ", PaymentMethod.CARD, ShippingMethod.STANDARD, false, UUID.randomUUID().toString()));
        assertEquals(0, count("orders"));
    }

    @Test void repeatedCheckoutTokenDoesNotCreateDuplicateOrderOrDecreaseStockTwice() {
        cart.add(productId, 2);
        String token = UUID.randomUUID().toString();
        long first = orders.checkout("Kırklareli Merkez adresi", PaymentMethod.CARD, ShippingMethod.STANDARD, false, token);
        long second = orders.checkout("Kırklareli Merkez adresi", PaymentMethod.CARD, ShippingMethod.STANDARD, false, token);
        assertEquals(first, second);
        assertEquals(1, count("orders"));
        assertEquals(8, stock(productId));
    }

    @Test void twoCustomersCompetingForLastItemProduceOnlyOneOrder() throws Exception {
        jdbc.update("UPDATE products SET stock=1 WHERE id=?", productId);
        cart.add(productId, 1);
        as("ikinci@test.com", "CUSTOMER");
        cart.add(productId, 1);
        CountDownLatch start = new CountDownLatch(1);
        ExecutorService pool = Executors.newFixedThreadPool(2);
        try {
            Callable<Boolean> first = concurrentCheckout("musteri@test.com", start);
            Callable<Boolean> second = concurrentCheckout("ikinci@test.com", start);
            Future<Boolean> a = pool.submit(first), b = pool.submit(second);
            start.countDown();
            int success = (a.get(20, TimeUnit.SECONDS) ? 1 : 0) + (b.get(20, TimeUnit.SECONDS) ? 1 : 0);
            assertEquals(1, success);
            assertEquals(1, count("orders"));
            assertEquals(0, stock(productId));
        } finally { pool.shutdownNow(); }
    }

    private Callable<Boolean> concurrentCheckout(String email, CountDownLatch start) {
        return () -> {
            as(email, "CUSTOMER");
            try {
                start.await();
                checkout();
                return true;
            } catch (BusinessException ex) { return false; }
            finally { SecurityContextHolder.clearContext(); }
        };
    }

    @Test void adminOrderFiltersCombineCustomerDateAndState() {
        cart.add(productId, 1);
        checkout();
        admin();
        assertEquals(1, orders.adminOrders("Birinci", LocalDate.now().minusDays(1), LocalDate.now().plusDays(1), OrderStatus.CREATED).size());
        assertTrue(orders.adminOrders("İkinci", null, null, null).isEmpty());
        assertTrue(orders.adminOrders("", null, null, OrderStatus.DELIVERED).isEmpty());
        assertThrows(BusinessException.class, () -> orders.adminOrders("", LocalDate.now().plusDays(1), LocalDate.now(), null));
    }

    @Test void cashOnDeliveryIsNotFalselyMarkedPaidBeforeDelivery() {
        cart.add(productId, 1);
        long id = orders.checkout("Kırklareli Merkez adresi", PaymentMethod.CASH_ON_DELIVERY, ShippingMethod.EXPRESS, false, UUID.randomUUID().toString());
        assertEquals("Teslimatta ödenecek", orders.get(id).paymentStatus());
        assertEquals(0, new BigDecimal("199.90").compareTo(orders.get(id).total()));
    }
}
