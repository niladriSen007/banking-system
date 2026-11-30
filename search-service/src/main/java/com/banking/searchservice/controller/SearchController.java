package com.banking.searchservice.controller;

import com.banking.searchservice.dto.ApiResponse;
import com.banking.searchservice.entity.PostDocument;
import com.banking.searchservice.entity.UserDocument;
import com.banking.searchservice.service.ISearchService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/search")
@RequiredArgsConstructor
@Slf4j
public class SearchController {

	private final ISearchService searchService;

	@GetMapping("/people")
	public ResponseEntity<ApiResponse<List<UserDocument>>> searchPeople(@RequestParam String query) {
		return ResponseEntity.ok(ApiResponse.success(searchService.searchUsers(query)));
	}

	@GetMapping("/people/skills")
	public ResponseEntity<ApiResponse<List<UserDocument>>> searchPeopleBySkill(@RequestParam String skill) {
		return ResponseEntity.ok(ApiResponse.success(searchService.searchUsersBySkill(skill)));
	}

	@GetMapping("/post")
	public ResponseEntity<ApiResponse<List<PostDocument>>> searchPost(@RequestParam String query) {
		return ResponseEntity.ok(ApiResponse.success(searchService.searchPosts(query)));
	}
}
