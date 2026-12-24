package com.dure.imonitor.poll.response;

import java.util.Date;
import java.util.Map;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class GetAllPollsResponse {

	private Long pollId;
	private String communityId;
	private Long forumId;
	private String pollName;
	private Map<Long, String> options;
	private Long response;
	private Long createdById;
	private Date createdDate;
	private Date endDate;
	private Map<Long, Long> responseCounter;

	public GetAllPollsResponse(long pollId, String communityId, Long forumId, String pollName,
			Map<Long, String> options, Long createdById, Date createdDate, Date endDate) {
		this.pollId = pollId;
		this.communityId = communityId;
		this.forumId = forumId;
		this.pollName = pollName;
		this.options = options;
		this.createdById = createdById;
		this.createdDate = createdDate;
		this.endDate = endDate;
	}

	public GetAllPollsResponse(Long pollId, String communityId, Long forumId, String pollName,
			Map<Long, String> options, Long response, Map<Long, Long> responseCounter, Long createdById,
			Date createdDate, Date endDate) {
		this.pollId = pollId;
		this.communityId = communityId;
		this.forumId = forumId;
		this.pollName = pollName;
		this.options = options;
		this.response = response;
		this.responseCounter = responseCounter;
		this.createdById = createdById;
		this.createdDate = createdDate;
		this.endDate = endDate;
	}
}
