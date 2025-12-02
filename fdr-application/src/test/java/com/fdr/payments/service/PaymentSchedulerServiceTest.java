package com.fdr.payments.service;

import com.fdr.payments.model.PaymentRequest;
import com.fdr.payments.model.RecurringPaymentRequest;
import com.fdr.payments.persistence.PaymentScheduleRepository;
import com.fdr.payments.spi.PaymentSubmissionClient;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentMatchers;
import org.quartz.Scheduler;
import org.quartz.SchedulerContext;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class PaymentSchedulerServiceTest {
  private Scheduler scheduler;
  private PaymentSubmissionClient client;
  private PaymentScheduleRepository repo;
  private PaymentSchedulerService service;

  @BeforeEach
  void setup() throws Exception {
    scheduler = mock(Scheduler.class);
    client = mock(PaymentSubmissionClient.class);
    repo = mock(PaymentScheduleRepository.class);
    service = new PaymentSchedulerService(scheduler, client, repo);
    when(scheduler.getContext()).thenReturn(new SchedulerContext());
    when(scheduler.scheduleJob(ArgumentMatchers.any(), ArgumentMatchers.any())).thenReturn(new Date());
  }

  @Test
  void scheduleOneOffSavesHeadersAndPayload() {
    PaymentRequest req = new PaymentRequest();
    req.setDebtorName("Alice");
    req.setDebtorIban("DE001");
    req.setCreditorName("Bob");
    req.setCreditorIban("DE002");
    req.setAmount(new BigDecimal("10.00"));
    req.setCurrency("EUR");
    Instant when = Instant.now().plusSeconds(600);
    req.setExecuteAt(when);
    String jobId = service.scheduleOneOff(req, "H", "P");
    assertNotNull(jobId);
    verify(repo).saveOneOff(anyString(), anyString(), anyString(), any(), eq(when), eq("H"), eq("P"));
  }

  @Test
  void scheduleRecurringSavesHeadersAndPayload() {
    RecurringPaymentRequest req = new RecurringPaymentRequest();
    req.setDebtorName("Alice");
    req.setDebtorIban("DE001");
    req.setCreditorName("Bob");
    req.setCreditorIban("DE002");
    req.setAmount(new BigDecimal("10.00"));
    req.setCurrency("EUR");
    req.setCron("0/10 * * * * ?");
    req.setStartAt(Instant.now().plusSeconds(300));
    String jobId = service.scheduleRecurring(req, "H2", "P2");
    assertNotNull(jobId);
    verify(repo).saveRecurring(anyString(), anyString(), anyString(), any(), eq("0/10 * * * * ?"), eq(req.getStartAt()), eq(req.getEndAt()), eq("H2"), eq("P2"));
  }
}
