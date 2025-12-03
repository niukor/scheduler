package com.fdr.payments.persistence;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import java.time.Instant;

@Repository
public class DownstreamStatusRepository {
  private final JdbcTemplate jdbcTemplate;

  public DownstreamStatusRepository(JdbcTemplate jdbcTemplate) {
    this.jdbcTemplate = jdbcTemplate;
  }

  public void save(String endToEndId,
                   String masterConfirmationId,
                   String status,
                   String errorMessage,
                   String jobId) {
    String sql = "INSERT INTO downstream_status (id, end_to_end_id, master_confirmation_id, status, error_message, job_id, received_at, created_at, updated_at) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
    Instant now = Instant.now();
    String id = java.util.UUID.randomUUID().toString();
    jdbcTemplate.update(sql, id, endToEndId, masterConfirmationId, status, errorMessage, jobId, now, now, now);
  }
}
