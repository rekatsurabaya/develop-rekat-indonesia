package com.dure.imonitor.community.request;

import lombok.Data;

@Data
public class GetCommunityProgramWiseAndLanguageRequest {
	
	private Long programId;
	
	private String programName;
	
	private Long LanguageId;

}
