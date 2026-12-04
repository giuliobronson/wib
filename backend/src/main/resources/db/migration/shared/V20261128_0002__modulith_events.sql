-- Spring Modulith event publication registry.
-- Based on org/springframework/modulith/events/jdbc/schemas/v2/schema-postgresql.sql
-- (spring-modulith-events-jdbc 2.1.2), which matches the JPA entity
-- DefaultJpaEventPublication (table EVENT_PUBLICATION) from spring-modulith-events-jpa 2.1.2.
-- The archive table (EVENT_PUBLICATION_ARCHIVE) is only used with
-- spring.modulith.events.completion-mode=archive and is not created here.

CREATE TABLE event_publication
(
  id                     UUID NOT NULL,
  listener_id            TEXT NOT NULL,
  event_type             TEXT NOT NULL,
  serialized_event       TEXT NOT NULL,
  publication_date       TIMESTAMP WITH TIME ZONE NOT NULL,
  completion_date        TIMESTAMP WITH TIME ZONE,
  status                 TEXT,
  completion_attempts    INT,
  last_resubmission_date TIMESTAMP WITH TIME ZONE,
  PRIMARY KEY (id)
);

CREATE INDEX event_publication_serialized_event_hash_idx ON event_publication USING hash(serialized_event);
CREATE INDEX event_publication_by_completion_date_idx ON event_publication (completion_date);
