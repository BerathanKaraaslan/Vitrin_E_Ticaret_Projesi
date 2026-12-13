package com.ekip.eticaret.model;

import java.time.LocalDateTime;

public record Notification(long id, long userId, long orderId, String message,
                           LocalDateTime createdAt, boolean read) { }
