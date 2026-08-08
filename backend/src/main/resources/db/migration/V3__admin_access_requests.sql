CREATE TABLE IF NOT EXISTS admin_access_requests (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL,
    status VARCHAR(30) NOT NULL,
    requested_at TIMESTAMP NOT NULL,
    reviewed_by BIGINT,
    reviewed_at TIMESTAMP,
    decision_note VARCHAR(500),
    bootstrap BOOLEAN NOT NULL DEFAULT FALSE,
    CONSTRAINT fk_admin_request_user
        FOREIGN KEY (user_id) REFERENCES users(id),
    CONSTRAINT fk_admin_request_reviewer
        FOREIGN KEY (reviewed_by) REFERENCES users(id)
);

-- A user may have at most one open request at a time. Enforced in the database so a
-- burst of concurrent requests cannot create duplicates.
CREATE UNIQUE INDEX IF NOT EXISTS uk_admin_request_pending
    ON admin_access_requests (user_id)
    WHERE status = 'PENDING';

-- Bootstrap is a one-time event for the lifetime of the database. Once this row exists
-- it can never be created again, so admin bootstrap cannot be re-opened by draining the
-- administrator list.
CREATE UNIQUE INDEX IF NOT EXISTS uk_admin_bootstrap_once
    ON admin_access_requests (bootstrap)
    WHERE bootstrap = TRUE;

CREATE INDEX IF NOT EXISTS idx_admin_requests_status
    ON admin_access_requests (status, requested_at DESC);

-- Give administrators that pre-date this workflow an audit row, so the request history
-- is complete rather than showing them as having appeared from nowhere. Their role on
-- the users table is left untouched, so existing admins keep working unchanged.
INSERT INTO admin_access_requests (
    user_id, status, requested_at, reviewed_at, decision_note, bootstrap
)
SELECT
    u.id,
    'APPROVED',
    COALESCE(u.created_at, NOW()),
    COALESCE(u.created_at, NOW()),
    'Pre-existing administrator recorded when the approval workflow was introduced',
    FALSE
FROM users u
WHERE u.role IN ('ADMIN', 'SUPER_ADMIN')
  AND NOT EXISTS (
      SELECT 1 FROM admin_access_requests r WHERE r.user_id = u.id
  );
