package com.dure.imonitor.nearme.request;

import lombok.Data;

@Data
public class GetNearmeListByServiceQuestionIdRequest {

	private String communityId;
	private Long serviceId;
	private Long questionId;
}
