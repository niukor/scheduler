package com.fdr.payments.api;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class DownstreamMockController {
  @PostMapping(value = "/pain001", consumes = MediaType.APPLICATION_XML_VALUE)
  public ResponseEntity<Void> accept(@RequestBody String xml) {
    return ResponseEntity.ok().build();
  }
}
