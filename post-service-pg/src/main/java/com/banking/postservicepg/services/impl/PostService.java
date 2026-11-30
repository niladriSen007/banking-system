package com.banking.postservicepg.services.impl;


import com.banking.postservicepg.constants.Topic;
import com.banking.postservicepg.dto.CreatePostRequest;
import com.banking.postservicepg.dto.PostResponse;
import com.banking.postservicepg.entity.OutboxEvent;
import com.banking.postservicepg.entity.Post;
import com.banking.postservicepg.event.PostCreatedEvent;
import com.banking.postservicepg.exceptions.PostNotFoundException;
import com.banking.postservicepg.repository.OutboxRepository;
import com.banking.postservicepg.repository.PostRepository;
import com.banking.postservicepg.services.IPostService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class PostService implements IPostService {

	private final PostRepository postRepository;
	private final OutboxRepository outboxEventRepository;
	private final ObjectMapper objectMapper;

	@Override
	@Transactional
	public PostResponse createPost(
			String authorId,
			CreatePostRequest request
	) {

		log.info("Creating post - Service layer");

		UUID postId = UUID.randomUUID();

		Post post = Post.builder()
				.postId(postId)
				.authorId(authorId)
				.content(request.content())
				.likeCount(0)
				.commentCount(0)
				.build();

		Post savedPost = postRepository.save(post);

		log.info("Post with id {} created successfully", postId);

		PostCreatedEvent postCreatedEvent = new PostCreatedEvent(
				postId.toString(),
				authorId,
				request.content(),
				savedPost.getCreatedAt());

		publishEvent(Topic.POST_CREATED_TOPIC, savedPost.getId().toString(), postCreatedEvent);
		log.info("Post created event published successfully to topic: {}", Topic.POST_CREATED_TOPIC);

		return new PostResponse(
				postId,
				authorId,
				request.content(),
				savedPost.getCreatedAt(),
				savedPost.getLikeCount(),
				savedPost.getCommentCount());
	}


	@Override
	public PostResponse getPost(UUID postId) {

		Post post =
				postRepository
						.findByPostId(postId)
						.orElseThrow(
								() -> new PostNotFoundException(
										"Post not found: " + postId
								)
						);

		return new PostResponse(
				post.getPostId(),
				post.getAuthorId(),
				post.getContent(),
				post.getCreatedAt(),
				post.getLikeCount(),
				post.getCommentCount()
		);
	}


	@Override
	public List<PostResponse> getPostsByAuthor(
			String authorId
	) {

		return postRepository
				.findByAuthorIdOrderByCreatedAtDesc(authorId)
				.stream()
				.map(post -> {


					return new PostResponse(
							post.getPostId(),
							post.getAuthorId(),
							post.getContent(),
							post.getCreatedAt(),
							post.getLikeCount(),
							post.getCommentCount()
					);
				})
				.toList();
	}


	@Override
	public List<PostResponse> getRecentPosts() {

		LocalDateTime currentDay = LocalDateTime.now();

		return postRepository
				.findRecentPosts(currentDay)
				.stream()
				.map(post -> {

					return new PostResponse(
							post.getPostId(),
							post.getAuthorId(),
							post.getContent(),
							post.getCreatedAt(),
							post.getLikeCount(),
							post.getCommentCount()
					);
				})
				.toList();
	}


	/**
	 * Outbox pattern is used to ensure that the event is published only after the transaction is committed successfully.
	 * The event is stored in the outbox table and then published to the Kafka topic.
	 * The outbox table is then cleaned up by a scheduled job.
	 * This ensures that the event is published only after the transaction is committed successfully.
	 * The outbox table is then cleaned up by a scheduled job.
	 */
	private void publishEvent(String topic, String postId, Object event) {
		try {
			String payload = objectMapper.writeValueAsString(event);

			OutboxEvent outboxEvent = OutboxEvent.builder()
					.id(UUID.randomUUID())
					.aggregateType("post")
					.aggregateId(postId)
					.type(topic)
					.payload(payload)
					.build();

			outboxEventRepository.save(outboxEvent);
		} catch (Exception e) {
			log.error("Failed to serialize TransactionCompletedEvent", e);
			throw new IllegalStateException(
					"Failed to serialize transaction completed event",
					e
			);
		}
	}
}