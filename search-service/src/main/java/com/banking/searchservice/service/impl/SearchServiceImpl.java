package com.banking.searchservice.service.impl;

import com.banking.searchservice.entity.PostDocument;
import com.banking.searchservice.entity.UserDocument;
import com.banking.searchservice.repository.PostSearchRepository;
import com.banking.searchservice.repository.UserSearchRepository;
import com.banking.searchservice.service.ISearchService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class SearchServiceImpl implements ISearchService {


	private final UserSearchRepository userSearchRepository;
	private final PostSearchRepository postSearchRepository;

	@Override
	public List<UserDocument> searchUsers(String query) {
		return userSearchRepository.searchUsers(query);
	}

	@Override
	public List<PostDocument> searchPosts(String query) {
		return List.of();
	}

	@Override
	public List<UserDocument> searchUsersBySkill(String skill) {
		return List.of();
	}
}
