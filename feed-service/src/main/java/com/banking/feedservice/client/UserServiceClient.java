package com.banking.feedservice.client;

import com.banking.feedservice.dto.ApiResponse;
import com.banking.feedservice.dto.UserResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@FeignClient(name = "user-service", url = "${user.service.url}")
public interface UserServiceClient {

	@GetMapping("/api/v1/users/all")
	ApiResponse<List<UserResponse>> getUsersById(@RequestParam List<String> userIds);
}
