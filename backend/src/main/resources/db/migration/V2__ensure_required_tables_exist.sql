CREATE TABLE IF NOT EXISTS devices (
    id UUID PRIMARY KEY,
    device_name VARCHAR(120) NOT NULL,
    device_type VARCHAR(40) NOT NULL,
    host VARCHAR(255) NOT NULL,
    location VARCHAR(255) NOT NULL,
    registered_at TIMESTAMPTZ NOT NULL
);

CREATE TABLE IF NOT EXISTS status_reports (
    id BIGSERIAL PRIMARY KEY,
    device_id UUID NOT NULL REFERENCES devices(id) ON DELETE CASCADE,
    reported_at TIMESTAMPTZ NOT NULL,
    status VARCHAR(30) NOT NULL,
    message TEXT
);

CREATE INDEX IF NOT EXISTS idx_status_reports_device_time
    ON status_reports(device_id, reported_at DESC);
