CREATE TABLE api_key_routes (
    api_key_id UUID NOT NULL REFERENCES api_keys(id) ON DELETE CASCADE,
    route_id UUID NOT NULL REFERENCES routes(id) ON DELETE CASCADE,
    PRIMARY KEY (api_key_id, route_id)
);

CREATE INDEX api_key_routes_route_id_idx ON api_key_routes (route_id);
