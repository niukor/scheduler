package com.fdr.payments.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;
import java.time.Instant;

public class RecurringPaymentRequest {
  @NotBlank
  private String debtorName;
  @NotBlank
  private String debtorIban;
  @NotBlank
  private String creditorName;
  @NotBlank
  private String creditorIban;
  @NotNull @Positive
  private BigDecimal amount;
  @NotBlank
  private String currency;
  @NotBlank
  private String cron;
  private Instant startAt;
  private Instant endAt;
  private String endToEndId;

  public String getDebtorName() { return debtorName; }
  public void setDebtorName(String debtorName) { this.debtorName = debtorName; }
  public String getDebtorIban() { return debtorIban; }
  public void setDebtorIban(String debtorIban) { this.debtorIban = debtorIban; }
  public String getCreditorName() { return creditorName; }
  public void setCreditorName(String creditorName) { this.creditorName = creditorName; }
  public String getCreditorIban() { return creditorIban; }
  public void setCreditorIban(String creditorIban) { this.creditorIban = creditorIban; }
  public BigDecimal getAmount() { return amount; }
  public void setAmount(BigDecimal amount) { this.amount = amount; }
  public String getCurrency() { return currency; }
  public void setCurrency(String currency) { this.currency = currency; }
  public String getCron() { return cron; }
  public void setCron(String cron) { this.cron = cron; }
  public Instant getStartAt() { return startAt; }
  public void setStartAt(Instant startAt) { this.startAt = startAt; }
  public Instant getEndAt() { return endAt; }
  public void setEndAt(Instant endAt) { this.endAt = endAt; }
  public String getEndToEndId() { return endToEndId; }
  public void setEndToEndId(String endToEndId) { this.endToEndId = endToEndId; }
}
