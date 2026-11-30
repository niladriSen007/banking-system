package com.banking.feedservice.consumer;

import com.banking.feedservice.client.ConnectionServiceClient;
import com.banking.feedservice.client.UserServiceClient;
import com.banking.feedservice.dto.ApiResponse;
import com.banking.feedservice.dto.UserResponse;
import com.banking.feedservice.events.PostCreatedEvent;
import com.banking.feedservice.services.IFeedService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@Slf4j
@RequiredArgsConstructor
public class PostCreatedEventHandler
		implements KafkaEventHandler<PostCreatedEvent> {

	private final UserServiceClient userServiceClient;
	private final ConnectionServiceClient connectionServiceClient;
	private final RedisTemplate<String, Object> redisTemplate;
	private final String FEED_KEY_PREFIX = "feed:";

	@Override
	public void handle(PostCreatedEvent postCreatedEvent) {

		try {
			log.info(
					"Processing post created event: {}",
					postCreatedEvent
			);

			String postId = postCreatedEvent.getPostId();
			String authorId = postCreatedEvent.getAuthorId();
			ApiResponse<List<String>> connectionUserIds = connectionServiceClient.getConnections(authorId);
			ApiResponse<List<UserResponse>> userResponse = userServiceClient.getUsersById(connectionUserIds.getData());
			List<UserResponse> connectionsData = userResponse.getData();

			for (UserResponse user : connectionsData) {
				String feedKey = FEED_KEY_PREFIX + user.getId();
				redisTemplate.opsForList().leftPush(feedKey, postId);
				redisTemplate.opsForList().trim(feedKey, 0, 30);
				log.info("Post {} pushed to your connection {}", postId, user.getId());
			}
			String authorFeedKey = FEED_KEY_PREFIX + authorId;
			redisTemplate.opsForList().leftPush(authorFeedKey, postId);
			redisTemplate.opsForList().trim(authorFeedKey, 0, 30);
			log.info("Post pushed to authors feed with id {}", authorId);
		} catch (Exception e) {
			log.error("Error pushing post to feed: {}", e.getMessage());
//			throw new RuntimeException(e);
		}

	}

	@Override
	public Class<PostCreatedEvent> getEventType() {
		return PostCreatedEvent.class;
	}
}
