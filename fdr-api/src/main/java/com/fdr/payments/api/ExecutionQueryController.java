package com.fdr.payments.api;

import com.fdr.payments.persistence.ExecutionLogRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/executions")
public class ExecutionQueryController {
  private final ExecutionLogRepository repo;

  public ExecutionQueryController(ExecutionLogRepository repo) {
    this.repo = repo;
  }

  @GetMapping
  public ResponseEntity<List<Map<String, Object>>> latest(@RequestParam(name = "limit", defaultValue = "10") int limit) {
    return ResponseEntity.ok(repo.latest(limit));
  }
}
