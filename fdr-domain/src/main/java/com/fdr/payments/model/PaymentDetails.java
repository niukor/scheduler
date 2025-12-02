package com.fdr.payments.model;

import java.io.Serializable;
import java.math.BigDecimal;

public class PaymentDetails implements Serializable {
  private String debtorName;
  private String debtorIban;
  private String creditorName;
  private String creditorIban;
  private BigDecimal amount;
  private String currency;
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
  public String getEndToEndId() { return endToEndId; }
  public void setEndToEndId(String endToEndId) { this.endToEndId = endToEndId; }
}
