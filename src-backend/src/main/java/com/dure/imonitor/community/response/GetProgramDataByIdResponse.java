package com.dure.imonitor.community.response;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class GetProgramDataByIdResponse {

	private Long id;
	private String programName;
	private Boolean isactive;
	private Object communityList;
}
