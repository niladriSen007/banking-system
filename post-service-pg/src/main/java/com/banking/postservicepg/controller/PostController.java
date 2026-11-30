package com.banking.postservicepg.controller;

import com.banking.postservicepg.dto.ApiResponse;
import com.banking.postservicepg.dto.CreatePostRequest;
import com.banking.postservicepg.dto.PostResponse;
import com.banking.postservicepg.services.IPostService;
import com.fasterxml.jackson.core.JsonProcessingException;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/posts")
@RequiredArgsConstructor
public class PostController {

	private final IPostService postService;


	@PostMapping
	public ResponseEntity<ApiResponse<PostResponse>> createPost(
			@RequestHeader("X-User-Id") String authorId,
			@Valid @RequestBody CreatePostRequest request
	) {

		PostResponse response =
				postService.createPost(authorId, request);

		return ResponseEntity.ok(
				ApiResponse.success(postService.createPost(authorId, request))
		);
	}


	@GetMapping("/{postId}")
	public ResponseEntity<ApiResponse<PostResponse>> getPost(
			@PathVariable UUID postId
	) {

		return ResponseEntity.ok(
				postService.getPost(postId)
		);
	}


	@GetMapping("/user/{userId}")
	public ResponseEntity<ApiResponse<List<PostResponse>>> getPostsByUser(
			@PathVariable UUID userId
	) {

		return ResponseEntity.ok(
				postService.getPostsByUser(userId)
		);
	}


	@GetMapping("/recent")
	public ResponseEntity<ApiResponse<List<PostResponse>>> getRecentPosts() {

		return ResponseEntity.ok(
				postService.getRecentPosts()
		);
	}
}
