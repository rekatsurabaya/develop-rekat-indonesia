package com.dure.imonitor.nearme.dto;

import lombok.Data;

@Data
public class NearmeRatingDTO {
	
	private long id;
	private String communityId;
	private Integer applicantId;
	private Integer rate;
	private long nearmeId;
	private String scope;
	
	public NearmeRatingDTO() {}

	public NearmeRatingDTO(long id, String communityId, Integer applicantId, Integer rate, long nearmeId, String scope) {
		this.id = id;
		this.communityId = communityId;
		this.applicantId = applicantId;
		this.rate = rate;
		this.nearmeId = nearmeId;
		this.scope = scope;
	}
	
	
	
	
}
