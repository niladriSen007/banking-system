package com.banking.postservicepg.services;

import com.banking.postservicepg.dto.CreatePostRequest;
import com.banking.postservicepg.dto.PostResponse;
import com.fasterxml.jackson.core.JsonProcessingException;
import jakarta.validation.Valid;

import java.util.List;
import java.util.UUID;

public interface IPostService {
	PostResponse createPost(String authorId,@Valid CreatePostRequest request);

	PostResponse getPost(UUID postId);

	List<PostResponse> getPostsByAuthor(String userId);

	List<PostResponse> getRecentPosts();
}
