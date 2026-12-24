package com.dure.imonitor.community.request;

import lombok.Data;

@Data
public class GetProgramDataByIdRequest {
	
	private Long id;
	private Boolean isactive;

}
