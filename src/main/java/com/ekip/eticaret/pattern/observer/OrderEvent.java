package com.ekip.eticaret.pattern.observer;

import com.ekip.eticaret.model.OrderStatus;

public record OrderEvent(long orderId,long customerId,long actorId,OrderStatus previousStatus,OrderStatus newStatus) { }
