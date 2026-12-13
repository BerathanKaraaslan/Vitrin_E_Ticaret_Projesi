package com.ekip.eticaret.service;

import com.ekip.eticaret.exception.BusinessException;
import com.ekip.eticaret.model.ProductImage;
import com.ekip.eticaret.repository.CatalogRepository;
import com.ekip.eticaret.repository.ProductImageRepository;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.MemoryCacheImageInputStream;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Locale;
import java.util.Optional;

@Service
public class ProductImageService {
    public static final int MAX_BYTES = 5 * 1024 * 1024;
    private static final int MAX_SIDE = 6000;
    private static final long MAX_PIXELS = 16_000_000L;
    private final ProductImageRepository images;
    private final CatalogRepository catalog;
    private final UserService users;

    public ProductImageService(ProductImageRepository images, CatalogRepository catalog, UserService users) {
        this.images = images; this.catalog = catalog; this.users = users;
    }

    /** Uzantı/MIME beyanı yerine gerçek görüntüyü okur, boyutlarını denetler ve yeniden kodlar. */
    public ProductImage prepare(MultipartFile upload) {
        if (upload == null || (upload.isEmpty() && (upload.getOriginalFilename() == null || upload.getOriginalFilename().isBlank()))) return null;
        if (upload.isEmpty()) throw new BusinessException("Seçilen fotoğraf boş. Geçerli bir JPG veya PNG seçiniz.");
        if (upload.getSize() > MAX_BYTES) throw new BusinessException("Fotoğraf en fazla 5 MB olabilir.");
        ImageReader reader = null;
        try (var input = upload.getInputStream()) {
            byte[] data = input.readNBytes(MAX_BYTES + 1);
            if (data.length > MAX_BYTES) throw new BusinessException("Fotoğraf en fazla 5 MB olabilir.");
            try (var stream = new MemoryCacheImageInputStream(new ByteArrayInputStream(data))) {
                var readers = ImageIO.getImageReaders(stream);
                if (!readers.hasNext()) throw invalidImage();
                reader = readers.next();
                String format = reader.getFormatName().toLowerCase(Locale.ROOT);
                boolean jpeg = format.equals("jpeg") || format.equals("jpg");
                if (!jpeg && !format.equals("png")) throw invalidImage();
                reader.setInput(stream, true, true);
                int width = reader.getWidth(0), height = reader.getHeight(0);
                if (width < 1 || height < 1 || width > MAX_SIDE || height > MAX_SIDE || (long) width * height > MAX_PIXELS)
                    throw new BusinessException("Fotoğrafın kenarları en fazla 6000 piksel, toplamı en fazla 16 megapiksel olabilir. Fotoğrafı küçültüp yeniden seçiniz.");
                BufferedImage source = reader.read(0);
                if (source == null) throw invalidImage();
                BufferedImage normalized = new BufferedImage(width, height,
                    jpeg ? BufferedImage.TYPE_INT_RGB : BufferedImage.TYPE_INT_ARGB);
                Graphics2D graphics = normalized.createGraphics();
                try {
                    if (jpeg) { graphics.setColor(Color.WHITE); graphics.fillRect(0, 0, width, height); }
                    graphics.drawImage(source, 0, 0, null);
                } finally { graphics.dispose(); source.flush(); }
                try (var output = new ByteArrayOutputStream()) {
                    if (!ImageIO.write(normalized, jpeg ? "jpeg" : "png", output)) throw invalidImage();
                    if (output.size() > MAX_BYTES) throw new BusinessException("Fotoğraf işlendikten sonra 5 MB sınırını aşıyor. Daha küçük bir fotoğraf seçiniz.");
                    return new ProductImage(jpeg ? "image/jpeg" : "image/png", jpeg ? "urun-fotografi.jpg" : "urun-fotografi.png",
                        output.toByteArray(), width, height);
                } finally { normalized.flush(); }
            }
        } catch (IOException | IllegalArgumentException exception) {
            throw invalidImage();
        } finally { if (reader != null) reader.dispose(); }
    }

    public Optional<ProductImage> visibleImage(long productId) {
        var product = catalog.product(productId);
        if (product.isEmpty() || (!product.get().active() && !users.isAdmin())) return Optional.empty();
        return images.find(productId);
    }

    public void save(long productId, ProductImage image) { users.requireAdmin(); images.save(productId, image); }
    public void remove(long productId) { users.requireAdmin(); images.delete(productId); }

    private BusinessException invalidImage() {
        return new BusinessException("Dosya geçerli bir JPG veya PNG fotoğrafı değil. Fotoğrafı kontrol edip yeniden seçiniz.");
    }
}
