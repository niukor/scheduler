package com.fdr.payments.spi;

import java.time.Instant;

public interface ExecutionLogger {
  void start(String id, String jobId, String triggerId, Instant startTime);
  void success(String id, Instant endTime);
  void fail(String id, Instant endTime, String errorMessage);
}
