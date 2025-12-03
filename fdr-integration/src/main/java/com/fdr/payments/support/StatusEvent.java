package com.fdr.payments.support;

public class StatusEvent {
  private final String endToEndId;
  private final String masterConfirmationId;
  private final boolean success;
  private final String errorMessage;

  public StatusEvent(String endToEndId, String masterConfirmationId, boolean success, String errorMessage) {
    this.endToEndId = endToEndId;
    this.masterConfirmationId = masterConfirmationId;
    this.success = success;
    this.errorMessage = errorMessage;
  }

  public String getEndToEndId() { return endToEndId; }
  public String getMasterConfirmationId() { return masterConfirmationId; }
  public boolean isSuccess() { return success; }
  public String getErrorMessage() { return errorMessage; }
}
