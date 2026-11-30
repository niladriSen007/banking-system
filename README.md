# Transaction
curl.exe -X POST `
  -H "Content-Type: application/json" `
--data-binary "@transaction-outbox-connector.json" `
http://localhost:8083/connectors



# Fraud Detection
curl.exe -X POST `
  -H "Content-Type: application/json" `
--data-binary "@fraud-detection-outbox-connector.json" `
http://localhost:8083/connectors



CREATE TABLE IF NOT EXISTS posts_by_id (
post_id UUID PRIMARY KEY,
user_id UUID,
content TEXT,
created_at TIMESTAMP,
updated_at TIMESTAMP,
like_count BIGINT,
comment_count BIGINT
);

CREATE TABLE IF NOT EXISTS posts_by_user (
user_id UUID,
created_at TIMESTAMP,
post_id UUID,
content TEXT,
updated_at TIMESTAMP,
like_count BIGINT,
comment_count BIGINT,
PRIMARY KEY ((user_id), created_at, post_id)
) WITH CLUSTERING ORDER BY (created_at DESC);


CREATE TABLE IF NOT EXISTS recent_posts (
bucket_date DATE,
created_at TIMESTAMP,
post_id UUID,
user_id UUID,
content TEXT,
updated_at TIMESTAMP,
like_count BIGINT,
comment_count BIGINT,
PRIMARY KEY ((bucket_date), created_at, post_id)
) WITH CLUSTERING ORDER BY (created_at DESC);


CREATE TABLE IF NOT EXISTS outbox_events (
bucket_date DATE,
event_time TIMESTAMP,
event_id UUID,
aggregate_id UUID,
event_type TEXT,
payload TEXT,
PRIMARY KEY ((bucket_date), event_time, event_id)
) WITH CLUSTERING ORDER BY (event_time ASC);


CREATE TABLE IF NOT EXISTS post_service.outbox_events_cdc
(
bucket_date  date,
event_time   timestamp,
event_id     uuid,
aggregate_id uuid,
event_type   text,
payload      text,

    PRIMARY KEY ((bucket_date), event_time, event_id)
)
WITH CLUSTERING ORDER BY (event_time ASC)
AND cdc = true;