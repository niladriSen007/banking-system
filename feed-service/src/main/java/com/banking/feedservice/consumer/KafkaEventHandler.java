package com.banking.feedservice.consumer;

public interface KafkaEventHandler<T> {
	void handle(T event);

	Class<T> getEventType();
}
