package com.banking.feedservice.services.impl;

import com.banking.feedservice.services.IFeedService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class FeedServiceImpl implements IFeedService {

	private final RedisTemplate<String, Object> redisTemplate;
	private final String FEED_KEY_PREFIX = "feed:";


	@Override
	public List<String> getFeed(String userId, int pageNo, int pageSize) {

		log.info("Getting user feed - Service");

		String feedKey = FEED_KEY_PREFIX + userId;

		int start = pageNo * pageSize;
		int end = start + pageSize - 1;

		List<Object> postIdList = redisTemplate.opsForList().range(feedKey, start, end);
		if (postIdList.isEmpty()) {
			log.info("No user feed - Service");
			return Collections.emptyList();
		}

		List<String> postIds = postIdList.stream().map(Object::toString).toList();

		log.info("Returning {} posts for user {}", postIds.size(), userId);
		log.info("Getting user feed - End");

		return postIds;
	}

	@Override
	public Void clearFeed(String userId) {
		log.info("Clearing user feed - Service");
		redisTemplate.delete(FEED_KEY_PREFIX + userId);
		log.info("Clearing user feed - End");
	}
}
