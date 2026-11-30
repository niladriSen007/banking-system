package com.banking.searchservice.repository;

import com.banking.searchservice.entity.UserDocument;
import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface UserSearchRepository extends ElasticsearchRepository<UserDocument, String> {
	List<UserDocument> searchUsers(String query);
}
