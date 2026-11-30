package com.banking.feedservice.services;

import java.util.List;

public interface IFeedService {
	List<String> getFeed(String userId, int pageNo, int pageSize);

	Void clearFeed(String userId);
}
