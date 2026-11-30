package com.banking.postservicepg.dto;

import jakarta.validation.constraints.NotBlank;

public record CreatePostRequest(

		@NotBlank
		String content

) {
}