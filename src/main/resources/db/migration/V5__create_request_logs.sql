CREATE TABLE request_logs (
    id UUID PRIMARY KEY,
    route_id UUID REFERENCES routes(id) ON DELETE SET NULL,
    request_id VARCHAR(255) NOT NULL,
    method VARCHAR(10) NOT NULL,
    path TEXT NOT NULL,
    status_code INTEGER NOT NULL,
    duration_ms BIGINT NOT NULL,
    created_at TIMESTAMPTZ NOT NULL,
    CONSTRAINT request_logs_request_id_nonblank CHECK (length(btrim(request_id)) > 0),
    CONSTRAINT request_logs_method_valid CHECK (method IN ('GET', 'HEAD', 'POST', 'PUT', 'PATCH', 'DELETE', 'OPTIONS', 'TRACE', 'CONNECT')),
    CONSTRAINT request_logs_path_valid CHECK (left(path, 1) = '/'),
    CONSTRAINT request_logs_status_code_valid CHECK (status_code BETWEEN 100 AND 599),
    CONSTRAINT request_logs_duration_nonnegative CHECK (duration_ms >= 0)
);

CREATE INDEX request_logs_created_at_idx ON request_logs (created_at);
CREATE INDEX request_logs_route_id_created_at_idx ON request_logs (route_id, created_at);
CREATE INDEX request_logs_status_code_created_at_idx ON request_logs (status_code, created_at);
