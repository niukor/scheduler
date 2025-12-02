package com.fdr.payments.support;

import com.fdr.payments.model.PaymentDetails;
import com.fdr.payments.spi.PaymentMessageGenerator;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.UUID;
import org.springframework.stereotype.Component;

@Component
public class Pain001Generator implements PaymentMessageGenerator {
  @Override
  public String generate(PaymentDetails d) {
    String msgId = UUID.randomUUID().toString();
    String now = OffsetDateTime.now(ZoneOffset.UTC).format(DateTimeFormatter.ISO_OFFSET_DATE_TIME);
    String amount = d.getAmount().toPlainString();
    String currency = d.getCurrency();
    String endToEndId = d.getEndToEndId() != null ? d.getEndToEndId() : msgId;
    StringBuilder sb = new StringBuilder();
    sb.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>");
    sb.append("<Document xmlns=\"urn:iso:std:iso:20022:tech:xsd:pain.001.001.03\">");
    sb.append("<CstmrCdtTrfInitn>");
    sb.append("<GrpHdr>");
    sb.append("<MsgId>").append(msgId).append("</MsgId>");
    sb.append("<CreDtTm>").append(now).append("</CreDtTm>");
    sb.append("<NbOfTxs>1</NbOfTxs>");
    sb.append("</GrpHdr>");
    sb.append("<PmtInf>");
    sb.append("<PmtInfId>").append(msgId).append("</PmtInfId>");
    sb.append("<PmtMtd>TRF</PmtMtd>");
    sb.append("<Dbtr><Nm>").append(d.getDebtorName()).append("</Nm></Dbtr>");
    sb.append("<DbtrAcct><Id><IBAN>").append(d.getDebtorIban()).append("</IBAN></Id></DbtrAcct>");
    sb.append("<CdtTrfTxInf>");
    sb.append("<PmtId><EndToEndId>").append(endToEndId).append("</EndToEndId></PmtId>");
    sb.append("<Amt><InstdAmt Ccy=\"").append(currency).append("\">").append(amount).append("</InstdAmt></Amt>");
    sb.append("<Cdtr><Nm>").append(d.getCreditorName()).append("</Nm></Cdtr>");
    sb.append("<CdtrAcct><Id><IBAN>").append(d.getCreditorIban()).append("</IBAN></Id></CdtrAcct>");
    sb.append("</CdtTrfTxInf>");
    sb.append("</PmtInf>");
    sb.append("</CstmrCdtTrfInitn>");
    sb.append("</Document>");
    return sb.toString();
  }
}
