package com.fdr.payments.quartz;

import com.fdr.payments.model.PaymentDetails;
import com.fdr.payments.spi.ExecutionLogger;
import com.fdr.payments.spi.PaymentMessageGenerator;
import com.fdr.payments.spi.PaymentSubmissionClient;
import com.fdr.payments.support.SpringContextHolder;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import org.quartz.JobDataMap;
import org.quartz.JobDetail;
import org.quartz.JobKey;
import org.quartz.Trigger;
import org.quartz.TriggerKey;
import org.springframework.context.ApplicationContext;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class PaymentJobTest {
  private PaymentMessageGenerator generator;
  private PaymentSubmissionClient client;
  private ExecutionLogger logger;

  @BeforeEach
  void setup() {
    generator = details -> "<xml/>";
    client = mock(PaymentSubmissionClient.class);
    logger = mock(ExecutionLogger.class);
    ApplicationContext ctx = mock(ApplicationContext.class);
    when(ctx.getBean(PaymentMessageGenerator.class)).thenReturn(generator);
    when(ctx.getBean(PaymentSubmissionClient.class)).thenReturn(client);
    when(ctx.getBean(ExecutionLogger.class)).thenReturn(logger);
    new SpringContextHolder().setApplicationContext(ctx);
  }

  @Test
  void executesAndLogsSuccess() throws Exception {
    PaymentDetails d = new PaymentDetails();
    d.setDebtorName("A");
    d.setDebtorIban("DE1");
    d.setCreditorName("B");
    d.setCreditorIban("DE2");
    JobDataMap map = new JobDataMap();
    map.put("details", d);
    JobDetail jobDetail = mock(JobDetail.class);
    when(jobDetail.getKey()).thenReturn(JobKey.jobKey("job1"));
    Trigger trigger = mock(Trigger.class);
    when(trigger.getKey()).thenReturn(TriggerKey.triggerKey("job1-trigger"));
    org.quartz.JobExecutionContext ctx = mock(org.quartz.JobExecutionContext.class);
    when(ctx.getMergedJobDataMap()).thenReturn(map);
    when(ctx.getJobDetail()).thenReturn(jobDetail);
    when(ctx.getTrigger()).thenReturn(trigger);
    new PaymentJob().execute(ctx);
    verify(client, times(1)).submitPain001("<xml/>");
    ArgumentCaptor<String> idCaptor = ArgumentCaptor.forClass(String.class);
    verify(logger).start(idCaptor.capture(), eq("job1"), eq("job1-trigger"), any());
    verify(logger).success(eq(idCaptor.getValue()), any());
  }
}
