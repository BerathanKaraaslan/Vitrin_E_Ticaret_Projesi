package com.ekip.eticaret.pattern.state;

import com.ekip.eticaret.model.OrderStatus;
import org.springframework.stereotype.Component;
import java.util.List;

@Component
public class CreatedState extends OrderState {
    @Override public OrderStatus status() { return OrderStatus.CREATED; }
    @Override public List<OrderStatus> allowedTransitions() { return List.of(OrderStatus.APPROVED, OrderStatus.CANCELLED); }
    @Override protected OrderStatus approve() { return OrderStatus.APPROVED; }
    @Override protected OrderStatus cancel() { return OrderStatus.CANCELLED; }
}
