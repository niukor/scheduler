CREATE TABLE IF NOT EXISTS payment_schedule (
  id VARCHAR(36) PRIMARY KEY,
  type VARCHAR(16) NOT NULL,
  job_id VARCHAR(128) NOT NULL,
  trigger_id VARCHAR(128) NOT NULL,
  debtor_name VARCHAR(128) NOT NULL,
  debtor_iban VARCHAR(34) NOT NULL,
  creditor_name VARCHAR(128) NOT NULL,
  creditor_iban VARCHAR(34) NOT NULL,
  amount DECIMAL(19,4) NOT NULL,
  currency VARCHAR(3) NOT NULL,
  end_to_end_id VARCHAR(64),
  execute_at TIMESTAMP,
  cron VARCHAR(128),
  start_at TIMESTAMP,
  end_at TIMESTAMP,
  request_headers CLOB,
  request_payload CLOB,
  status VARCHAR(16) NOT NULL,
  created_at TIMESTAMP NOT NULL,
  updated_at TIMESTAMP NOT NULL
);

CREATE INDEX IF NOT EXISTS idx_payment_schedule_job ON payment_schedule(job_id);
CREATE INDEX IF NOT EXISTS idx_payment_schedule_type ON payment_schedule(type);
CREATE INDEX IF NOT EXISTS idx_payment_schedule_status ON payment_schedule(status);

ALTER TABLE payment_schedule ADD COLUMN IF NOT EXISTS request_headers CLOB;
ALTER TABLE payment_schedule ADD COLUMN IF NOT EXISTS request_payload CLOB;

CREATE TABLE IF NOT EXISTS payment_execution (
  id VARCHAR(36) PRIMARY KEY,
  job_id VARCHAR(128) NOT NULL,
  trigger_id VARCHAR(128) NOT NULL,
  start_time TIMESTAMP NOT NULL,
  end_time TIMESTAMP,
  status VARCHAR(16) NOT NULL,
  error_message VARCHAR(1024),
  created_at TIMESTAMP NOT NULL,
  updated_at TIMESTAMP NOT NULL
);

CREATE INDEX IF NOT EXISTS idx_payment_execution_job ON payment_execution(job_id);
CREATE INDEX IF NOT EXISTS idx_payment_execution_status ON payment_execution(status);

CREATE TABLE IF NOT EXISTS downstream_status (
  id VARCHAR(36) PRIMARY KEY,
  end_to_end_id VARCHAR(64) NOT NULL,
  master_confirmation_id VARCHAR(128),
  status VARCHAR(16) NOT NULL,
  error_message VARCHAR(1024),
  job_id VARCHAR(128),
  received_at TIMESTAMP NOT NULL,
  created_at TIMESTAMP NOT NULL,
  updated_at TIMESTAMP NOT NULL
);

CREATE INDEX IF NOT EXISTS idx_downstream_status_e2e ON downstream_status(end_to_end_id);
CREATE INDEX IF NOT EXISTS idx_downstream_status_job ON downstream_status(job_id);
