package com.fdr.payments.persistence;

import com.fdr.payments.spi.ExecutionLogger;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.time.Instant;

@Repository
public class ExecutionLogRepository implements ExecutionLogger {
  private final JdbcTemplate jdbcTemplate;

  public ExecutionLogRepository(JdbcTemplate jdbcTemplate) {
    this.jdbcTemplate = jdbcTemplate;
  }

  @Override
  public void start(String id, String jobId, String triggerId, Instant startTime) {
    String sql = "INSERT INTO payment_execution (id, job_id, trigger_id, start_time, end_time, status, error_message, created_at, updated_at) " +
                 "VALUES (?, ?, ?, ?, NULL, ?, NULL, ?, ?)";
    Instant now = Instant.now();
    jdbcTemplate.update(sql, id, jobId, triggerId, startTime, "RUNNING", now, now);
  }

  @Override
  public void success(String id, Instant endTime) {
    String sql = "UPDATE payment_execution SET end_time = ?, status = ?, updated_at = ? WHERE id = ?";
    jdbcTemplate.update(sql, endTime, "SUCCESS", Instant.now(), id);
  }

  @Override
  public void fail(String id, Instant endTime, String errorMessage) {
    String sql = "UPDATE payment_execution SET end_time = ?, status = ?, error_message = ?, updated_at = ? WHERE id = ?";
    jdbcTemplate.update(sql, endTime, "FAILED", errorMessage, Instant.now(), id);
  }

  public java.util.List<java.util.Map<String, Object>> latest(int limit) {
    String sql = "SELECT id, job_id, trigger_id, status, error_message, created_at, updated_at FROM payment_execution ORDER BY created_at DESC LIMIT ?";
    return jdbcTemplate.queryForList(sql, limit);
  }
}
