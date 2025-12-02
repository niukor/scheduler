package com.fdr.payments.api;

import com.fdr.payments.model.PaymentRequest;
import com.fdr.payments.model.RecurringPaymentRequest;
import com.fdr.payments.service.PaymentSchedulerService;
import com.fdr.payments.spi.RequestHeadersExtractor;
import com.fdr.payments.spi.RequestPayloadProvider;
import jakarta.validation.Valid;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/payments")
public class PaymentScheduleController {
  private final PaymentSchedulerService schedulerService;

  private final RequestHeadersExtractor headersExtractor;
  private final RequestPayloadProvider payloadProvider;

  public PaymentScheduleController(PaymentSchedulerService schedulerService,
                                   RequestHeadersExtractor headersExtractor,
                                   RequestPayloadProvider payloadProvider) {
    this.schedulerService = schedulerService;
    this.headersExtractor = headersExtractor;
    this.payloadProvider = payloadProvider;
  }

  @PostMapping("/schedule")
  public ResponseEntity<String> schedule(@Valid @RequestBody PaymentRequest request, HttpServletRequest httpRequest) throws Exception {
    String headers = headersExtractor.extract(httpRequest);
    String payload = payloadProvider.getPayload(httpRequest, request);
    String jobId = schedulerService.scheduleOneOff(request, headers, payload);
    return ResponseEntity.ok(jobId);
  }

  @PostMapping("/recurring")
  public ResponseEntity<String> recurring(@Valid @RequestBody RecurringPaymentRequest request, HttpServletRequest httpRequest) throws Exception {
    String headers = headersExtractor.extract(httpRequest);
    String payload = payloadProvider.getPayload(httpRequest, request);
    String jobId = schedulerService.scheduleRecurring(request, headers, payload);
    return ResponseEntity.ok(jobId);
  }
}
