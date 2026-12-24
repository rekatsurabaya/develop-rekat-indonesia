package com.dure.imonitor.poll.request;

import lombok.Data;

@Data
public class GetAllPollsRequest {
	private Long forumId;
	private Long userId;
	private Long pollId;
	private String communityId;
	private Boolean isActive;
}
