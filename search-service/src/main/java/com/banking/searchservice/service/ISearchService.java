package com.banking.searchservice.service;

import com.banking.searchservice.entity.PostDocument;
import com.banking.searchservice.entity.UserDocument;

import java.util.List;

public interface ISearchService {
	List<UserDocument> searchUsers(String query);

	List<PostDocument> searchPosts(String query);

	List<UserDocument> searchUsersBySkill(String skill);
}
