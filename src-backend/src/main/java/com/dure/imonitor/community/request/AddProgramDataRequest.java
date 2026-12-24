package com.dure.imonitor.community.request;

import lombok.Data;

@Data
public class AddProgramDataRequest {
	
	private String programName;
	private Boolean isactive;
	private Object communityList;
	
}
