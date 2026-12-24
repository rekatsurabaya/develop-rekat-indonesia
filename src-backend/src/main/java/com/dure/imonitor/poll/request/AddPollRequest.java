package com.dure.imonitor.poll.request;

import java.util.Date;
import java.util.Map;

import lombok.Data;

@Data
public class AddPollRequest {
	private String communityId;
	private Long forumId;
	private String pollName;
	private Map<Long, String> options;
	private Long createdById;
	private Date endDate;
}
