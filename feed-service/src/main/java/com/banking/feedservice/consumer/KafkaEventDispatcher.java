package com.banking.feedservice.consumer;

import com.banking.feedservice.constants.Topic;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Component
public class KafkaEventDispatcher {

	private final Map<String, KafkaEventHandler<?>> handlers =
			new HashMap<>();

	public KafkaEventDispatcher(
			PostCreatedEventHandler postCreatedEventHandler) {

		handlers.put(
				Topic.POST_CREATED_TOPIC,
				postCreatedEventHandler
		);

	}

	public KafkaEventHandler<?> getHandler(String topic) {

		KafkaEventHandler<?> handler =
				handlers.get(topic);

		if (handler == null) {
			throw new IllegalArgumentException(
					"No handler registered for topic: " + topic
			);
		}

		return handler;
	}
}