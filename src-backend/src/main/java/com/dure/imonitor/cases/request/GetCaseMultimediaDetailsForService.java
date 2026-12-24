package com.dure.imonitor.cases.request;

import lombok.Data;

@Data
public class GetCaseMultimediaDetailsForService {
	private String communityId;
	private Integer languageId;
	private Boolean isActive = Boolean.TRUE;
	private String identifier;
	
	
	

}
