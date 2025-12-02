package com.fdr.payments.support;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "downstream", url = "${downstream.base-url:http://localhost:9090}")
public interface DownstreamApi {
  @PostMapping(value = "/pain001", consumes = MediaType.APPLICATION_XML_VALUE)
  void submitPain001(@RequestBody String xml);
}
