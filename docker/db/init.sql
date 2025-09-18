CREATE INDEX IF NOT EXISTS idx_event_inbox_time
  ON events(inbox_id, received_at DESC);
