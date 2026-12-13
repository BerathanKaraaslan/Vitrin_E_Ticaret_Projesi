package com.ekip.eticaret.pattern.state;

import com.ekip.eticaret.model.OrderStatus;
import org.springframework.stereotype.Component;
import java.util.List;

@Component
public class PreparingState extends OrderState {
    @Override public OrderStatus status() { return OrderStatus.PREPARING; }
    @Override public List<OrderStatus> allowedTransitions() { return List.of(OrderStatus.SHIPPED); }
    @Override protected OrderStatus ship() { return OrderStatus.SHIPPED; }
}
