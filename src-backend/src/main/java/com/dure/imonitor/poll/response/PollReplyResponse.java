package com.dure.imonitor.poll.response;

import java.util.Map;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class PollReplyResponse {

	private Long pollId;
	private Long response;
	private Map<Long,Long> responseCounter;
	private String communityId;
	private Long forumId;
	
	
	public PollReplyResponse(Long pollId, Long response, Map<Long, Long> responseCounter, String communityId, Long forumId) {
		super();
		this.pollId = pollId;
		this.response = response;
		this.responseCounter = responseCounter;
		this.communityId = communityId;
		this.forumId=forumId;
	}
	
	
	
}
