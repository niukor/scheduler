package com.fdr.payments.service;

import com.fdr.payments.model.PaymentDetails;
import com.fdr.payments.persistence.PaymentScheduleRepository;
import com.fdr.payments.spi.ExecutionLogger;
import com.fdr.payments.spi.PaymentMessageGenerator;
import com.fdr.payments.spi.PaymentSubmissionClient;
import com.fdr.payments.support.StatusEvent;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.UUID;

@Service
public class RetryService {
  private final PaymentScheduleRepository scheduleRepository;
  private final PaymentMessageGenerator messageGenerator;
  private final PaymentSubmissionClient submissionClient;
  private final ExecutionLogger logger;
  private final int maxAttempts;

  public RetryService(PaymentScheduleRepository scheduleRepository,
                      PaymentMessageGenerator messageGenerator,
                      PaymentSubmissionClient submissionClient,
                      ExecutionLogger logger,
                      @Value("${retry.max-attempts:3}") int maxAttempts) {
    this.scheduleRepository = scheduleRepository;
    this.messageGenerator = messageGenerator;
    this.submissionClient = submissionClient;
    this.logger = logger;
    this.maxAttempts = maxAttempts;
  }

  public void handle(StatusEvent event) {
    if (event.isSuccess()) return;
    PaymentDetails details = scheduleRepository.findDetailsByEndToEndId(event.getEndToEndId());
    String jobId = scheduleRepository.findJobIdByEndToEndId(event.getEndToEndId());
    if (details == null) return;
    String xml = messageGenerator.generate(details);
    for (int attempt = 1; attempt <= maxAttempts; attempt++) {
      String execId = UUID.randomUUID().toString();
      logger.start(execId, jobId, jobId + "-retry", Instant.now());
      try {
        submissionClient.submitPain001(xml);
        logger.success(execId, Instant.now());
        break;
      } catch (Exception e) {
        logger.fail(execId, Instant.now(), e.getMessage());
        if (attempt == maxAttempts) {
          break;
        }
      }
    }
  }
}
