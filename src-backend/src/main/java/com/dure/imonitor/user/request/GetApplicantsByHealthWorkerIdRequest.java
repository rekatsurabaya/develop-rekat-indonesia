package com.dure.imonitor.user.request;

import lombok.Data;

@Data
public class GetApplicantsByHealthWorkerIdRequest {
	
	private Long healthWorkerId ;
	
	private String communityId;

}
