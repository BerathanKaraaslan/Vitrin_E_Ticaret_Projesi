package com.ekip.eticaret.service;

import com.ekip.eticaret.exception.BusinessException;
import com.ekip.eticaret.model.CartItem;
import com.ekip.eticaret.model.Product;
import com.ekip.eticaret.model.UserAccount;
import com.ekip.eticaret.repository.CartRepository;
import com.ekip.eticaret.repository.CatalogRepository;
import com.ekip.eticaret.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.util.List;

@Service
public class CartService {
    private final CartRepository carts;
    private final CatalogRepository catalog;
    private final UserRepository userRepository;
    private final UserService users;
    public CartService(CartRepository carts,CatalogRepository catalog,UserRepository userRepository,UserService users) {
        this.carts=carts; this.catalog=catalog; this.userRepository=userRepository; this.users=users;
    }
    public List<CartItem> items() { return carts.items(users.requireCustomer().id()); }
    public BigDecimal subtotal() {
        return items().stream().map(CartItem::lineTotal).reduce(new BigDecimal("0.00"),BigDecimal::add);
    }
    @Transactional
    public void add(long productId,int quantity) {
        UserAccount user=users.requireCustomer();
        Checks.quantity(quantity);
        userRepository.lock(user.id());
        catalog.lockProduct(productId);
        int total=carts.quantity(user.id(),productId)+quantity;
        checkAvailable(productId,total);
        carts.setQuantity(user.id(),productId,total);
    }
    @Transactional
    public void update(long productId,int quantity) {
        UserAccount user=users.requireCustomer();
        userRepository.lock(user.id());
        catalog.lockProduct(productId);
        if(carts.quantity(user.id(),productId)==0) throw new BusinessException("Ürün sepetinizde bulunmuyor.");
        checkAvailable(productId,quantity);
        carts.setQuantity(user.id(),productId,quantity);
    }
    @Transactional
    public void remove(long productId) {
        UserAccount user=users.requireCustomer();
        userRepository.lock(user.id());
        carts.remove(user.id(),productId);
    }
    private void checkAvailable(long productId,int quantity) {
        Checks.quantity(quantity);
        Product product=catalog.product(productId).orElseThrow(()->new BusinessException("Ürün bulunamadı."));
        if(!product.active()) throw new BusinessException("Bu ürün şu anda satışta değil.");
        if(quantity>product.stock()) throw new BusinessException("Yeterli stok yok. Mevcut stok: "+product.stock()+".");
    }
}
