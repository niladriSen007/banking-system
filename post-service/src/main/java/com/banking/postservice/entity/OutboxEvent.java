package com.banking.postservice.entity;

import lombok.*;
import org.springframework.data.cassandra.core.mapping.*;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table("outbox_events_cdc")
public class OutboxEvent {

	@PrimaryKey
	private OutboxEventKey key;

	@Column("aggregate_id")
	private UUID aggregateId;

	@Column("event_type")
	private String eventType;

	private String payload;

}