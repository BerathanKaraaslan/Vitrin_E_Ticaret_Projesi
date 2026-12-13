package com.ekip.eticaret.pattern.state;

import com.ekip.eticaret.model.OrderStatus;
import org.springframework.stereotype.Component;
import java.util.List;

@Component
public class CancelledState extends OrderState {
    @Override public OrderStatus status() { return OrderStatus.CANCELLED; }
    @Override public List<OrderStatus> allowedTransitions() { return List.of(); }

}
