package com.fdr.payments.api.support;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fdr.payments.spi.RequestHeadersExtractor;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Component;
import java.util.Enumeration;
import java.util.LinkedHashMap;
import java.util.Map;

@Component
public class DefaultRequestHeadersExtractor implements RequestHeadersExtractor {
  private final ObjectMapper objectMapper;

  public DefaultRequestHeadersExtractor(ObjectMapper objectMapper) {
    this.objectMapper = objectMapper;
  }

  @Override
  public String extract(HttpServletRequest request) {
    try {
      Map<String, String> map = new LinkedHashMap<>();
      Enumeration<String> names = request.getHeaderNames();
      while (names != null && names.hasMoreElements()) {
        String name = names.nextElement();
        map.put(name, request.getHeader(name));
      }
      return objectMapper.writeValueAsString(map);
    } catch (Exception e) {
      return "";
    }
  }
}
