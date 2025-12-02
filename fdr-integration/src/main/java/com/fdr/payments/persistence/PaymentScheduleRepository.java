package com.fdr.payments.persistence;

import com.fdr.payments.model.PaymentDetails;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;

@Repository
public class PaymentScheduleRepository {
  private final JdbcTemplate jdbcTemplate;

  public PaymentScheduleRepository(JdbcTemplate jdbcTemplate) {
    this.jdbcTemplate = jdbcTemplate;
  }

  public void saveOneOff(String id,
                         String jobId,
                         String triggerId,
                         PaymentDetails details,
                         Instant executeAt,
                         String headers,
                         String payload) {
    String sql = "INSERT INTO payment_schedule (id, type, job_id, trigger_id, debtor_name, debtor_iban, creditor_name, creditor_iban, amount, currency, end_to_end_id, execute_at, cron, start_at, end_at, request_headers, request_payload, status, created_at, updated_at) " +
                 "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
    jdbcTemplate.update(sql,
      id,
      "ONE_OFF",
      jobId,
      triggerId,
      details.getDebtorName(),
      details.getDebtorIban(),
      details.getCreditorName(),
      details.getCreditorIban(),
      toScale(details.getAmount()),
      details.getCurrency(),
      details.getEndToEndId(),
      executeAt,
      null,
      null,
      null,
      headers,
      payload,
      "SCHEDULED",
      Instant.now(),
      Instant.now()
    );
  }

  public void saveRecurring(String id,
                            String jobId,
                            String triggerId,
                            PaymentDetails details,
                            String cron,
                            Instant startAt,
                            Instant endAt,
                            String headers,
                            String payload) {
    String sql = "INSERT INTO payment_schedule (id, type, job_id, trigger_id, debtor_name, debtor_iban, creditor_name, creditor_iban, amount, currency, end_to_end_id, execute_at, cron, start_at, end_at, request_headers, request_payload, status, created_at, updated_at) " +
                 "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
    jdbcTemplate.update(sql,
      id,
      "RECURRING",
      jobId,
      triggerId,
      details.getDebtorName(),
      details.getDebtorIban(),
      details.getCreditorName(),
      details.getCreditorIban(),
      toScale(details.getAmount()),
      details.getCurrency(),
      details.getEndToEndId(),
      null,
      cron,
      startAt,
      endAt,
      headers,
      payload,
      "SCHEDULED",
      Instant.now(),
      Instant.now()
    );
  }

  private BigDecimal toScale(BigDecimal v) {
    return v == null ? null : v.setScale(2, RoundingMode.HALF_UP);
  }
}
