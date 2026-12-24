CREATE TABLE routes (
    id UUID PRIMARY KEY,
    service_id UUID NOT NULL REFERENCES services(id) ON DELETE RESTRICT,
    path TEXT NOT NULL,
    strip_prefix BOOLEAN NOT NULL,
    auth_required BOOLEAN NOT NULL,
    rate_limit INTEGER,
    enabled BOOLEAN NOT NULL,
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL,
    CONSTRAINT routes_path_valid CHECK (
        left(path, 1) = '/'
        AND (position('*' IN path) = 0 OR (right(path, 3) = '/**' AND position('*' IN left(path, length(path) - 3)) = 0))
    ),
    CONSTRAINT routes_rate_limit_positive CHECK (rate_limit IS NULL OR rate_limit > 0)
);

CREATE INDEX routes_service_id_enabled_idx ON routes (service_id, enabled);

CREATE TABLE route_methods (
    route_id UUID NOT NULL REFERENCES routes(id) ON DELETE CASCADE,
    method VARCHAR(10) NOT NULL,
    PRIMARY KEY (route_id, method),
    CONSTRAINT route_methods_method_valid CHECK (method IN ('GET', 'HEAD', 'POST', 'PUT', 'PATCH', 'DELETE', 'OPTIONS', 'TRACE', 'CONNECT'))
);
