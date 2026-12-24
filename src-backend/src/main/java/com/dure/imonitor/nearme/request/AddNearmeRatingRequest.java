package com.dure.imonitor.nearme.request;

import lombok.Data;

@Data
public class AddNearmeRatingRequest {
	private long id;
	private String communityId;
	private Integer applicantId;
	private Integer rate;
	private long nearmeId;
	private String scope;
}
