package com.fdr.payments.api.support;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.fdr.payments.model.PaymentRequest;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;

import java.math.BigDecimal;
import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;

public class DefaultRequestPayloadProviderTest {
  @Test
  void fallsBackToObjectMapperWhenNotCachingWrapper() throws Exception {
    ObjectMapper mapper = new ObjectMapper();
    mapper.registerModule(new JavaTimeModule());
    mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
    DefaultRequestPayloadProvider provider = new DefaultRequestPayloadProvider(mapper);
    MockHttpServletRequest req = new MockHttpServletRequest();
    PaymentRequest dto = new PaymentRequest();
    dto.setDebtorName("Alice");
    dto.setDebtorIban("DE001");
    dto.setCreditorName("Bob");
    dto.setCreditorIban("DE002");
    dto.setAmount(new BigDecimal("123.45"));
    dto.setCurrency("EUR");
    dto.setExecuteAt(Instant.now().plusSeconds(600));
    dto.setEndToEndId("E2E");
    String json = provider.getPayload(req, dto);
    String expected = mapper.writeValueAsString(dto);
    assertEquals(expected, json);
  }
}
