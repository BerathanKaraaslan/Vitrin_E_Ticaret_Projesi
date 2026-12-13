package com.ekip.eticaret.pattern.payment;

import com.ekip.eticaret.exception.BusinessException;
import java.util.UUID;

/** TEMPLATE METHOD: doğrula -> yönteme özgü işlem -> ortak makbuz. */
public abstract class PaymentProcessor {
    public final PaymentResult pay(PaymentRequest request) {
        if(request==null||request.amount()==null||request.amount().signum()<=0)
            throw new BusinessException("Ödeme tutarı sıfırdan büyük olmalıdır.");
        String status=executePayment(request);
        return new PaymentResult(status,"DEMO-"+UUID.randomUUID());
    }
    protected abstract String executePayment(PaymentRequest request);
}
