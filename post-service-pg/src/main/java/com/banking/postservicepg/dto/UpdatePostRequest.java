package com.banking.postservicepg.dto;

import jakarta.validation.constraints.NotBlank;

public record UpdatePostRequest(

		@NotBlank
		String content
) {
}