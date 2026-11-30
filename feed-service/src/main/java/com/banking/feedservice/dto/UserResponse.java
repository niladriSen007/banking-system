package com.banking.feedservice.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.Set;

@Data
@Builder
public class UserResponse {
	private Long id;
	private String email;
	private String firstName;
	private String lastName;
	private String phoneNumber;
	private String profileImage;
	private UserRole role;
	private Set<UserPermission> userPermissions;
	private UserStatus status;
	private LocalDateTime createdAt;
	private LocalDateTime lastLoggedInTime;

}
