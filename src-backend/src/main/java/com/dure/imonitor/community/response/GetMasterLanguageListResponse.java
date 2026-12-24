package com.dure.imonitor.community.response;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class GetMasterLanguageListResponse {

	private Long id;

	private String name;
	
	private String locale;
	
	private String iconUrl;
	
	private Boolean isactive;
}
