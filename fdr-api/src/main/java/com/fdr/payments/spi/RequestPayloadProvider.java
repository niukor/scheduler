package com.fdr.payments.spi;

import jakarta.servlet.http.HttpServletRequest;

public interface RequestPayloadProvider {
  String getPayload(HttpServletRequest request, Object dto);
}
