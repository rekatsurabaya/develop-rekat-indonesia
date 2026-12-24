package com.dure.imonitor.cms.response;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class GetContentWiseCommentsResponse {
	
	private Long userId;
	
	private String userName;
		
	private String profileLink;
	
	private String comment;

}
