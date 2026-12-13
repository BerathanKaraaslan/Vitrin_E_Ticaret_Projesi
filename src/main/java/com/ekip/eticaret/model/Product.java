package com.ekip.eticaret.model;

import java.math.BigDecimal;

public record Product(long id, long categoryId, String categoryName, String name,
                      String description, BigDecimal price, int stock, boolean active, String icon,
                      boolean hasImage) {
    public Product(long id, long categoryId, String categoryName, String name,
                   String description, BigDecimal price, int stock, boolean active, String icon) {
        this(id, categoryId, categoryName, name, description, price, stock, active, icon, false);
    }
}
