package com.fdr.payments.api.support;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;

import static org.junit.jupiter.api.Assertions.*;

public class DefaultRequestHeadersExtractorTest {
  @Test
  void extractsHeadersAsOrderedJson() throws Exception {
    ObjectMapper mapper = new ObjectMapper();
    DefaultRequestHeadersExtractor extractor = new DefaultRequestHeadersExtractor(mapper);
    MockHttpServletRequest req = new MockHttpServletRequest();
    req.addHeader("X-A", "a");
    req.addHeader("X-B", "b");
    String json = extractor.extract(req);
    java.util.Map<String,String> expected = new java.util.LinkedHashMap<>();
    expected.put("X-A", "a");
    expected.put("X-B", "b");
    String expectedJson = mapper.writeValueAsString(expected);
    assertEquals(expectedJson, json);
  }
}
