package com.dure.imonitor.poll.request;

import lombok.Data;

@Data
public class GetAnalyticsRequest {
	private String communityId;
	private Long pollId;
}