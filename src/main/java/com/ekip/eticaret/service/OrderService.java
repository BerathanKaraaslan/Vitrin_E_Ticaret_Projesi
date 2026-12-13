package com.ekip.eticaret.service;

import com.ekip.eticaret.exception.BusinessException;
import com.ekip.eticaret.model.*;
import com.ekip.eticaret.pattern.observer.OrderEvent;
import com.ekip.eticaret.pattern.observer.OrderEventPublisher;
import com.ekip.eticaret.pattern.payment.PaymentFactoryRegistry;
import com.ekip.eticaret.pattern.payment.PaymentRequest;
import com.ekip.eticaret.pattern.payment.PaymentResult;
import com.ekip.eticaret.pattern.shipping.ShippingCostStrategy;
import com.ekip.eticaret.pattern.state.OrderStateRegistry;
import com.ekip.eticaret.repository.CartRepository;
import com.ekip.eticaret.repository.CatalogRepository;
import com.ekip.eticaret.repository.OrderRepository;
import com.ekip.eticaret.repository.UserRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class OrderService {
    private final OrderRepository orders;
    private final CartRepository carts;
    private final CatalogRepository catalog;
    private final UserRepository userRepository;
    private final UserService users;
    private final PaymentFactoryRegistry payments;
    private final OrderStateRegistry states;
    private final OrderEventPublisher events;
    private final Map<ShippingMethod,ShippingCostStrategy> shippingStrategies=new EnumMap<>(ShippingMethod.class);

    public OrderService(OrderRepository orders,CartRepository carts,CatalogRepository catalog,
                        UserRepository userRepository,UserService users,PaymentFactoryRegistry payments,
                        OrderStateRegistry states,OrderEventPublisher events,List<ShippingCostStrategy> strategies) {
        this.orders=orders; this.carts=carts; this.catalog=catalog; this.userRepository=userRepository;
        this.users=users; this.payments=payments; this.states=states; this.events=events;
        for(ShippingCostStrategy strategy:strategies) shippingStrategies.put(strategy.method(),strategy);
    }

    /** Siparişin bütün veritabanı değişiklikleri tek transaction'da tamamlanır. */
    @Transactional
    public long checkout(String address,PaymentMethod payment,ShippingMethod shipping,boolean simulateFailure,String checkoutToken) {
        UserAccount customer=users.requireCustomer();
        String token=Checks.text(checkoutToken,1,120,"Sipariş işlem anahtarı");
        // Aynı müşterinin çift tıklaması ve eşzamanlı sepet güncellemesi sıraya girer.
        userRepository.lock(customer.id());
        Optional<Long> previous=orders.findByCheckoutToken(customer.id(),token);
        if(previous.isPresent()) return previous.get();

        String deliveryAddress=Checks.text(address,10,1000,"Teslimat adresi");
        if(payment==null) throw new BusinessException("Bir ödeme yöntemi seçiniz.");
        if(shipping==null) throw new BusinessException("Bir kargo yöntemi seçiniz.");
        List<CartItem> beforeLock=carts.items(customer.id());
        if(beforeLock.isEmpty()) throw new BusinessException("Sepetiniz boş. Önce ürün ekleyiniz.");
        // Bütün müşteriler ürünleri kimlik sırasıyla kilitler: tutarlı fiyat ve stok.
        for(CartItem item:beforeLock) catalog.lockProduct(item.productId());
        List<CartItem> items=carts.items(customer.id());
        if(items.size()!=beforeLock.size()) throw new BusinessException("Sepetinizdeki ürünler değişti. Sepeti yenileyip tekrar deneyiniz.");
        BigDecimal subtotal=new BigDecimal("0.00");
        for(CartItem item:items) {
            Checks.quantity(item.quantity());
            if(!item.active()) throw new BusinessException(item.productName()+" artık satışta değil. Sepetinizden çıkarınız.");
            if(catalog.decreaseStock(item.productId(),item.quantity())!=1)
                throw new BusinessException(item.productName()+" için yeterli stok yok. Sepetinizi güncelleyiniz.");
            subtotal=subtotal.add(item.lineTotal());
        }
        BigDecimal fee=shippingCost(subtotal,shipping);
        BigDecimal total=subtotal.add(fee);
        if(total.compareTo(new BigDecimal("999999999999.99"))>0) throw new BusinessException("Sipariş tutarı desteklenen sınırı aşıyor.");
        // Gerçek ödeme/ağ çağrısı yoktur. Test reddinde RuntimeException tüm stokları geri alır.
        PaymentResult paymentResult=payments.forMethod(payment).process(new PaymentRequest(total,simulateFailure));
        long orderId=orders.create(customer.id(),deliveryAddress,subtotal,fee,payment,paymentResult.status(),paymentResult.reference(),shipping,token);
        for(CartItem item:items) orders.addItem(orderId,item);
        carts.clear(customer.id());
        events.publish(new OrderEvent(orderId,customer.id(),customer.id(),null,OrderStatus.CREATED));
        return orderId;
    }

    public List<OrderRecord> myOrders() { return orders.myOrders(users.requireCustomer().id()); }

    public List<OrderRecord> adminOrders(String customer,LocalDate from,LocalDate to,OrderStatus status) {
        users.requireAdmin();
        String search=Checks.text(customer,0,254,"Müşteri araması");
        if(from!=null&&to!=null&&from.isAfter(to)) throw new BusinessException("Başlangıç tarihi bitiş tarihinden sonra olamaz.");
        if((from!=null&&(from.getYear()<1900||from.getYear()>9998))||(to!=null&&(to.getYear()<1900||to.getYear()>9998)))
            throw new BusinessException("Tarih 1900–9998 yılları arasında olmalıdır.");
        return orders.adminOrders(search,from,to,status);
    }

    public OrderRecord get(long id) {
        UserAccount actor=users.current();
        OrderRecord order=find(id);
        assertOwnerOrAdmin(order,actor);
        return order;
    }
    public List<OrderItem> items(long id) { get(id); return orders.items(id); }
    public List<OrderHistory> history(long id) { get(id); return orders.history(id); }

    @Transactional
    public void changeStatus(long id,OrderStatus target) {
        UserAccount actor=users.requireAdmin();
        orders.lock(id);
        applyTransition(find(id),target,actor);
    }

    @Transactional
    public void cancel(long id) {
        UserAccount actor=users.current();
        orders.lock(id);
        OrderRecord order=find(id);
        assertOwnerOrAdmin(order,actor);
        applyTransition(order,OrderStatus.CANCELLED,actor);
    }

    public List<OrderStatus> allowedTransitions(OrderStatus status) { return states.forStatus(status).allowedTransitions(); }

    public BigDecimal shippingCost(BigDecimal subtotal,ShippingMethod shipping) {
        if(subtotal==null||subtotal.signum()<0) throw new BusinessException("Sepet tutarı geçersiz.");
        ShippingCostStrategy strategy=shippingStrategies.get(shipping);
        if(strategy==null) throw new BusinessException("Geçerli bir kargo yöntemi seçiniz.");
        return strategy.calculate(subtotal);
    }

    private OrderRecord find(long id) { return orders.find(id).orElseThrow(()->new BusinessException("Sipariş bulunamadı.")); }
    private void assertOwnerOrAdmin(OrderRecord order,UserAccount actor) {
        if(!actor.role().isManagement()&&order.customerId()!=actor.id()) throw new AccessDeniedException("Bu siparişe erişim yetkiniz yok.");
    }
    private void applyTransition(OrderRecord order,OrderStatus target,UserAccount actor) {
        // Geçiş kararını servis değil mevcut state nesnesi verir.
        OrderStatus next=states.forStatus(order.status()).transitionTo(target);
        String paymentStatus=order.paymentStatus();
        if(next==OrderStatus.CANCELLED) paymentStatus=order.paymentMethod()==PaymentMethod.CARD?"İade edildi (simülasyon)":"Ödeme iptal edildi";
        if(next==OrderStatus.DELIVERED&&order.paymentMethod()==PaymentMethod.CASH_ON_DELIVERY) paymentStatus="Tahsil edildi (simülasyon)";
        if(orders.changeStatus(order.id(),order.status(),next,paymentStatus)!=1) throw new BusinessException("Sipariş başka bir işlemde değişti. Sayfayı yenileyiniz.");
        if(next==OrderStatus.CANCELLED) {
            // İkinci iptal state kontrolünden geçemez: stok yalnızca bir kez iade edilir.
            for(OrderItem item:orders.items(order.id())) catalog.restoreStock(item.productId(),item.quantity());
        }
        events.publish(new OrderEvent(order.id(),order.customerId(),actor.id(),order.status(),next));
    }
}
