package com.fdr.payments.service;

import com.fdr.payments.support.StatusQueueClient;
import org.springframework.stereotype.Component;

@Component
public class StatusSubscriptionBootstrap {
  public StatusSubscriptionBootstrap(StatusQueueClient client, RetryService retryService) {
    client.subscribe(retryService::handle);
  }
}
