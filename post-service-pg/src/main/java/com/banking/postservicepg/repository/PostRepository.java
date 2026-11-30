package com.banking.postservicepg.repository;

import com.banking.postservicepg.entity.Post;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface PostRepository extends JpaRepository<Post, Long> {
	Optional<Post> findByPostId(UUID postId);

	List<Post> findByAuthorId(String authorId);

	@Query(value = """
				SELECT * FROM Post p WHERE p.createdAt >= :currentDay - INTERVAL '1 Day' AND p.createAt < :currentDay
			""", nativeQuery = true)
	List<Post> findRecentPosts(LocalDateTime currentDay);

	List<Post> findByAuthorIdOrderByCreatedAtDesc(String authorId);
}
