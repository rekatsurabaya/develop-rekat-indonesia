package com.dure.imonitor.poll.request;

import java.util.Date;
import java.util.Map;

import lombok.Data;

@Data
public class UpdatePollRequest {
	private Long Id;
	private String communityId;
	private Long forumId;
	private String pollName;
	private Map<Long, String> options;
	private Long userId;
	private Date endDate;
}
