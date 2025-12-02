package com.fdr.payments.api;

import com.fdr.payments.service.PaymentSchedulerService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/jobs")
public class JobManagementController {
  private final PaymentSchedulerService schedulerService;

  public JobManagementController(PaymentSchedulerService schedulerService) {
    this.schedulerService = schedulerService;
  }

  @PostMapping("/{id}/pause")
  public ResponseEntity<Void> pause(@PathVariable String id) {
    boolean ok = schedulerService.pauseJob(id);
    return ok ? ResponseEntity.ok().build() : ResponseEntity.notFound().build();
  }

  @PostMapping("/{id}/resume")
  public ResponseEntity<Void> resume(@PathVariable String id) {
    boolean ok = schedulerService.resumeJob(id);
    return ok ? ResponseEntity.ok().build() : ResponseEntity.notFound().build();
  }

  @DeleteMapping("/{id}")
  public ResponseEntity<Void> delete(@PathVariable String id) {
    boolean ok = schedulerService.deleteJob(id);
    return ok ? ResponseEntity.ok().build() : ResponseEntity.notFound().build();
  }
}
