package com.ekip.eticaret;

import com.ekip.eticaret.exception.BusinessException;
import com.ekip.eticaret.model.ProductImage;
import com.ekip.eticaret.repository.ProductImageRepository;
import com.ekip.eticaret.service.CatalogService;
import com.ekip.eticaret.service.ProductImageService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import javax.imageio.ImageIO;
import java.awt.Color;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.UUID;
import java.util.zip.CRC32;

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** Gerçek görüntü içeriği, kalıcı BLOB, erişim ve transaction sınırlarını sınar. */
@SpringBootTest(properties={
    "spring.datasource.url=jdbc:h2:mem:product_image_test;DB_CLOSE_DELAY=-1;LOCK_TIMEOUT=10000",
    "app.seed-demo=true"
})
@AutoConfigureMockMvc
@Transactional
class ProductImageTest {
    @Autowired MockMvc mvc;
    @Autowired JdbcTemplate jdbc;
    @Autowired CatalogService catalog;
    @Autowired ProductImageService photos;
    @MockitoSpyBean ProductImageRepository images;

    @AfterEach void clearAuthentication() { SecurityContextHolder.clearContext(); }

    private long category() { return jdbc.queryForObject("SELECT MIN(id) FROM categories", Long.class); }
    private void admin() {
        SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(
            "admin@demo.com", "", AuthorityUtils.createAuthorityList("ROLE_ADMIN")));
    }
    private MockMultipartFile photo(String format, Color color) throws Exception {
        BufferedImage image=new BufferedImage(32,24,BufferedImage.TYPE_INT_RGB);
        for(int y=0;y<24;y++) for(int x=0;x<32;x++) image.setRGB(x,y,color.getRGB());
        ByteArrayOutputStream out=new ByteArrayOutputStream();
        ImageIO.write(image,format,out);
        image.flush();
        return new MockMultipartFile("photo","resim."+format,"image/"+format,out.toByteArray());
    }
    private long create(boolean active) throws Exception {
        admin();
        return catalog.saveProduct(null,"Fotoğraf testi "+UUID.randomUUID(),"Fotoğraf açıklaması",category(),
            new BigDecimal("99.90"),5,active,"camera",photo("png",Color.RED),false);
    }

    @Test void multipartUploadStoresRealPhotoAndPublicEndpointReturnsCorrectBytes() throws Exception {
        String name="Yüklenen fotoğraf "+UUID.randomUUID();
        mvc.perform(multipart("/admin/products/save").file(photo("png",Color.GREEN))
            .param("name",name).param("description","Kaydedilen ürün")
            .param("categoryId",""+category()).param("price","149.90").param("stock","8")
            .param("active","true").param("icon","camera")
            .with(user("admin@demo.com").roles("ADMIN")).with(csrf()))
            .andExpect(status().is3xxRedirection()).andExpect(redirectedUrl("/admin/products"));
        long id=jdbc.queryForObject("SELECT id FROM products WHERE name=?",Long.class,name);
        ProductImage saved=images.find(id).orElseThrow();
        assertEquals("image/png",saved.contentType());
        assertEquals(32,saved.width()); assertEquals(24,saved.height());
        assertTrue(catalog.product(id).hasImage());
        BufferedImage decoded=ImageIO.read(new ByteArrayInputStream(saved.data()));
        assertEquals(Color.GREEN.getRGB(),decoded.getRGB(5,5));
        mvc.perform(get("/product-images/"+id)).andExpect(status().isOk())
            .andExpect(content().contentType("image/png"))
            .andExpect(content().bytes(saved.data()))
            .andExpect(header().string("Cache-Control","no-store"))
            .andExpect(header().string("X-Content-Type-Options","nosniff"));
        mvc.perform(get("/products/"+id)).andExpect(status().isOk())
            .andExpect(content().string(containsString("/product-images/"+id)));
    }

    @Test void superAdminCanUploadButCustomerAnonymousAndMissingCsrfCannot() throws Exception {
        var file=photo("jpeg",Color.BLUE);
        var request=multipart("/admin/products/save").file(file).param("name","Super fotoğraf")
            .param("description","").param("categoryId",""+category()).param("price","100")
            .param("stock","2").param("active","true");
        mvc.perform(request.with(user("superadmin@demo.com").roles("SUPER_ADMIN")).with(csrf()))
            .andExpect(status().is3xxRedirection()).andExpect(redirectedUrl("/admin/products"));
        mvc.perform(multipart("/admin/products/save").file(file).with(csrf()))
            .andExpect(status().is3xxRedirection()).andExpect(redirectedUrlPattern("**/login"));
        mvc.perform(multipart("/admin/products/save").file(file)
            .with(user("musteri@demo.com").roles("CUSTOMER")).with(csrf()))
            .andExpect(status().isForbidden());
        mvc.perform(multipart("/admin/products/save").file(file)
            .with(user("admin@demo.com").roles("ADMIN")))
            .andExpect(status().isForbidden());
    }

    @Test void spoofedImageIsRejectedAndExistingFieldsAndPhotoStayUnchanged() throws Exception {
        long id=create(true);
        byte[] original=images.find(id).orElseThrow().data();
        String originalName=catalog.product(id).name();
        var fake=new MockMultipartFile("photo","photo.png","image/png",
            "<svg xmlns='http://www.w3.org/2000/svg'><script>alert(1)</script></svg>".getBytes(StandardCharsets.UTF_8));
        mvc.perform(multipart("/admin/products/save").file(fake).param("id",""+id)
            .param("name","Kaydedilmemeli").param("description","Korunmalı")
            .param("categoryId",""+category()).param("price","11.11").param("stock","2")
            .param("active","true").with(user("admin@demo.com").roles("ADMIN")).with(csrf()))
            .andExpect(status().isOk()).andExpect(view().name("admin/product-form"))
            .andExpect(model().attributeExists("error"))
            .andExpect(content().string(containsString("Kaydedilmemeli")));
        assertEquals(originalName,catalog.product(id).name());
        assertArrayEquals(original,images.find(id).orElseThrow().data());
    }

    @Test void byteLimitEmptyFileAndImageDimensionsAreValidatedBeforeFullDecode() throws Exception {
        assertThrows(BusinessException.class,()->photos.prepare(new MockMultipartFile(
            "photo","big.png","image/png",new byte[ProductImageService.MAX_BYTES+1])));
        assertThrows(BusinessException.class,()->photos.prepare(new MockMultipartFile(
            "photo","empty.png","image/png",new byte[0])));
        assertNull(photos.prepare(new MockMultipartFile("photo","","application/octet-stream",new byte[0])));
        byte[] tooWide=pngWithDeclaredDimensions(6001,1);
        assertTrue(assertThrows(BusinessException.class,()->photos.prepare(new MockMultipartFile(
            "photo","wide.png","image/png",tooWide))).getMessage().contains("6000"));
        byte[] tooManyPixels=pngWithDeclaredDimensions(4001,4001);
        assertTrue(assertThrows(BusinessException.class,()->photos.prepare(new MockMultipartFile(
            "photo","huge.png","image/png",tooManyPixels))).getMessage().contains("16 megapiksel"));
        assertThrows(BusinessException.class,()->photos.prepare(new MockMultipartFile(
            "photo","corrupt.jpg","image/jpeg",new byte[]{(byte)0xff,(byte)0xd8,0,0})));
    }

    private byte[] pngWithDeclaredDimensions(int width,int height) throws Exception {
        byte[] data=photo("png",Color.RED).getBytes();
        ByteBuffer.wrap(data).putInt(16,width).putInt(20,height);
        CRC32 crc=new CRC32();crc.update(data,12,17);
        ByteBuffer.wrap(data).putInt(29,(int)crc.getValue());
        return data;
    }

    @Test void noNewUploadPreservesPhotoAndExplicitReplacementAndRemovalWork() throws Exception {
        long id=create(true);
        byte[] first=images.find(id).orElseThrow().data();
        catalog.saveProduct(id,"Adı değişti","Yeni açıklama",category(),new BigDecimal("120.00"),7,true,"camera");
        assertArrayEquals(first,images.find(id).orElseThrow().data());
        catalog.saveProduct(id,"Adı değişti","Yeni açıklama",category(),new BigDecimal("120.00"),7,true,"camera",
            photo("jpeg",Color.BLUE),false);
        ProductImage second=images.find(id).orElseThrow();
        assertEquals("image/jpeg",second.contentType());
        assertFalse(Arrays.equals(first,second.data()));
        assertThrows(BusinessException.class,()->catalog.saveProduct(id,"Çakışan seçim","",category(),
            new BigDecimal("120.00"),7,true,"camera",photo("png",Color.RED),true));
        assertArrayEquals(second.data(),images.find(id).orElseThrow().data());
        catalog.saveProduct(id,"Adı değişti","Yeni açıklama",category(),new BigDecimal("120.00"),7,true,"camera",null,true);
        assertTrue(images.find(id).isEmpty());
        assertFalse(catalog.product(id).hasImage());
        mvc.perform(get("/product-images/"+id)).andExpect(status().isNotFound());
    }

    @Test void inactivePhotoIsOnlyVisibleToManagementAndProductDeletionRemovesItsBlob() throws Exception {
        long id=create(false);
        SecurityContextHolder.clearContext();
        mvc.perform(get("/product-images/"+id)).andExpect(status().isNotFound());
        mvc.perform(get("/product-images/"+id).with(user("musteri@demo.com").roles("CUSTOMER")))
            .andExpect(status().isNotFound());
        mvc.perform(get("/product-images/"+id).with(user("admin@demo.com").roles("ADMIN")))
            .andExpect(status().isOk());
        mvc.perform(get("/product-images/"+id).with(user("superadmin@demo.com").roles("SUPER_ADMIN")))
            .andExpect(status().isOk());
        admin();catalog.deleteProduct(id);
        assertTrue(images.find(id).isEmpty());
    }

    @Test
    @Transactional(propagation=Propagation.NOT_SUPPORTED)
    void photoStorageFailureRollsBackTheWholeProductUpdate() throws Exception {
        long id=create(true);
        String originalName=catalog.product(id).name();
        byte[] originalPhoto=images.find(id).orElseThrow().data();
        doThrow(new IllegalStateException("Controlled image storage failure")).when(images).save(eq(id),any(ProductImage.class));
        try {
            assertThrows(IllegalStateException.class,()->catalog.saveProduct(id,"Geri alınmalı","Geri alınmalı",
                category(),new BigDecimal("1.00"),1,true,"gift",photo("jpeg",Color.BLUE),false));
            assertEquals(originalName,catalog.product(id).name());
            assertEquals(new BigDecimal("99.90"),catalog.product(id).price());
            assertArrayEquals(originalPhoto,images.find(id).orElseThrow().data());
        } finally {
            doCallRealMethod().when(images).save(eq(id),any(ProductImage.class));
            catalog.deleteProduct(id);
        }
    }
}
