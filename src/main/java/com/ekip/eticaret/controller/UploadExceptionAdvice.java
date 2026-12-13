package com.ekip.eticaret.controller;

import jakarta.servlet.http.HttpServletResponse;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.MultipartException;

@ControllerAdvice
@Order(Ordered.HIGHEST_PRECEDENCE)
public class UploadExceptionAdvice {
    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public String tooLarge(HttpServletResponse response, Model model) {
        response.setStatus(413);
        model.addAttribute("errorTitle", "Fotoğraf dosyası çok büyük");
        model.addAttribute("errorMessage", "En fazla 5 MB boyutunda bir JPG veya PNG seçiniz. Ürün formuna dönüp daha küçük bir fotoğrafla tekrar deneyebilirsiniz.");
        return "error/general";
    }

    @ExceptionHandler(MultipartException.class)
    public String malformed(HttpServletResponse response, Model model) {
        response.setStatus(400);
        model.addAttribute("errorTitle", "Fotoğraf yüklenemedi");
        model.addAttribute("errorMessage", "Dosya yükleme isteği okunamadı. Ürün formuna dönüp bir JPG veya PNG fotoğrafını tekrar seçiniz.");
        return "error/general";
    }
}
