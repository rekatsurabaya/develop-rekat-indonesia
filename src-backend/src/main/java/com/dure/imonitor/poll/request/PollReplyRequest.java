package com.dure.imonitor.poll.request;

import java.util.Date;
import java.util.Map;

import lombok.Data;

@Data
public class PollReplyRequest {

	private Long pollId;
	private String pollName;
	private Long response;
	private Long userId;
	private Date responeDate;
	private String communityId;
	private Long forumId;
	private Map<Long, String> options;
	
}
