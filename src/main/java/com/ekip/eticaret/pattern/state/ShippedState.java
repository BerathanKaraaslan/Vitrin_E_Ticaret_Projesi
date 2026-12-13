package com.ekip.eticaret.pattern.state;

import com.ekip.eticaret.model.OrderStatus;
import org.springframework.stereotype.Component;
import java.util.List;

@Component
public class ShippedState extends OrderState {
    @Override public OrderStatus status() { return OrderStatus.SHIPPED; }
    @Override public List<OrderStatus> allowedTransitions() { return List.of(OrderStatus.DELIVERED); }
    @Override protected OrderStatus deliver() { return OrderStatus.DELIVERED; }
}
