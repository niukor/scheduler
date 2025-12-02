package com.fdr.payments.spi;

import com.fdr.payments.model.PaymentDetails;

public interface PaymentMessageGenerator {
  String generate(PaymentDetails details);
}
