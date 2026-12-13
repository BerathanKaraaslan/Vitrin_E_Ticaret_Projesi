package com.ekip.eticaret.controller;

import com.ekip.eticaret.service.ProductImageService;
import org.springframework.http.CacheControl;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ProductImageController {
    private final ProductImageService images;
    public ProductImageController(ProductImageService images) { this.images = images; }

    @GetMapping("/product-images/{productId}")
    public ResponseEntity<byte[]> image(@PathVariable long productId) {
        return images.visibleImage(productId).map(image -> ResponseEntity.ok()
            .contentType(MediaType.parseMediaType(image.contentType()))
            .contentLength(image.data().length)
            .cacheControl(CacheControl.noStore())
            .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.inline().filename(image.fileName()).build().toString())
            .header("X-Content-Type-Options", "nosniff")
            .body(image.data())).orElseGet(() -> ResponseEntity.notFound().build());
    }
}
