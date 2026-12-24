package com.dure.imonitor.poll.response;

import java.util.Date;
import java.util.Map;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class GetAnalyticsResponse {

	private Long id;

	private String communityId;
	
	private Long forumId;
	
	private String forumName;

	private String pollName;

	private Map<Long, String> options;

	private Long createdById;

	private Date createdDate;

	private Date endDate;

	private Map<Long, Long> responseCounter;

	private Boolean isActive = Boolean.TRUE;

}