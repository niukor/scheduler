package com.fdr.payments.api.support;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fdr.payments.spi.RequestPayloadProvider;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.util.ContentCachingRequestWrapper;
import java.nio.charset.Charset;

@Component
public class DefaultRequestPayloadProvider implements RequestPayloadProvider {
  private final ObjectMapper objectMapper;

  public DefaultRequestPayloadProvider(ObjectMapper objectMapper) {
    this.objectMapper = objectMapper;
  }

  @Override
  public String getPayload(HttpServletRequest request, Object dto) {
    if (request instanceof ContentCachingRequestWrapper) {
      ContentCachingRequestWrapper w = (ContentCachingRequestWrapper) request;
      byte[] bytes = w.getContentAsByteArray();
      if (bytes != null && bytes.length > 0) {
        Charset cs = Charset.forName(request.getCharacterEncoding() != null ? request.getCharacterEncoding() : "UTF-8");
        return new String(bytes, cs);
      }
    }
    try {
      return objectMapper.writeValueAsString(dto);
    } catch (Exception e) {
      return "";
    }
  }
}
