package com.banking.searchservice.entity;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.elasticsearch.annotations.Document;
import org.springframework.data.elasticsearch.annotations.Field;
import org.springframework.data.elasticsearch.annotations.FieldType;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Document(indexName = "posts")
public class PostDocument {

	@Id
	private String id;

	@Field(type = FieldType.Text)
	private String content;

	@Field(type = FieldType.Keyword)
	private String authorId;

	private String createdAt;
}
