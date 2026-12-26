ALTER TABLE request_logs DROP CONSTRAINT request_logs_method_valid;
ALTER TABLE request_logs ALTER COLUMN method TYPE VARCHAR(32);
ALTER TABLE request_logs ADD CONSTRAINT request_logs_method_safe CHECK (method ~ '^[A-Z]{1,32}$');
