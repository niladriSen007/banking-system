package com.banking.postservicepg.dto;

import java.time.LocalDateTime;
import java.util.UUID;

public record PostResponse(

		UUID postId,

		String authorId,

		String content,

		LocalDateTime createdAt,

		Integer likeCount,

		Integer commentCount
) {
}