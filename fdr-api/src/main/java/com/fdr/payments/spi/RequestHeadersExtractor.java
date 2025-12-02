package com.fdr.payments.spi;

import jakarta.servlet.http.HttpServletRequest;

public interface RequestHeadersExtractor {
  String extract(HttpServletRequest request);
}
