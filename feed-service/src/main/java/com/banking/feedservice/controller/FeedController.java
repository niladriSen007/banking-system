package com.banking.feedservice.controller;

import com.banking.feedservice.dto.ApiResponse;
import com.banking.feedservice.services.IFeedService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/transaction")
@Slf4j
public class FeedController {

	private final IFeedService feedService;

	@GetMapping
	public ResponseEntity<ApiResponse<List<String>>> getFeed(
			@RequestHeader("X-User-Id") String userId,
			@RequestParam(defaultValue = "0") int pageNo,
			@RequestParam(defaultValue = "10") int pageSize
	) {
		return ResponseEntity.ok(
				ApiResponse.success(feedService.getFeed(userId, pageNo, pageSize))
		);
	}

	@DeleteMapping("/cache")
	public ResponseEntity<ApiResponse<Void>> deleteFeed(
			@RequestHeader("X-User-Id") String userId
	) {
		return ResponseEntity.ok(
				ApiResponse.success(feedService.clearFeed(userId))
		);
	}
}
