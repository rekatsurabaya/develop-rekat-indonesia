package com.dure.imonitor.community.response;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class EnrollUserForAdherenceResponse {

	private Long userId;
	
	private String communityId;
	
	private String socialUID;
}
