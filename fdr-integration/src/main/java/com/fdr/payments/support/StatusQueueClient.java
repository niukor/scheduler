package com.fdr.payments.support;

import java.util.function.Consumer;

public interface StatusQueueClient {
  void subscribe(Consumer<StatusEvent> consumer);
  void publish(StatusEvent event);
}
