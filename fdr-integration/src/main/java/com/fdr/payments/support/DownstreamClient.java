package com.fdr.payments.support;

import com.fdr.payments.spi.PaymentSubmissionClient;
import org.springframework.stereotype.Component;

@Component
public class DownstreamClient implements PaymentSubmissionClient {
  private final DownstreamApi api;

  public DownstreamClient(DownstreamApi api) {
    this.api = api;
  }

  @Override
  public void submitPain001(String xml) {
    try {
      api.submitPain001(xml);
    } catch (Exception e) {
      System.out.println("Downstream submission failed: " + e.getMessage());
    }
  }
}
