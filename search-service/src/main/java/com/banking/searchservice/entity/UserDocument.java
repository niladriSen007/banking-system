package com.banking.searchservice.entity;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.elasticsearch.annotations.Document;
import org.springframework.data.elasticsearch.annotations.Field;
import org.springframework.data.elasticsearch.annotations.FieldType;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Document(indexName = "users")
public class UserDocument {

	@Id
	private String id;

	@Field(type = FieldType.Text)
	private String firstName;

	@Field(type = FieldType.Text)
	private String lastName;

	@Field(type = FieldType.Text)
	private String headline;

	@Field(type = FieldType.Keyword)
	private String location;

	@Field(type = FieldType.Keyword)
	private List<String> skills;

	@Field(type = FieldType.Keyword)
	private String email;

}
