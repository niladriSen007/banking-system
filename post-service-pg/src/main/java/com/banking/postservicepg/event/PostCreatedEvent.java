package com.banking.postservicepg.event;

import java.time.LocalDateTime;
import java.util.UUID;

public record PostCreatedEvent(

		String postId,

		String authorId,

		String content,

		LocalDateTime createdAt
) {
}