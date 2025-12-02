package com.fdr.payments.quartz;

import com.fdr.payments.model.PaymentDetails;
import com.fdr.payments.spi.PaymentMessageGenerator;
import com.fdr.payments.spi.PaymentSubmissionClient;
import com.fdr.payments.spi.ExecutionLogger;
import com.fdr.payments.support.SpringContextHolder;
import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;
import java.time.Instant;
import java.util.UUID;

public class PaymentJob implements Job {
  @Override
  public void execute(JobExecutionContext context) throws JobExecutionException {
    PaymentDetails details = (PaymentDetails) context.getMergedJobDataMap().get("details");
    PaymentMessageGenerator generator = SpringContextHolder.getBean(PaymentMessageGenerator.class);
    String pain001 = generator.generate(details);
    String jobId = context.getJobDetail().getKey().getName();
    String triggerId = context.getTrigger().getKey().getName();
    String execId = UUID.randomUUID().toString();
    ExecutionLogger logger = SpringContextHolder.getBean(ExecutionLogger.class);
    logger.start(execId, jobId, triggerId, Instant.now());
    PaymentSubmissionClient client = SpringContextHolder.getBean(PaymentSubmissionClient.class);
    try {
      client.submitPain001(pain001);
      logger.success(execId, Instant.now());
    } catch (Exception e) {
      logger.fail(execId, Instant.now(), e.getMessage());
      throw e;
    }
  }
}
