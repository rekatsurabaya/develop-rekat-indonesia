package com.dure.imonitor.user.request;

import lombok.Data;

@Data
public class DeleteUserRequest {

	private Long userId;
	private String communityId;
}
