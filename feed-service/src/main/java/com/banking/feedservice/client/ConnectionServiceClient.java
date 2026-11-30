package com.banking.feedservice.client;

import com.banking.feedservice.dto.ApiResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;

import java.util.List;

@FeignClient(name = "connection-service", url = "${connection.service.url}")
public interface ConnectionServiceClient {

	@GetMapping("/api/v1/connections")
	public ApiResponse<List<String>> getConnections(
			@RequestHeader("X-User-Id") String currentUserId
	);
}
