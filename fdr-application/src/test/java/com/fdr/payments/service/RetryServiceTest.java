package com.fdr.payments.service;

import com.fdr.payments.model.PaymentDetails;
import com.fdr.payments.persistence.PaymentScheduleRepository;
import com.fdr.payments.spi.ExecutionLogger;
import com.fdr.payments.spi.PaymentMessageGenerator;
import com.fdr.payments.spi.PaymentSubmissionClient;
import com.fdr.payments.support.StatusEvent;
import org.junit.jupiter.api.Test;

import static org.mockito.Mockito.*;

public class RetryServiceTest {
  @Test
  void retriesUpToMaxAttemptsOnFailure() {
    PaymentScheduleRepository repo = mock(PaymentScheduleRepository.class);
    PaymentMessageGenerator gen = mock(PaymentMessageGenerator.class);
    PaymentSubmissionClient client = mock(PaymentSubmissionClient.class);
    ExecutionLogger logger = mock(ExecutionLogger.class);
    RetryService service = new RetryService(repo, gen, client, logger, 2);

    PaymentDetails details = new PaymentDetails();
    details.setDebtorName("A");
    details.setDebtorIban("DE1");
    details.setCreditorName("B");
    details.setCreditorIban("DE2");
    when(repo.findDetailsByEndToEndId("E2E-1")).thenReturn(details);
    when(repo.findJobIdByEndToEndId("E2E-1")).thenReturn("job-1");
    when(gen.generate(details)).thenReturn("<xml/>");
    doThrow(new RuntimeException("fail")).doNothing().when(client).submitPain001("<xml/>");

    service.handle(new StatusEvent("E2E-1", "", false, "downstream_failed"));
    verify(client, times(2)).submitPain001("<xml/>");
  }

  @Test
  void stopsAfterFirstSuccessfulRetry() {
    PaymentScheduleRepository repo = mock(PaymentScheduleRepository.class);
    PaymentMessageGenerator gen = mock(PaymentMessageGenerator.class);
    PaymentSubmissionClient client = mock(PaymentSubmissionClient.class);
    ExecutionLogger logger = mock(ExecutionLogger.class);
    RetryService service = new RetryService(repo, gen, client, logger, 5);

    PaymentDetails details = new PaymentDetails();
    details.setDebtorName("A");
    details.setDebtorIban("DE1");
    details.setCreditorName("B");
    details.setCreditorIban("DE2");
    when(repo.findDetailsByEndToEndId("E2E-SUCC-1")).thenReturn(details);
    when(repo.findJobIdByEndToEndId("E2E-SUCC-1")).thenReturn("job-1");
    when(gen.generate(details)).thenReturn("<xml/>");

    service.handle(new StatusEvent("E2E-SUCC-1", "", false, "downstream_failed"));
    verify(client, times(1)).submitPain001("<xml/>");
  }
}
