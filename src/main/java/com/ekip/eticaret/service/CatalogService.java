package com.ekip.eticaret.service;

import com.ekip.eticaret.exception.BusinessException;
import com.ekip.eticaret.model.Category;
import com.ekip.eticaret.model.Product;
import com.ekip.eticaret.repository.CatalogRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import java.math.BigDecimal;
import java.util.List;

@Service
public class CatalogService {
    private final CatalogRepository catalog;
    private final UserService users;
    private final ProductImageService images;
    public CatalogService(CatalogRepository catalog,UserService users,ProductImageService images) {
        this.catalog=catalog; this.users=users; this.images=images;
    }
    public List<Category> categories() { return catalog.categories(); }
    public List<Category> storefrontCategories() { return catalog.storefrontCategories(); }
    public List<Product> products(String query,Long categoryId,BigDecimal minPrice,BigDecimal maxPrice,boolean includeInactive) {
        if(includeInactive) users.requireAdmin();
        String search=Checks.text(query,0,160,"Arama");
        if((minPrice!=null&&minPrice.signum()<0)||(maxPrice!=null&&maxPrice.signum()<0)) throw new BusinessException("Fiyat filtresi negatif olamaz.");
        if(minPrice!=null&&maxPrice!=null&&minPrice.compareTo(maxPrice)>0) throw new BusinessException("En düşük fiyat en yüksek fiyattan büyük olamaz.");
        return catalog.products(search,categoryId,minPrice,maxPrice,includeInactive);
    }
    public Product product(long id) {
        Product product=catalog.product(id).orElseThrow(()->new BusinessException("Ürün bulunamadı."));
        if(!product.active()&&!users.isAdmin()) throw new BusinessException("Bu ürün şu anda satışta değil.");
        return product;
    }
    @Transactional
    public void saveProduct(Long id,String name,String description,long categoryId,BigDecimal price,int stock,boolean active,String icon) {
        saveProduct(id,name,description,categoryId,price,stock,active,icon,null,false);
    }
    /** Ürün alanları ile fotoğraf kaydı aynı veritabanı işlemi olarak kaydedilir. */
    @Transactional
    public long saveProduct(Long id,String name,String description,long categoryId,BigDecimal price,int stock,
                            boolean active,String icon,MultipartFile photo,boolean removePhoto) {
        users.requireAdmin();
        String cleanName=Checks.text(name,2,160,"Ürün adı");
        String cleanDescription=Checks.text(description,0,3000,"Açıklama");
        BigDecimal cleanPrice=Checks.price(price);
        if(stock<0||stock>1000000) throw new BusinessException("Stok 0–1.000.000 arasında olmalıdır.");
        String cleanIcon=Checks.text(icon==null||icon.isBlank()?"📦":icon,1,40,"Ürün simgesi");
        var preparedImage=images.prepare(photo);
        if(preparedImage!=null&&removePhoto) throw new BusinessException("Yeni fotoğraf yükleme veya mevcut fotoğrafı kaldırma işlemlerinden birini seçiniz.");
        catalog.lockCategory(categoryId);
        if(catalog.category(categoryId).isEmpty()) throw new BusinessException("Geçerli bir kategori seçiniz.");
        if(id!=null) {
            catalog.lockProduct(id);
            if(catalog.product(id).isEmpty()) throw new BusinessException("Güncellenecek ürün bulunamadı.");
        }
        long productId=catalog.saveProduct(id,cleanName,cleanDescription,categoryId,cleanPrice,stock,active,cleanIcon);
        if(preparedImage!=null) images.save(productId,preparedImage);
        else if(removePhoto) images.remove(productId);
        return productId;
    }
    @Transactional
    public void deleteProduct(long id) {
        users.requireAdmin();
        catalog.lockProduct(id);
        if(catalog.product(id).isEmpty()) throw new BusinessException("Silinecek ürün bulunamadı.");
        if(catalog.productHasOrders(id)) throw new BusinessException("Sipariş geçmişinde bulunan ürün silinemez. Ürünü düzenleyip pasif yapabilirsiniz.");
        try { catalog.deleteProduct(id); }
        catch(DataIntegrityViolationException ex) { throw new BusinessException("Ürün ilişkili kayıtlarda kullanılıyor; silmek yerine pasif yapınız."); }
    }
    @Transactional
    public void saveCategory(Long id,String name,String description) {
        users.requireAdmin();
        String cleanName=Checks.text(name,2,100,"Kategori adı");
        String cleanDescription=Checks.text(description,0,1000,"Açıklama");
        if(id!=null) {
            catalog.lockCategory(id);
            if(catalog.category(id).isEmpty()) throw new BusinessException("Kategori bulunamadı.");
        }
        if(catalog.categoryNameExists(cleanName,id)) throw new BusinessException("Bu kategori adı zaten kullanılıyor.");
        try { catalog.saveCategory(id,cleanName,cleanDescription); }
        catch(DataIntegrityViolationException ex) { throw new BusinessException("Bu kategori adı zaten kullanılıyor."); }
    }
    @Transactional
    public void deleteCategory(long id) {
        users.requireAdmin();
        catalog.lockCategory(id);
        if(catalog.category(id).isEmpty()) throw new BusinessException("Kategori bulunamadı.");
        if(catalog.categoryHasProducts(id)) throw new BusinessException("Bu kategoride ürün bulunuyor. Önce ürünleri başka kategoriye taşıyınız veya siliniz.");
        try { catalog.deleteCategory(id); }
        catch(DataIntegrityViolationException ex) { throw new BusinessException("Ürün bulunan kategori silinemez."); }
    }
}
