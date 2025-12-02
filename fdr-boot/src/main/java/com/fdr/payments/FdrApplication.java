package com.fdr.payments;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableFeignClients(basePackages = "com.fdr.payments")
public class FdrApplication {
  public static void main(String[] args) {
    SpringApplication.run(FdrApplication.class, args);
  }
}
