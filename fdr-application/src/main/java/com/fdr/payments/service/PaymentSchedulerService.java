package com.fdr.payments.service;

import com.fdr.payments.model.PaymentDetails;
import com.fdr.payments.model.PaymentRequest;
import com.fdr.payments.model.RecurringPaymentRequest;
import com.fdr.payments.quartz.PaymentJob;
import com.fdr.payments.spi.PaymentSubmissionClient;
import com.fdr.payments.persistence.PaymentScheduleRepository;
import org.quartz.JobBuilder;
import org.quartz.JobDetail;
import org.quartz.JobDataMap;
import org.quartz.Scheduler;
import org.quartz.Trigger;
import org.quartz.TriggerBuilder;
import org.quartz.SimpleScheduleBuilder;
import org.quartz.CronScheduleBuilder;
import org.quartz.CronTrigger;
import org.quartz.JobKey;
import org.quartz.SchedulerException;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Date;
import java.util.UUID;

@Service
public class PaymentSchedulerService {
  private final Scheduler scheduler;
  private final PaymentSubmissionClient downstreamClient;
  private final PaymentScheduleRepository scheduleRepository;

  public PaymentSchedulerService(Scheduler scheduler, PaymentSubmissionClient downstreamClient, PaymentScheduleRepository scheduleRepository) {
    this.scheduler = scheduler;
    this.downstreamClient = downstreamClient;
    this.scheduleRepository = scheduleRepository;
  }

  public String scheduleOneOff(PaymentRequest request, String headers, String payload) {
    String jobId = UUID.randomUUID().toString();
    JobDataMap data = new JobDataMap();
    data.put("details", toDetails(request));
    JobDetail job = JobBuilder.newJob(PaymentJob.class)
      .withIdentity(jobId)
      .usingJobData(data)
      .build();
    Instant when = request.getExecuteAt();
    Trigger trigger = TriggerBuilder.newTrigger()
      .withIdentity(jobId + "-trigger")
      .startAt(Date.from(when))
      .withSchedule(SimpleScheduleBuilder.simpleSchedule())
      .build();
    try {
      scheduler.getContext().put("downstreamClient", downstreamClient);
      scheduler.scheduleJob(job, trigger);
      scheduleRepository.saveOneOff(jobId, jobId, jobId + "-trigger", toDetails(request), when, headers, payload);
    } catch (Exception e) {
      throw new RuntimeException(e);
    }
    return jobId;
  }

  public String scheduleRecurring(RecurringPaymentRequest request, String headers, String payload) {
    String jobId = UUID.randomUUID().toString();
    JobDataMap data = new JobDataMap();
    data.put("details", toDetails(request));
    JobDetail job = JobBuilder.newJob(PaymentJob.class)
      .withIdentity(jobId)
      .usingJobData(data)
      .build();
    CronScheduleBuilder cronBuilder = CronScheduleBuilder.cronSchedule(request.getCron());
    CronTrigger trigger = TriggerBuilder.newTrigger()
      .withIdentity(jobId + "-trigger")
      .startAt(request.getStartAt() != null ? Date.from(request.getStartAt()) : new Date())
      .endAt(request.getEndAt() != null ? Date.from(request.getEndAt()) : null)
      .withSchedule(cronBuilder)
      .build();
    try {
      scheduler.getContext().put("downstreamClient", downstreamClient);
      scheduler.scheduleJob(job, trigger);
      scheduleRepository.saveRecurring(jobId, jobId, jobId + "-trigger", toDetails(request), request.getCron(), request.getStartAt(), request.getEndAt(), headers, payload);
    } catch (Exception e) {
      throw new RuntimeException(e);
    }
    return jobId;
  }

  private PaymentDetails toDetails(PaymentRequest req) {
    PaymentDetails d = new PaymentDetails();
    d.setDebtorName(req.getDebtorName());
    d.setDebtorIban(req.getDebtorIban());
    d.setCreditorName(req.getCreditorName());
    d.setCreditorIban(req.getCreditorIban());
    d.setAmount(req.getAmount());
    d.setCurrency(req.getCurrency());
    d.setEndToEndId(req.getEndToEndId());
    return d;
  }

  private PaymentDetails toDetails(RecurringPaymentRequest req) {
    PaymentDetails d = new PaymentDetails();
    d.setDebtorName(req.getDebtorName());
    d.setDebtorIban(req.getDebtorIban());
    d.setCreditorName(req.getCreditorName());
    d.setCreditorIban(req.getCreditorIban());
    d.setAmount(req.getAmount());
    d.setCurrency(req.getCurrency());
    d.setEndToEndId(req.getEndToEndId());
    return d;
  }

  public boolean pauseJob(String jobId) {
    JobKey key = JobKey.jobKey(jobId);
    try {
      if (!scheduler.checkExists(key)) return false;
      scheduler.pauseJob(key);
      return true;
    } catch (SchedulerException e) {
      throw new RuntimeException(e);
    }
  }

  public boolean resumeJob(String jobId) {
    JobKey key = JobKey.jobKey(jobId);
    try {
      if (!scheduler.checkExists(key)) return false;
      scheduler.resumeJob(key);
      return true;
    } catch (SchedulerException e) {
      throw new RuntimeException(e);
    }
  }

  public boolean deleteJob(String jobId) {
    JobKey key = JobKey.jobKey(jobId);
    try {
      if (!scheduler.checkExists(key)) return false;
      return scheduler.deleteJob(key);
    } catch (SchedulerException e) {
      throw new RuntimeException(e);
    }
  }
}
