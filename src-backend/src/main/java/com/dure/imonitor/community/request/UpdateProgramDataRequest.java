package com.dure.imonitor.community.request;

import lombok.Data;

@Data
public class UpdateProgramDataRequest {
	private Long id;
	private String programName;
	private Boolean isactive;
	private Object communityList;

}
