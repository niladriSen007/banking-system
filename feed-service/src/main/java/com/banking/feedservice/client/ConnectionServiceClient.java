package com.banking.feedservice.client;

import java.util.List;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;

import com.banking.feedservice.dto.ApiResponse;

@FeignClient(name = "connection-service", url = "${connection.service.url}")
public interface ConnectionServiceClient {

	@GetMapping("/api/v1/connections")
	public ApiResponse<List<String>> getConnections(
			@RequestHeader("X-User-Id") String currentUserId
	);
}
