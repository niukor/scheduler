package com.fdr.payments.api;

import com.fdr.payments.persistence.DownstreamStatusRepository;
import com.fdr.payments.persistence.PaymentScheduleRepository;
import com.fdr.payments.support.StatusEvent;
import com.fdr.payments.support.StatusQueueClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.Map;

@RestController
@RequestMapping("/downstream/status")
public class DownstreamStatusController {
  private final StatusQueueClient client;
  private final DownstreamStatusRepository statusRepository;
  private final PaymentScheduleRepository scheduleRepository;

  public DownstreamStatusController(StatusQueueClient client,
                                    DownstreamStatusRepository statusRepository,
                                    PaymentScheduleRepository scheduleRepository) {
    this.client = client;
    this.statusRepository = statusRepository;
    this.scheduleRepository = scheduleRepository;
  }

  @PostMapping
  public ResponseEntity<Void> publish(@RequestBody Map<String, Object> body) {
    String e2e = String.valueOf(body.get("endToEndId"));
    String mci = String.valueOf(body.getOrDefault("masterConfirmationId", ""));
    String status = String.valueOf(body.get("status"));
    boolean success = "SUCCESS".equalsIgnoreCase(status);
    String error = success ? null : String.valueOf(body.getOrDefault("error", ""));
    String jobId = scheduleRepository.findJobIdByEndToEndId(e2e);
    statusRepository.save(e2e, mci, status, error, jobId);
    client.publish(new StatusEvent(e2e, mci, success, error));
    return ResponseEntity.accepted().build();
  }
}
