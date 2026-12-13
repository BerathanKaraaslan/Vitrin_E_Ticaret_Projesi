package com.ekip.eticaret.model;

import java.time.LocalDateTime;

public record OrderHistory(long id, long orderId, String previousStatus, String newStatus,
                           String actorName, LocalDateTime createdAt) { }
