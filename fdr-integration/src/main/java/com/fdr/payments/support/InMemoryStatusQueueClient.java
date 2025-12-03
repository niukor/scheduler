package com.fdr.payments.support;

import org.springframework.stereotype.Component;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

@Component
public class InMemoryStatusQueueClient implements StatusQueueClient {
  private final List<Consumer<StatusEvent>> consumers = new ArrayList<>();

  @Override
  public synchronized void subscribe(Consumer<StatusEvent> consumer) {
    consumers.add(consumer);
  }

  @Override
  public void publish(StatusEvent event) {
    List<Consumer<StatusEvent>> snapshot;
    synchronized (this) { snapshot = new ArrayList<>(consumers); }
    for (Consumer<StatusEvent> c : snapshot) {
      try { c.accept(event); } catch (Exception ignored) {}
    }
  }
}
