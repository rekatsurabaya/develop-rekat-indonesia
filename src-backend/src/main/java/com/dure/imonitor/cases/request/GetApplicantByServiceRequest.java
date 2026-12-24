package com.dure.imonitor.cases.request;

import lombok.Data;

@Data
public class GetApplicantByServiceRequest {

	private String communityId;
	private Long serviceId;
}
