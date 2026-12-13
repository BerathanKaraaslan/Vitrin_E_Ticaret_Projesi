package com.ekip.eticaret.pattern.state;

import com.ekip.eticaret.model.OrderStatus;
import org.springframework.stereotype.Component;
import java.util.List;

@Component
public class ApprovedState extends OrderState {
    @Override public OrderStatus status() { return OrderStatus.APPROVED; }
    @Override public List<OrderStatus> allowedTransitions() { return List.of(OrderStatus.PREPARING, OrderStatus.CANCELLED); }
    @Override protected OrderStatus prepare() { return OrderStatus.PREPARING; }
    @Override protected OrderStatus cancel() { return OrderStatus.CANCELLED; }
}
