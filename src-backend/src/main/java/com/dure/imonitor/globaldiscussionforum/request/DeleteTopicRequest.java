package com.dure.imonitor.globaldiscussionforum.request;

import lombok.Data;

@Data
public class DeleteTopicRequest {
	private Long id;
	private String communityId;
	private Long userId;

}
